package org.example.mykmpapp.data.agent

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.agents.core.tools.reflect.asTools
import ai.koog.agents.core.tools.reflect.tool
import ai.koog.agents.core.tools.reflect.tools
import ai.koog.agents.ext.tool.ExitTool
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.openrouter.OpenRouterLLMClient
import ai.koog.prompt.executor.llms.SingleLLMPromptExecutor
import ai.koog.prompt.llm.LLMCapability
import ai.koog.prompt.llm.LLModel
import ai.koog.prompt.params.LLMParams
import org.example.mykmpapp.data.agent.tools.*
import org.example.mykmpapp.data.ai.AIConfig
import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.model.ecommerce.EcommerceCustomer
import org.example.mykmpapp.data.repository.ecommerce.*

/**
 * Customer service agent powered by Koog framework with LLM-driven tool calling.
 *
 * This agent replaces the regex-based intent detection with LLM-driven tool selection,
 * enabling more flexible and intelligent handling of complex multi-step customer queries.
 */
class KoogCustomerServiceAgent(
    private val customerRepository: EcommerceCustomerRepository,
    private val orderRepository: OrderRepository,
    private val productRepository: ProductRepository,
    private val voucherRepository: VoucherRepository,
    private val returnRepository: ReturnRepository,
    private val addressRepository: AddressRepository,
    private val storeRepository: StoreRepository,
    private val storeInventoryRepository: StoreInventoryRepository,
    private val emailService: org.example.mykmpapp.data.email.EmailService,
    private var selectedModel: AIModel = AIModel.GEMINI_2_5_FLASH_LITE  // Default to Gemini 2.5 Flash Lite (supports chat + tools)
) {
    /**
     * Current identified customer session.
     */
    private var currentCustomer: EcommerceCustomer? = null

    /**
     * OpenRouter client for LLM communication.
     * Created once and reused across all agent invocations.
     */
    private val llmClient: OpenRouterLLMClient by lazy {
        OpenRouterLLMClient(
            apiKey = AIConfig.DEEPSEEK_API_KEY  // DeepSeek uses OpenRouter, so this is the OpenRouter API key
        )
    }

    /**
     * PromptExecutor that wraps the LLMClient for use with AIAgent.
     */
    private val promptExecutor: SingleLLMPromptExecutor by lazy {
        SingleLLMPromptExecutor(llmClient)
    }

    /**
     * Creates an LLModel instance based on the selected AIModel.
     * Only includes Koog-supported models.
     *
     * IMPORTANT: Explicitly sets Completion and Tools capabilities to force Koog
     * to use the /v1/chat/completions endpoint instead of generic text completion.
     */
    private fun createLLModel(model: AIModel): LLModel {
        val (modelId, contextLength) = when (model) {
            AIModel.LLAMA_3_2 -> Pair(AIConfig.LLAMA_3_2_MODEL, 8192L)
            AIModel.DEEPSEEK -> Pair(AIConfig.DEEPSEEK_DEFAULT_MODEL, 64000L)
            AIModel.GEMMA_3 -> Pair(AIConfig.GEMMA_3_MODEL, 8192L)
            AIModel.GEMINI_2_5_FLASH_LITE -> Pair(AIConfig.GEMINI_2_5_FLASH_LITE_MODEL, 8192L)
        }

        return LLModel(
            provider = ai.koog.prompt.llm.LLMProvider.OpenRouter,
            id = modelId,
            // Explicitly declare Completion and Tools capabilities to force chat completion endpoint
            // This ensures Koog uses /v1/chat/completions instead of text completion
            capabilities = listOf(
                LLMCapability.Completion,  // Chat/completion capability
                LLMCapability.Tools,        // Tools/function calling capability
                LLMCapability.Temperature   // Temperature control
            ),
            contextLength = contextLength
        )
    }

    /**
     * Check if customer is identified.
     */
    val isCustomerIdentified: Boolean
        get() = currentCustomer != null

    /**
     * Get current customer name.
     */
    val customerName: String?
        get() = currentCustomer?.fullName

    /**
     * Get current customer email.
     */
    val customerEmail: String?
        get() = currentCustomer?.email

    /**
     * Get current customer ID.
     */
    val customerId: Long?
        get() = currentCustomer?.id

    /**
     * Reset the customer session.
     */
    fun resetSession() {
        currentCustomer = null
    }

    /**
     * Update the AI model used by the agent.
     */
    fun setModel(model: AIModel) {
        selectedModel = model
    }

    /**
     * Identify customer by email.
     *
     * @param email The customer's email address.
     * @return The customer if found, null otherwise.
     */
    suspend fun identifyCustomer(email: String): EcommerceCustomer? {
        val customer = customerRepository.getCustomerByEmail(email.trim())
        currentCustomer = customer
        return customer
    }

    /**
     * Build the tool registry with all customer service tools.
     */
    private fun buildToolRegistry(): ToolRegistry {
        return ToolRegistry {
            // Customer tools
            tools(CustomerToolSet(customerRepository))
            // Order tools
            tools(OrderToolSet(orderRepository))
            // Product tools
            tools(ProductToolSet(productRepository, storeInventoryRepository))
            // Return tools
            tools(ReturnToolSet(returnRepository, orderRepository, customerRepository, storeRepository, emailService))
            // Voucher tools
            tools(VoucherToolSet(voucherRepository))
            // Address tools
            tools(AddressToolSet(addressRepository, orderRepository, customerRepository))
            // Store tools
            tools(StoreToolSet(storeRepository))
            // ExitTool for proper agent termination
            tool(ExitTool)
        }
    }

    /**
     * Build the system prompt with customer context.
     */
    private fun buildSystemPrompt(): String {
        val customerContext = if (currentCustomer != null) {
            """

            CURRENT CUSTOMER SESSION:
            - Customer ID: ${currentCustomer!!.id}
            - Customer Name: ${currentCustomer!!.fullName}
            - Customer Email: ${currentCustomer!!.email}

            IMPORTANT: When using tools that require customerId, use ${currentCustomer!!.id}.
            The customer has already been verified - do not ask for email again unless they want to switch accounts.
            """.trimIndent()
        } else {
            """

            CUSTOMER NOT YET IDENTIFIED:
            Before helping with order-specific queries, you must verify the customer's identity.
            Use the verifyCustomerByEmail tool when the customer provides their email address.
            Some queries (product search, voucher validation, store locations) do not require customer identification.
            """.trimIndent()
        }

        return """
            You are a helpful and friendly customer service agent for an e-commerce store.

            Your capabilities (use the available tools):
            - Verify customer identity by email
            - Check order status and tracking information
            - Verify product availability and stock levels
            - Process return requests (only for delivered orders)
            - Update shipping addresses (only for orders still being processed)
            - Validate discount voucher codes
            - Find store locations

            Guidelines:
            1. Always be polite, professional, and helpful
            2. Keep responses concise and to the point
            3. Use the appropriate tools to get information - do not make up data
            4. For sensitive operations (returns, address changes), always get customer confirmation
            5. If a tool returns CONFIRMATION_REQUIRED, ask the customer to confirm before proceeding
            6. When customer provides an email, use verifyCustomerByEmail to identify them

            Important rules:
            - Orders can only be returned if status is "DELIVERED"
            - Shipping address can only be changed if status is "PROCESSING"
            - Always verify the customer's identity for order-specific operations
            - Be empathetic when customers have issues
            $customerContext
        """.trimIndent()
    }

    /**
     * Process a user message and generate a response using the Koog agent.
     *
     * @param userMessage The user's message.
     * @param conversationHistory The conversation history for context retention.
     * @return The agent's response.
     */
    suspend fun processMessage(
        userMessage: String,
        conversationHistory: List<org.example.mykmpapp.data.ai.model.Message> = emptyList()
    ): String {
        // Auto-identify customer if email provided and not yet identified
        val emailRegex = Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}")
        val emailMatch = emailRegex.find(userMessage)
        if (emailMatch != null && currentCustomer == null) {
            val customer = identifyCustomer(emailMatch.value)
            if (customer != null) {
                return "Hello ${customer.fullName}! I've identified your account. How can I help you today?"
            }
        }

        // Build agent configuration with system prompt and dynamic model
        val llmModel = createLLModel(selectedModel)

        val agentConfig = AIAgentConfig(
            prompt = prompt(
                id = "customer-service",
                params = LLMParams(
                    temperature = 0.7,
                    numberOfChoices = 1
                )
            ) {
                // System prompt
                system(buildSystemPrompt())

                // Add conversation history
                conversationHistory.forEach { msg ->
                    when (msg.role) {
                        "user" -> user(msg.content)
                        "assistant" -> assistant(msg.content)
                        "system" -> system(msg.content)
                        else -> {}  // Ignore unknown roles
                    }
                }

                // Current user message will be added by agent.run()
            },
            model = llmModel,
            maxAgentIterations = 10
        )

        // Create the Koog AI agent with tools
        val agent = AIAgent(
            promptExecutor = promptExecutor,
            agentConfig = agentConfig,
            toolRegistry = buildToolRegistry()
        )

        return try {
            // Run the agent with the user message
            val response = agent.run(userMessage)

            // Update customer session if they were just identified via tool call
            if (!isCustomerIdentified && emailMatch != null) {
                val identifiedCustomer = customerRepository.getCustomerByEmail(emailMatch.value)
                if (identifiedCustomer != null) {
                    currentCustomer = identifiedCustomer
                }
            }

            response
        } catch (e: Exception) {
            "I apologize, but I encountered an error processing your request: ${e.message}. Please try again or rephrase your question."
        } finally {
            // Close the agent to release resources
            agent.close()
        }
    }

    /**
     * Close the prompt executor when the agent is no longer needed.
     */
    fun close() {
        promptExecutor.close()
    }
}
