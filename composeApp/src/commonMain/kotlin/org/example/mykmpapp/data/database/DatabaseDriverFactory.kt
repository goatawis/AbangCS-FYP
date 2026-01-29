package org.example.mykmpapp.data.database

import app.cash.sqldelight.db.SqlDriver

/**
 * Factory interface for creating platform-specific SQLDelight database drivers.
 * 
 * Each platform (Android, iOS, JVM, WASM) will provide its own implementation
 * of this interface to create the appropriate SQLite driver for that platform.
 */
expect class DatabaseDriverFactory {
    /**
     * Creates a platform-specific SQLDelight driver for the ChatDatabase.
     * 
     * @return A SqlDriver instance configured for the current platform
     */
    fun createDriver(): SqlDriver
}