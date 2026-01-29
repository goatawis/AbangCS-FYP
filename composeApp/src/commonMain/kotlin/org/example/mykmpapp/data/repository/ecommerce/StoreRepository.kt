package org.example.mykmpapp.data.repository.ecommerce

import org.example.mykmpapp.database.ChatDatabase
import org.example.mykmpapp.database.Store

/**
 * Repository for managing store data
 */
class StoreRepository(private val database: ChatDatabase) {

    private val queries = database.storeQueries

    fun getAllStores(): List<Store> {
        return queries.selectAll().executeAsList()
    }

    fun getStoreById(id: Long): Store? {
        return queries.selectById(id).executeAsOneOrNull()
    }

    fun getStoresByName(name: String): List<Store> {
        return queries.selectByName(name).executeAsList()
    }

    fun getStoresByCity(city: String): List<Store> {
        return queries.selectByCity(city).executeAsList()
    }

    fun getStoresByState(state: String): List<Store> {
        return queries.selectByState(state).executeAsList()
    }

    fun getAllStoresWithCoordinates(): List<Store> {
        return queries.selectAllWithCoordinates().executeAsList()
    }

    fun insertStore(
        name: String,
        addressLine1: String,
        city: String,
        state: String,
        zipCode: String,
        phoneNumber: String,
        operatingHours: String,
        manager: String,
        latitude: Double,
        longitude: Double
    ) {
        queries.insert(
            name = name,
            address_line_1 = addressLine1,
            city = city,
            state = state,
            zip_code = zipCode,
            phone_number = phoneNumber,
            operating_hours = operatingHours,
            manager = manager,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun insertStoreWithId(
        id: Long,
        name: String,
        addressLine1: String,
        city: String,
        state: String,
        zipCode: String,
        phoneNumber: String,
        operatingHours: String,
        manager: String,
        latitude: Double,
        longitude: Double
    ) {
        queries.insertWithId(
            id = id,
            name = name,
            address_line_1 = addressLine1,
            city = city,
            state = state,
            zip_code = zipCode,
            phone_number = phoneNumber,
            operating_hours = operatingHours,
            manager = manager,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun updateStore(
        id: Long,
        name: String,
        addressLine1: String,
        city: String,
        state: String,
        zipCode: String,
        phoneNumber: String,
        operatingHours: String,
        manager: String,
        latitude: Double,
        longitude: Double
    ) {
        queries.update(
            id = id,
            name = name,
            address_line_1 = addressLine1,
            city = city,
            state = state,
            zip_code = zipCode,
            phone_number = phoneNumber,
            operating_hours = operatingHours,
            manager = manager,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun deleteStore(id: Long) {
        queries.delete(id)
    }

    fun getStoreCount(): Long {
        return queries.countAll().executeAsOne()
    }

    /**
     * Calculate distance between two coordinates using Haversine formula
     * Returns distance in kilometers
     */
    fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val earthRadius = 6371.0 // Earth's radius in kilometers

        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)

        val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

        return earthRadius * c
    }

    /**
     * Find the nearest store to the given coordinates
     */
    fun findNearestStore(latitude: Double, longitude: Double): Pair<Store, Double>? {
        val stores = getAllStoresWithCoordinates()
        if (stores.isEmpty()) return null

        var nearestStore: Store? = null
        var minDistance = Double.MAX_VALUE

        for (store in stores) {
            val distance = calculateDistance(latitude, longitude, store.latitude, store.longitude)
            if (distance < minDistance) {
                minDistance = distance
                nearestStore = store
            }
        }

        return nearestStore?.let { Pair(it, minDistance) }
    }

    /**
     * Find stores within a given radius (in kilometers)
     */
    fun findStoresWithinRadius(
        latitude: Double,
        longitude: Double,
        radiusKm: Double
    ): List<Pair<Store, Double>> {
        val stores = getAllStoresWithCoordinates()

        return stores.mapNotNull { store ->
            val distance = calculateDistance(latitude, longitude, store.latitude, store.longitude)
            if (distance <= radiusKm) Pair(store, distance) else null
        }.sortedBy { it.second }
    }
}
