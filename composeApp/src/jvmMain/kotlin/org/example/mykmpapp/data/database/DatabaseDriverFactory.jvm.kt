package org.example.mykmpapp.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import org.example.mykmpapp.database.ChatDatabase
import java.io.File

/**
 * JVM (Desktop) implementation of DatabaseDriverFactory.
 * 
 * Uses JdbcSqliteDriver to create a SQLite database driver for JVM platforms.
 */
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        // Create database in user's home directory
        val databasePath = File(System.getProperty("user.home"), ".mykmpapp/chat_database.db")
        databasePath.parentFile?.mkdirs()
        
        val driver = JdbcSqliteDriver("jdbc:sqlite:${databasePath.absolutePath}")
        ChatDatabase.Schema.create(driver)
        return driver
    }
}