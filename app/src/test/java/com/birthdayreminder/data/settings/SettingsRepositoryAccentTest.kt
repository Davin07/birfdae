package com.birthdayreminder.data.settings

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import app.cash.turbine.test
import com.birthdayreminder.ui.theme.BdAccent
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Accent persistence on the real SharedPreferences implementation.
 *
 * The stored value is a display name, so stale, wrongly-cased or unknown
 * values must resolve to Aqua rather than crashing or leaving the app with no
 * theme.
 */
@RunWith(RobolectricTestRunner::class)
class SettingsRepositoryAccentTest {
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        prefs().edit().clear().commit()
    }

    @After
    fun tearDown() {
        prefs().edit().clear().commit()
    }

    @Test
    fun `default is Aqua`() =
        runTest {
            assertEquals(BdAccent.Aqua, repository().accent.first())
        }

    @Test
    fun `setAccent is observable and writes the stored name`() =
        runTest {
            val repository = repository()

            repository.accent.test {
                assertEquals(BdAccent.Aqua, awaitItem())
                repository.setAccent(BdAccent.Rose)
                assertEquals(BdAccent.Rose, awaitItem())
                cancelAndIgnoreRemainingEvents()
            }
            assertEquals("Rose", prefs().getString("accent", null))
        }

    @Test
    fun `a persisted JADE re-reads as Jade`() =
        runTest {
            prefs().edit().putString("accent", "JADE").commit()

            assertEquals(BdAccent.Jade, repository().accent.first())
        }

    @Test
    fun `an unknown stored value re-reads as Aqua`() =
        runTest {
            prefs().edit().putString("accent", "not-a-theme").commit()

            assertEquals(BdAccent.Aqua, repository().accent.first())
        }

    @Test
    fun `the old Material You key is ignored`() =
        runTest {
            prefs().edit().putBoolean("material_you_enabled", true).commit()

            assertEquals(BdAccent.Aqua, repository().accent.first())
        }

    private fun repository() = SettingsRepositoryImpl(context)

    private fun prefs() = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)
}
