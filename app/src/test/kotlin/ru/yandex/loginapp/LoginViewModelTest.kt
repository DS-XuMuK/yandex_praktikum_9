package ru.yandex.loginapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class LoginViewModelTest {
    private lateinit var viewModel: LoginViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        viewModel = LoginViewModel()
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with empty fields sets EmptyFieldsError`() = runTest {
        viewModel.login(email = "", password = "")

        val expected = LoginScreenState.EmptyFieldsError
        val actual = viewModel.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `login with invalid email sets EmailValidationError`() = runTest {
        viewModel.login(email = "invalidEmail", password = "password")

        val expected = LoginScreenState.EmailValidationError
        val actual = viewModel.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `login with valid data sets Loading`() = runTest {
        viewModel.login(email = "correct@email", password = "password")
        testDispatcher.scheduler.runCurrent()

        val expected = LoginScreenState.Loading
        val actual = viewModel.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `login with valid data sets Loading then Success`() = runTest {
        viewModel.login(email = "correct@email", password = "password")
        testDispatcher.scheduler.runCurrent()

        val expectedFirst = LoginScreenState.Loading
        val actualFirst = viewModel.state.value

        assertEquals(expectedFirst, actualFirst)

        testDispatcher.scheduler.advanceTimeBy(4000)

        val expectedSecond = LoginScreenState.Success
        val actualSecond = viewModel.state.value

        assertEquals(expectedSecond, actualSecond)
    }
}