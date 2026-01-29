package org.example.mykmpapp.data.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.worker.WebWorkerDriver
import org.example.mykmpapp.database.ChatDatabase

/**
 * WASM JS implementation of DatabaseDriverFactory.
 * 
 * Uses WebWorkerDriver to create a SQLite database driver for WASM JS platforms.
 */
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return WebWorkerDriver(
            Worker(
                js("""new URL("@cashapp/sqldelight-sqljs-worker/sqljs.worker.js", import.meta.url)""")
            )
        ).also { driver ->
            ChatDatabase.Schema.create(driver)
        }
    }
}