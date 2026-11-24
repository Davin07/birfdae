package com.birthdayreminder.data.settings

import com.birthdayreminder.ui.theme.BdAccent
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val accent: Flow<BdAccent>
    val defaultNotificationTime: Flow<Pair<Int, Int>>

    suspend fun setAccent(accent: BdAccent)

    suspend fun setDefaultNotificationTime(
        hour: Int,
        minute: Int,
    )
}
