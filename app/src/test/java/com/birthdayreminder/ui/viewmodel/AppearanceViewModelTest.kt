package com.birthdayreminder.ui.viewmodel

import app.cash.turbine.test
import com.birthdayreminder.data.settings.SettingsRepository
import com.birthdayreminder.ui.theme.BdAccent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AppearanceViewModelTest {
    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `the initial accent is Aqua while the stored value is read`() =
        runTest {
            val viewModel = AppearanceViewModel(FakeSettingsRepository(BdAccent.Aqua))

            viewModel.accent.test {
                assertEquals(BdAccent.Aqua, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
        }

    @Test
    fun `select writes once and re-emits the choice`() =
        runTest {
            val repository = FakeSettingsRepository(BdAccent.Aqua)
            val viewModel = AppearanceViewModel(repository)

            viewModel.accent.test {
                assertEquals(BdAccent.Aqua, awaitItem())
                viewModel.select(BdAccent.Rose)
                assertEquals(BdAccent.Rose, awaitItem())
                assertEquals(1, repository.writes)
                cancelAndIgnoreRemainingEvents()
            }
        }

    private class FakeSettingsRepository(
        initial: BdAccent,
    ) : SettingsRepository {
        private val accentState = MutableStateFlow(initial)
        var writes = 0
            private set

        override val accent: Flow<BdAccent> = accentState

        override val defaultNotificationTime: Flow<Pair<Int, Int>> = flowOf(9 to 0)

        override suspend fun setAccent(accent: BdAccent) {
            writes++
            accentState.value = accent
        }

        override suspend fun setDefaultNotificationTime(
            hour: Int,
            minute: Int,
        ) = Unit
    }
}
