package org.example.mykmpapp.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock
import org.example.mykmpapp.data.model.User
import org.example.mykmpapp.database.ChatDatabase
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Repository class for managing user data operations.
 * 
 * Provides methods to create, read, update, and delete users
 * using SQLDelight database operations with coroutines support.
 */
class UserRepository(private val database: ChatDatabase) {
    
    /**
     * Observes all users as a Flow.
     * 
     * @return Flow of list of users ordered by name
     */
    fun observeUsers(): Flow<List<User>> {
        return database.userQueries
            .selectAllUsers()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { dbUsers ->
                dbUsers.map { it.toUser() }
            }
    }
    
    /**
     * Gets a specific user by ID.
     * 
     * @param id The user ID
     * @return The user if found, null otherwise
     */
    suspend fun getUserById(id: String): User? = withContext(Dispatchers.Default) {
        database.userQueries
            .selectUserById(id)
            .executeAsOneOrNull()
            ?.toUser()
    }
    
    /**
     * Inserts or updates a user in the database.
     * 
     * @param user The user to save
     */
    suspend fun saveUser(user: User) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        
        database.userQueries.insertUser(
            id = user.id,
            name = user.name,
            avatar_url = user.avatarUrl,
            profile_color = user.profileColor.toArgb().toLong(),
            is_ai = if (user.isAi) 1L else 0L,
            created_at = now,
            last_active = now
        )
    }
    
    /**
     * Updates user information.
     * 
     * @param user The user with updated information
     */
    suspend fun updateUser(user: User) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        
        database.userQueries.updateUser(
            name = user.name,
            avatar_url = user.avatarUrl,
            profile_color = user.profileColor.toArgb().toLong(),
            last_active = now,
            id = user.id
        )
    }
    
    /**
     * Updates a user's last active timestamp.
     * 
     * @param id The user ID
     */
    suspend fun updateUserLastActive(id: String) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        database.userQueries.updateUserLastActive(
            last_active = now,
            id = id
        )
    }
    
    /**
     * Deletes a user.
     * 
     * @param id The user ID
     */
    suspend fun deleteUser(id: String) = withContext(Dispatchers.Default) {
        database.userQueries.deleteUser(id)
    }
    
    /**
     * Checks if a user exists.
     * 
     * @param id The user ID
     * @return True if user exists, false otherwise
     */
    suspend fun userExists(id: String): Boolean = withContext(Dispatchers.Default) {
        database.userQueries.userExists(id).executeAsOne()
    }
    
    /**
     * Initializes default users if they don't exist.
     */
    suspend fun initializeDefaultUsers() = withContext(Dispatchers.Default) {
        // Initialize predefined users if they don't exist
        if (!userExists(User.CURRENT_USER.id)) {
            saveUser(User.CURRENT_USER)
        }
        if (!userExists(User.AI_ASSISTANT.id)) {
            saveUser(User.AI_ASSISTANT)
        }
        if (!userExists(User.SYSTEM.id)) {
            saveUser(User.SYSTEM)
        }
    }
}

/**
 * Extension function to convert database user to domain model.
 */
private fun org.example.mykmpapp.database.User.toUser(): User {
    return User(
        id = id,
        name = name,
        avatarUrl = avatar_url,
        profileColor = Color(profile_color.toInt()),
        isAi = is_ai == 1L
    )
}