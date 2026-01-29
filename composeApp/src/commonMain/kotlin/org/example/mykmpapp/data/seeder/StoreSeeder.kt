package org.example.mykmpapp.data.seeder

import org.example.mykmpapp.data.repository.ecommerce.StoreRepository
import org.example.mykmpapp.data.repository.ecommerce.StoreInventoryRepository

class StoreSeeder (
    private val storeRepository: StoreRepository,
    private val storeInventoryRepository: StoreInventoryRepository
){
    fun seedIfNeeded() {
        // Only seed if no stores exist
        if (storeRepository.getStoreCount() > 0) return

        seedStores()
        seedInventory()
    }

    private fun seedStores() {

        storeRepository.insertStore(
            name = "CRUMBBS HQ",
            addressLine1 = "9, Jalan USJ 10/1a, Taipan Business Centre",
            city = "Subang Jaya",
            state = "Selangor",
            zipCode = "47620",
            phoneNumber = "+60 3-1234 5678",
            operatingHours = "Mon-Sun: 10AM - 9PM",
            manager = "Chong Xin Jiang",
            latitude = 3.0492867284672744,
            longitude = 101.58574068956712

        )

        storeRepository.insertStore(
            name = "CRUMBBS Store",
            addressLine1 = "51A, Jalan Bandar Rawang 2, Pusat Bandar Rawang",
            city = "Rawang",
            state = "Selangor",
            zipCode = "48000",
            phoneNumber = "+60 3-1234 5678",
            operatingHours = "Mon-Sun: 10AM - 9PM",
            manager = "Chong Xin Jiang",
            latitude = 3.324215147637936,
            longitude = 101.57736801023711

        )
    }

    private fun seedInventory() {
        storeInventoryRepository.insertInventory(
            storeId = 1,
            variantId = 1,
            quantity = 50
        )

        storeInventoryRepository.insertInventory(
            storeId = 2,
            variantId = 5,
            quantity = 10
        )

    }
}