package com.company.smarthome.core.ui.base

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class LumoraBaseViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: TestViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        viewModel = TestViewModel()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial error state should be null`() = runTest {
        val errorState = viewModel.errorState.first()
        assertNull(errorState)
    }

    @Test
    fun `initial loading state should be false`() = runTest {
        val loadingState = viewModel.isLoading.first()
        assertFalse(loadingState)
    }

    @Test
    fun `showError should update error state`() = runTest {
        val errorMessage = "Test error message"
        
        viewModel.testShowError(errorMessage)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val errorState = viewModel.errorState.first()
        assertEquals(errorMessage, errorState)
    }

    @Test
    fun `clearError should reset error state to null`() = runTest {
        val errorMessage = "Test error message"
        
        viewModel.testShowError(errorMessage)
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.clearError()
        testDispatcher.scheduler.advanceUntilIdle()
        
        val errorState = viewModel.errorState.first()
        assertNull(errorState)
    }

    @Test
    fun `setLoading true should update loading state`() = runTest {
        viewModel.testSetLoading(true)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val loadingState = viewModel.isLoading.first()
        assertTrue(loadingState)
    }

    @Test
    fun `setLoading false should update loading state`() = runTest {
        viewModel.testSetLoading(true)
        testDispatcher.scheduler.advanceUntilIdle()
        
        viewModel.testSetLoading(false)
        testDispatcher.scheduler.advanceUntilIdle()
        
        val loadingState = viewModel.isLoading.first()
        assertFalse(loadingState)
    }

    @Test
    fun `multiple error messages should update state correctly`() = runTest {
        val firstError = "First error"
        val secondError = "Second error"
        
        viewModel.testShowError(firstError)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(firstError, viewModel.errorState.first())
        
        viewModel.testShowError(secondError)
        testDispatcher.scheduler.advanceUntilIdle()
        assertEquals(secondError, viewModel.errorState.first())
    }

    // Test implementation of LumoraBaseViewModel
    private class TestViewModel : LumoraBaseViewModel() {
        fun testShowError(message: String) = showError(message)
        fun testSetLoading(loading: Boolean) = setLoading(loading)
    }
}
