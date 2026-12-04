package com.birthdayreminder.data.settings

import android.content.Context
import androidx.core.content.edit
import com.birthdayreminder.ui.theme.BdAccent
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : SettingsRepository {
        private val prefs = context.getSharedPreferences("app_settings", Context.MODE_PRIVATE)

        private val _accent = MutableStateFlow(BdAccent.fromStorage(prefs.getString(KEY_ACCENT, null)))
        override val accent: Flow<BdAccent> = _accent.asStateFlow()

        override suspend fun setAccent(accent: BdAccent) {
            prefs.edit {
                putString(KEY_ACCENT, accent.name)
            }
            _accent.value = accent
        }

        private val _defaultNotificationTime =
            MutableStateFlow(
                Pair(prefs.getInt(KEY_NOTIF_HOUR, 9), prefs.getInt(KEY_NOTIF_MINUTE, 0)),
            )
        override val defaultNotificationTime: Flow<Pair<Int, Int>> = _defaultNotificationTime.asStateFlow()

        override suspend fun setDefaultNotificationTime(
            hour: Int,
            minute: Int,
        ) {
            prefs.edit {
                putInt(KEY_NOTIF_HOUR, hour)
                putInt(KEY_NOTIF_MINUTE, minute)
            }
            _defaultNotificationTime.value = Pair(hour, minute)
        }

        companion object {
            private const val KEY_ACCENT = "accent"
            private const val KEY_NOTIF_HOUR = "default_notif_hour"
            private const val KEY_NOTIF_MINUTE = "default_notif_minute"
        }
    }
