package org.example.mykmpapp.data.agent.tools

import ai.koog.agents.core.tools.annotations.LLMDescription
import ai.koog.agents.core.tools.annotations.Tool
import ai.koog.agents.core.tools.reflect.ToolSet
import org.example.mykmpapp.data.repository.ecommerce.StoreRepository

/**
 * Tools for finding store locations and information.
 */
@LLMDescription("Tools for finding store locations and information.")
class StoreToolSet(
    private val storeRepository: StoreRepository
) : ToolSet {

    @Tool
    @LLMDescription("Get a list of all store locations.")
    suspend fun getAllStores(): String {
        val stores = storeRepository.getAllStores()
        return if (stores.isEmpty()) {
            "No store information is currently available."
        } else {
            buildString {
                appendLine("Store Locations:")
                stores.forEach { store ->
                    appendLine("- ${store.name}")
                    appendLine("  Address: ${store.address_line_1}, ${store.city}, ${store.state} ${store.zip_code}")
                    appendLine("  Phone: ${store.phone_number}")
                    appendLine("  Hours: ${store.operating_hours}")
                }
            }
        }
    }

    @Tool
    @LLMDescription("Find stores in a specific city.")
    suspend fun getStoresByCity(
        @LLMDescription("The city name to search for stores") city: String
    ): String {
        val stores = storeRepository.getStoresByCity(city)
        return if (stores.isEmpty()) {
            "No stores found in $city. Would you like to see stores in other cities?"
        } else {
            buildString {
                appendLine("Stores in $city:")
                stores.forEach { store ->
                    appendLine("- ${store.name}")
                    appendLine("  Address: ${store.address_line_1}, ${store.city}, ${store.state} ${store.zip_code}")
                    appendLine("  Phone: ${store.phone_number}")
                    appendLine("  Hours: ${store.operating_hours}")
                }
            }
        }
    }

    @Tool
    @LLMDescription("Find the nearest store to a given location using coordinates.")
    suspend fun findNearestStore(
        @LLMDescription("Latitude of the user's location") latitude: Double,
        @LLMDescription("Longitude of the user's location") longitude: Double
    ): String {
        val result = storeRepository.findNearestStore(latitude, longitude)
        return if (result == null) {
            "Unable to find nearby stores. Please check store locations by city instead."
        } else {
            val (store, distance) = result
            buildString {
                appendLine("Nearest Store:")
                appendLine("- ${store.name}")
                appendLine("  Address: ${store.address_line_1}, ${store.city}, ${store.state} ${store.zip_code}")
                appendLine("  Phone: ${store.phone_number}")
                appendLine("  Hours: ${store.operating_hours}")
                appendLine("  Distance: ${String.format("%.1f", distance)} km")
            }
        }
    }

    @Tool
    @LLMDescription("Find stores within a specified radius from a location.")
    suspend fun findStoresWithinRadius(
        @LLMDescription("Latitude of the center point") latitude: Double,
        @LLMDescription("Longitude of the center point") longitude: Double,
        @LLMDescription("Search radius in kilometers") radiusKm: Double = 50.0
    ): String {
        val stores = storeRepository.findStoresWithinRadius(latitude, longitude, radiusKm)
        return if (stores.isEmpty()) {
            "No stores found within ${radiusKm}km of the specified location."
        } else {
            buildString {
                appendLine("Stores within ${radiusKm}km:")
                stores.forEach { (store, distance) ->
                    appendLine("- ${store.name} (${String.format("%.1f", distance)} km)")
                    appendLine("  Address: ${store.address_line_1}, ${store.city}")
                    appendLine("  Phone: ${store.phone_number}")
                }
            }
        }
    }
}
