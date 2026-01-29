package org.example.mykmpapp

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import kotlinx.coroutines.runBlocking
import org.example.mykmpapp.data.database.DatabaseDriverFactory
import org.example.mykmpapp.data.database.DatabaseManager
import org.example.mykmpapp.di.AppContainer

fun main() {
    // Initialize database for JVM
    val databaseManager = DatabaseManager(DatabaseDriverFactory())
    AppContainer.initialize(databaseManager)
    
    // Initialize database with default data
    runBlocking {
        databaseManager.initialize()
    }
    
    application {
        Window(
            onCloseRequest = {
                databaseManager.close()
                exitApplication()
            },
            title = "MyKMPApp2025",
        ) {
            App()
        }
    }
}