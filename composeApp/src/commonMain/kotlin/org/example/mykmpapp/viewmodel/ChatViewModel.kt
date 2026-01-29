package org.example.mykmpapp.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import org.example.mykmpapp.data.ai.AIModel
import org.example.mykmpapp.data.ai.model.Message
import org.example.mykmpapp.data.agent.CustomerServicePrompts.InquiryTemplates
import org.example.mykmpapp.data.agent.InquiryType
import org.example.mykmpapp.data.agent.AddressUpdateState
import org.example.mykmpapp.data.agent.AddressUpdateSession
import org.example.mykmpapp.data.agent.AddressUpdateStateMachine
import org.example.mykmpapp.data.model.Attachment
import org.example.mykmpapp.data.model.Conversation
import org.example.mykmpapp.di.AppContainer
import org.example.mykmpapp.getPlatform
import kotlin.random.Random

class ChatViewModel {
    private val viewModelScope = CoroutineScope(Dispatchers.Main)

    // Repository dependencies
    private val conversationRepository = AppContainer.conversationRepository
    private val messageRepository = AppContainer.messageRepository
    private val aiRepository = AppContainer.aiRepository
    private val taskExtractor = AppContainer.taskExtractor
    private val customerServiceAgent = AppContainer.customerServiceAgent

    // Address update state machine
    private val _addressUpdateSession = MutableStateFlow<AddressUpdateSession?>(null)
    val addressUpdateSession: StateFlow<AddressUpdateSession?> = _addressUpdateSession.asStateFlow()

    private val addressUpdateStateMachine = AddressUpdateStateMachine(
        customerRepository = AppContainer.ecommerceCustomerRepository,
        orderRepository = AppContainer.orderRepository,
        addressRepository = AppContainer.addressRepository
    )

    private val _currentConversationId = MutableStateFlow<String?>(null)

    // Selected AI model (fixed to GEMMA_3 for customer service)
    private val _selectedModel = MutableStateFlow(AIModel.GEMMA_3)
    val selectedModel: StateFlow<AIModel> = _selectedModel.asStateFlow()

    // Customer identification state
    private val _isCustomerIdentified = MutableStateFlow(false)
    val isCustomerIdentified: StateFlow<Boolean> = _isCustomerIdentified.asStateFlow()

    private val _customerName = MutableStateFlow<String?>(null)
    val customerName: StateFlow<String?> = _customerName.asStateFlow()

    // Auto task extraction setting
    private val _autoTaskExtractionEnabled = MutableStateFlow(true)
    val autoTaskExtractionEnabled: StateFlow<Boolean> = _autoTaskExtractionEnabled.asStateFlow()
    
    // Observe current conversation with its messages
    val conversationState: StateFlow<Conversation> = run {
        val stateFlow = MutableStateFlow(Conversation.createWithWelcomeMessage())
        viewModelScope.launch {
            _currentConversationId
                .flatMapLatest { conversationId ->
                    if (conversationId != null) {
                        val conversationFlow = conversationRepository.observeConversationById(conversationId)
                        val messages = messageRepository.observeMessagesByConversationId(conversationId)
                        combine(
                            conversationFlow,
                            messages
                        ) { conv, msgs ->
                            conv?.copy(messages = msgs) ?: Conversation.createWithWelcomeMessage()
                        }
                    } else {
                        kotlinx.coroutines.flow.flowOf(Conversation.createWithWelcomeMessage())
                    }
                }
                .collect { conversation ->
                    stateFlow.value = conversation
                }
        }
        stateFlow.asStateFlow()
    }

    // Observe all conversations for chat history
    val chatHistory: StateFlow<List<Conversation>> = conversationRepository.observeConversations()
        .let { flow ->
            val stateFlow = MutableStateFlow<List<Conversation>>(emptyList())
            viewModelScope.launch {
                flow.collect { conversations ->
                    stateFlow.value = conversations
                }
            }
            stateFlow.asStateFlow()
        }

    var inputText by mutableStateOf("")
        private set

    private val _isAiTyping = MutableStateFlow(false)
    val isAiTyping: StateFlow<Boolean> = _isAiTyping.asStateFlow()

    // Suggested prompts (customizable via Settings)
    private val _suggestedPrompts = MutableStateFlow(
        org.example.mykmpapp.data.prefs.PromptStorage.load() ?: listOf(
            "What is Kotlin Multiplatform?",
            "Explain the benefits of KMP",
            "How does KMP work?",
            "What are some popular KMP libraries?",
            "Show me a KMP code example"
        )
    )
    val suggestedPrompts: StateFlow<List<String>> = _suggestedPrompts.asStateFlow()

    fun setSuggestedPrompts(prompts: List<String>) {
        val cleaned = prompts.filter { it.isNotBlank() }.take(20)
        _suggestedPrompts.value = cleaned
        // Persist
        org.example.mykmpapp.data.prefs.PromptStorage.save(cleaned)
    }
    fun updateSuggestedPrompt(index: Int, value: String) {
        val list = _suggestedPrompts.value.toMutableList()
        if (index in list.indices) {
            list[index] = value
            _suggestedPrompts.value = list
        }
    }
    fun addSuggestedPrompt(value: String = "") {
        val list = _suggestedPrompts.value.toMutableList()
        if (list.size < 20) list.add(value)
        _suggestedPrompts.value = list
        org.example.mykmpapp.data.prefs.PromptStorage.save(list)
    }
    fun removeSuggestedPrompt(index: Int) {
        val list = _suggestedPrompts.value.toMutableList()
        if (index in list.indices) {
            list.removeAt(index)
            _suggestedPrompts.value = list
            org.example.mykmpapp.data.prefs.PromptStorage.save(list)
        }
    }

    // State for API error messages
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    // State for file attachment
    var pendingAttachment by mutableStateOf<Attachment?>(null)
        private set

    fun updateInputText(text: String) {
        inputText = text
    }

    fun sendMessage() {
        val text = inputText.trim()
        val attachment = pendingAttachment
        
        if (text.isEmpty() && attachment == null) return

        sendMessage(text, attachment)

        // Clear input field and attachment
        inputText = ""
        pendingAttachment = null
    }

    fun sendMessage(text: String, attachment: Attachment? = null) {
        viewModelScope.launch {
            val currentConversationId = _currentConversationId.value
            val conversationId = if (currentConversationId == null) {
                // Create new conversation with customer service title
                val title = "Customer Service"
                val newConversation = conversationRepository.createConversation(title)
                _currentConversationId.value = newConversation.id
                newConversation.id
            } else {
                conversationRepository.updateConversationTimestamp(currentConversationId)
                currentConversationId
            }

            // Create and save user message
            val userMessage = org.example.mykmpapp.data.model.Message.createUserMessage(
                content = text,
                conversationId = conversationId,
                attachment = attachment
            )
            messageRepository.insertMessage(userMessage)

            // Extract tasks from user message if enabled
            if (_autoTaskExtractionEnabled.value && text.isNotEmpty()) {
                extractAndAddTasks(text, conversationId, userMessage.id)
            }

            // CHECK: Are we in address update flow?
            val session = _addressUpdateSession.value
            if (session != null && session.currentState !is AddressUpdateState.Idle) {
                // Process through state machine instead of LLM
                processAddressUpdateInput(text, conversationId)
                return@launch // Skip LLM processing
            }

            // CHECK: Is this starting an address update?
            val lowerText = text.lowercase()
            if (lowerText.contains("address") && (lowerText.contains("update") || lowerText.contains("change") || lowerText.contains("modify"))) {
                // Start address update flow
                startAddressUpdateFlow(conversationId)
                return@launch // Skip LLM processing
            }

            // Handle slash commands (e.g., /help, /note, /summarize)
            val handled = if (text.startsWith("/")) {
                handleSlashCommand(text, conversationId)
            } else false

            // If not handled by a command, generate AI response
            if (!handled && text.isNotEmpty()) {
                generateAiResponse(text, conversationId)
            }
        }
    }

//    fun selectFile() {
//        viewModelScope.launch {
//            val attachment = getPlatform().pickFile()
//            pendingAttachment = attachment
//        }
//    }

//    fun regenerateResponseForMessage(messageId: String) {
//        viewModelScope.launch {
//            try {
//                val conv = conversationState.value
//                val convId = conv.id
//                // Find target message in current state
//                val messages = conv.messages
//                val targetIndex = messages.indexOfFirst { it.id == messageId }
//                if (targetIndex == -1) return@launch
//                val target = messages[targetIndex]
//                if (target.isFromUser) return@launch
//
//                // Find the nearest previous user message to use as prompt
//                val prompt = messages.take(targetIndex).lastOrNull { it.isFromUser }?.content
//                if (prompt.isNullOrBlank()) return@launch
//
//                // Indicate regeneration in UI by clearing or setting placeholder
//                messageRepository.updateMessageContent(messageId, "Regenerating…")
//                conversationRepository.updateConversationTimestamp(convId)
//
//                // Generate response using CustomerServiceAgent
//                val response = customerServiceAgent.processMessage(
//                    userMessage = prompt
//                )
//
//                // Update customer identification state
//                _isCustomerIdentified.value = customerServiceAgent.isCustomerIdentified
//                _customerName.value = customerServiceAgent.customerName
//
//                // Update the existing AI message with new content
//                messageRepository.updateMessageContent(messageId, response)
//                conversationRepository.updateConversationTimestamp(convId)
//            } catch (e: Exception) {
//                // Set error text in the same message
//                try {
//                    val convId = conversationState.value.id
//                    messageRepository.updateMessageContent(messageId, "Error: ${e.message ?: "Failed to regenerate"}")
//                    conversationRepository.updateConversationTimestamp(convId)
//                } catch (_: Exception) {}
//            }
//        }
//    }

    /**
     * Start the address update flow with the state machine.
     */
    private fun startAddressUpdateFlow(conversationId: String) {
        viewModelScope.launch {
            try {
                // Initialize state machine
                val (initialState, message) = addressUpdateStateMachine.processInput(
                    input = "",
                    currentState = AddressUpdateState.Idle
                )

                _addressUpdateSession.value = AddressUpdateSession(
                    currentState = initialState,
                    conversationId = conversationId
                )

                // Send system response
                val systemMessage = org.example.mykmpapp.data.model.Message.createAiMessage(
                    content = message,
                    conversationId = conversationId
                )
                messageRepository.insertMessage(systemMessage)
                conversationRepository.updateConversationTimestamp(conversationId)
            } catch (e: Exception) {
                val errorMessage = org.example.mykmpapp.data.model.Message.createErrorMessage(
                    conversationId = conversationId,
                    content = "Error starting address update: ${e.message}"
                )
                messageRepository.insertMessage(errorMessage)
            }
        }
    }

    /**
     * Process user input through the address update state machine.
     */
    private fun processAddressUpdateInput(userInput: String, conversationId: String) {
        viewModelScope.launch {
            _isAiTyping.value = true

            try {
                val session = _addressUpdateSession.value ?: return@launch

                // Process through state machine
                val (nextState, responseMessage) = addressUpdateStateMachine.processInput(
                    input = userInput,
                    currentState = session.currentState
                )

                // Update session state
                _addressUpdateSession.value = session.copy(currentState = nextState)

                // Send system response
                val systemMessage = org.example.mykmpapp.data.model.Message.createAiMessage(
                    content = responseMessage,
                    conversationId = conversationId
                )
                messageRepository.insertMessage(systemMessage)
                conversationRepository.updateConversationTimestamp(conversationId)

                // Check if flow is completed
                if (nextState is AddressUpdateState.Completed) {
                    // Send confirmation email if successful (non-blocking)
                    if (nextState.success) {
                        sendAddressUpdateConfirmationEmail(
                            state = session.currentState as? AddressUpdateState.AwaitingAddress,
                            userInput = userInput
                        )
                    }

                    // Reset session after completion
                    _addressUpdateSession.value = null
                }
            } catch (e: Exception) {
                val errorMessage = org.example.mykmpapp.data.model.Message.createErrorMessage(
                    conversationId = conversationId,
                    content = "Error processing address update: ${e.message}"
                )
                messageRepository.insertMessage(errorMessage)
            } finally {
                _isAiTyping.value = false
            }
        }
    }

    /**
     * Sends address update confirmation email asynchronously.
     * Non-blocking - doesn't affect UI flow if email fails.
     */
    private fun sendAddressUpdateConfirmationEmail(
        state: AddressUpdateState.AwaitingAddress?,
        userInput: String
    ) {
        if (state == null) return

        // Parse address from user input
        val parts = userInput.split(",").map { it.trim() }
        if (parts.size != 3) return

        val (street, city, postcode) = parts

        // Send email in background
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val success = AppContainer.emailService.sendAddressUpdateConfirmation(
                    customerEmail = state.email,
                    orderNumber = state.orderNumber,
                    street = street,
                    city = city,
                    postcode = postcode
                )

                if (success) {
                    println("✓ Confirmation email sent to ${state.email}")
                } else {
                    println("⚠ Failed to send email (check credentials)")
                }
            } catch (e: Exception) {
                println("❌ Email error: ${e.message}")
            }
        }
    }

    private fun generateAiResponse(userMessage: String, conversationId: String) {
        viewModelScope.launch {
            _isAiTyping.value = true
            _errorMessage.value = null

            try {
                // Create and save typing indicator
                val typingMessage = org.example.mykmpapp.data.model.Message.createTypingIndicator(conversationId)
                messageRepository.insertMessage(typingMessage)

                // Build conversation history
                val history = buildConversationHistory(conversationId)

                // Generate response using CustomerServiceAgent with conversation history
                val response = customerServiceAgent.processMessage(
                    userMessage = userMessage,
                    conversationHistory = history
                )

                // Update customer identification state
                _isCustomerIdentified.value = customerServiceAgent.isCustomerIdentified
                _customerName.value = customerServiceAgent.customerName

                // Remove typing indicator
                messageRepository.removeTypingIndicators(conversationId)

                // Create and save AI response
                val aiMessage = org.example.mykmpapp.data.model.Message.createAiMessage(
                    content = response,
                    conversationId = conversationId
                )
                messageRepository.insertMessage(aiMessage)

                // Update conversation timestamp
                conversationRepository.updateConversationTimestamp(conversationId)
            } catch (e: Exception) {
                // Remove typing indicator
                messageRepository.removeTypingIndicators(conversationId)

                // Create and save error message
                val errorMessage = org.example.mykmpapp.data.model.Message.createErrorMessage(
                    conversationId = conversationId,
                    content = "Error: ${e.message ?: "Failed to get response from AI"}"
                )
                messageRepository.insertMessage(errorMessage)

                // Update conversation timestamp
                conversationRepository.updateConversationTimestamp(conversationId)

                // Set error message for UI
                _errorMessage.value = e.message ?: "Failed to get response from AI"
            } finally {
                _isAiTyping.value = false
            }
        }
    }

    private fun handleSlashCommand(text: String, conversationId: String): Boolean {
        // Minimal parser: command is first token, args follow
        val parts = text.trim().split(" ", limit = 2)
        val cmd = parts.firstOrNull()?.lowercase() ?: return false
        val arg = parts.getOrNull(1) ?: ""

        when (cmd) {
            "/help" -> {
                viewModelScope.launch {
                    val help = """
                        **Welcome to AbangCS! I can help you with:**
                        
                        • Order status and tracking
                        • Return and refunds
                        • Shipping address updates
                        
                        Bear in mind that you are chatting with an AI agent
                        
                    """.trimIndent()
                    val msg = org.example.mykmpapp.data.model.Message.createAiMessage(
                        content = help,
                        conversationId = conversationId
                    )
                    messageRepository.insertMessage(msg)
                    conversationRepository.updateConversationTimestamp(conversationId)
                }
                return true
            }
            "/note" -> {
                if (arg.isBlank()) return true
                viewModelScope.launch {
                    val msg = org.example.mykmpapp.data.model.Message.createAiMessage(
                        content = "📝 Saved note: $arg",
                        conversationId = conversationId
                    )
                    messageRepository.insertMessage(msg)
                    conversationRepository.updateConversationTimestamp(conversationId)
                }
                return true
            }
            "/summarize" -> {
                if (arg.isBlank()) return true
                viewModelScope.launch {
                    // Very simple mock summary
                    val summary = if (arg.length <= 100) arg else arg.take(97) + "…"
                    val msg = org.example.mykmpapp.data.model.Message.createAiMessage(
                        content = "**Summary:** $summary",
                        conversationId = conversationId
                    )
                    messageRepository.insertMessage(msg)
                    conversationRepository.updateConversationTimestamp(conversationId)
                }
                return true
            }
            "/todo" -> {
                if (arg.isBlank()) return true
                addTask(arg)
                viewModelScope.launch {
                    val msg = org.example.mykmpapp.data.model.Message.createAiMessage(
                        content = "✅ Added to tasks: $arg",
                        conversationId = conversationId
                    )
                    messageRepository.insertMessage(msg)
                    conversationRepository.updateConversationTimestamp(conversationId)
                }
                return true
            }
        }
        return false
    }

    // --- Simple in-memory Tasks store for MVP ---
    private val _tasks = MutableStateFlow<List<org.example.mykmpapp.data.model.Task>>(emptyList())
    val tasks: StateFlow<List<org.example.mykmpapp.data.model.Task>> = _tasks.asStateFlow()

    private fun addTask(title: String) {
        _tasks.update { it + org.example.mykmpapp.data.model.Task.create(title) }
    }

    private fun addAutoExtractedTask(title: String, conversationId: String, messageId: String) {
        _tasks.update {
            it + org.example.mykmpapp.data.model.Task.createAutoExtracted(
                title = title,
                conversationId = conversationId,
                messageId = messageId
            )
        }
    }

    /**
     * Extracts tasks from a message using AI and adds them to the task list.
     */
    private fun extractAndAddTasks(message: String, conversationId: String, messageId: String) {
        // Quick filter to avoid unnecessary AI calls
        if (!taskExtractor.messageContainsPotentialTasks(message)) {
            return
        }

        viewModelScope.launch {
            try {
                val extractedTasks = taskExtractor.extractTasksFromMessage(
                    message = message,
                    model = _selectedModel.value
                )

                extractedTasks.forEach { taskTitle ->
                    addAutoExtractedTask(taskTitle, conversationId, messageId)
                }
            } catch (e: Exception) {
                // Silently fail - task extraction is non-critical
            }
        }
    }

    fun toggleTaskExtraction(enabled: Boolean) {
        _autoTaskExtractionEnabled.value = enabled
    }

    fun toggleTask(taskId: String) {
        _tasks.update { tasks ->
            tasks.map { task ->
                if (task.id == taskId) {
                    task.copy(completed = !task.completed)
                } else {
                    task
                }
            }
        }
    }

    fun deleteTask(taskId: String) {
        _tasks.update { tasks ->
            tasks.filter { it.id != taskId }
        }
    }

    private suspend fun buildConversationHistory(conversationId: String): List<Message> {
        // Get the last 20 messages for context retention (configurable via constant)
        val historyLimit = 20L
        val recentMessages = messageRepository.getLastNMessages(conversationId, historyLimit)

        // Convert to AI Message format (role + content)
        return recentMessages.map { msg ->
            Message(
                role = if (msg.isFromUser) "user" else "assistant",
                content = msg.content
            )
        }
    }

    fun setSelectedModel(model: AIModel) {
        _selectedModel.value = model
        // Sync the model to the customer service agent
        customerServiceAgent.setModel(model)
    }

    fun startNewConversation() {
        _currentConversationId.value = null
        // Reset the customer service agent session
        customerServiceAgent.resetSession()
        _isCustomerIdentified.value = false
        _customerName.value = null
    }

    /**
     * Start a new inquiry with a specific type.
     * This sends the inquiry template as the first AI message.
     */
    fun startInquiry(inquiryType: InquiryType) {
        viewModelScope.launch {
            // Create new conversation
            val title = when (inquiryType) {
                InquiryType.ORDER_STATUS -> "Order Status Inquiry"
                InquiryType.RETURNS -> "Return Request"
                InquiryType.REFUNDS -> "Refund Request"
                InquiryType.ADDRESS_UPDATE -> "Address Update"
                InquiryType.GENERAL -> "Customer Service"
            }

            val newConversation = conversationRepository.createConversation(title)
            _currentConversationId.value = newConversation.id

            // Special handling for ADDRESS_UPDATE - start state machine
            if (inquiryType == InquiryType.ADDRESS_UPDATE) {
                startAddressUpdateFlow(newConversation.id)
            } else {
                // Normal template flow for other inquiry types
                val template = InquiryTemplates.getTemplate(inquiryType)
                val aiMessage = org.example.mykmpapp.data.model.Message.createAiMessage(
                    content = template,
                    conversationId = newConversation.id
                )
                messageRepository.insertMessage(aiMessage)
                conversationRepository.updateConversationTimestamp(newConversation.id)
            }
        }
    }

    fun loadConversation(conversation: Conversation) {
        _currentConversationId.value = conversation.id
    }

    fun deleteConversation(conversation: Conversation) {
        viewModelScope.launch {
            conversationRepository.deleteConversation(conversation.id)

            // If we're deleting the current conversation, start a new one
            if (_currentConversationId.value == conversation.id) {
                startNewConversation()
            }
        }
    }

    fun updateChatTitle(newTitle: String) {
        viewModelScope.launch {
            val conversationId = _currentConversationId.value
            if (conversationId != null && newTitle.isNotBlank()) {
                conversationRepository.updateConversationTitle(conversationId, newTitle.trim())
            }
        }
    }

    fun clearAttachment() {
        pendingAttachment = null
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
