package org.example.mykmpapp.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest

/**
 * Base class for tests that use coroutines.
 * Automatically sets up TestDispatcher before each test.
 *
 * Usage:
 * ```kotlin
 * class MyViewModelTest : CoroutineTest() {
 *     @Test
 *     fun `test something`() = runTest {
 *         // Your test code here
 *     }
 * }
 * ```
 */
abstract class CoroutineTest {
    protected val testDispatcher: TestDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setupDispatchers() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardownDispatchers() {
        Dispatchers.resetMain()
    }
}
