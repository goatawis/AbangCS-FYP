package org.example.mykmpapp.data.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import org.example.mykmpapp.database.ChatDatabase

/**
 * Android implementation of DatabaseDriverFactory.
 *
 * Uses AndroidSqliteDriver to create a SQLite database driver for Android.
 * All tables are managed by SQLDelight schema files (*.sq).
 */
actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(
            schema = ChatDatabase.Schema,
            context = context,
            name = "chat_database.db"
        )
    }
}