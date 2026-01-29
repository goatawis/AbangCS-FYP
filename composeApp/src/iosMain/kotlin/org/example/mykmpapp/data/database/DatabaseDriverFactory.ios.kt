package org.example.mykmpapp.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import org.example.mykmpapp.database.ChatDatabase

/**
 * iOS implementation of DatabaseDriverFactory.
 * 
 * Uses NativeSqliteDriver to create a SQLite database driver for iOS.
 */
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(
            schema = ChatDatabase.Schema,
            name = "chat_database.db"
        )
    }
}