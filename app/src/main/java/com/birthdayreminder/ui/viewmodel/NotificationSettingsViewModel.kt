package com.birthdayreminder.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.birthdayreminder.data.notification.NotificationHelper
import com.birthdayreminder.data.repository.BirthdayRepository
import com.birthdayreminder.data.settings.SettingsRepository
import com.birthdayreminder.ui.theme.BdAccent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationSettingsUiState(
    val areNotificationsEnabled: Boolean = false,
    val isLoading: Boolean = false,
    val defaultHour: Int = 9,
    val defaultMinute: Int = 0,
    val totalPeople: Int = 0,
    val customReminders: Int = 0,
    val accent: BdAccent = BdAccent.Aqua,
)

@HiltViewModel
class NotificationSettingsViewModel
    @Inject
    constructor(
        private val notificationHelper: NotificationHelper,
        private val settingsRepository: SettingsRepository,
        private val birthdayRepository: BirthdayRepository,
    ) : ViewModel() {
        private val _uiState = MutableStateFlow(NotificationSettingsUiState())
        val uiState: StateFlow<NotificationSettingsUiState> = _uiState.asStateFlow()

        init {
            checkNotificationPermission()
            viewModelScope.launch {
                settingsRepository.defaultNotificationTime.collect { (h, m) ->
                    _uiState.update { it.copy(defaultHour = h, defaultMinute = m) }
                }
            }
            viewModelScope.launch {
                settingsRepository.accent.collect { accent ->
                    _uiState.update { it.copy(accent = accent) }
                }
            }
            viewModelScope.launch {
                birthdayRepository.getAllBirthdays().collect { birthdays ->
                    val custom =
                        birthdays.count {
                            it.notificationsEnabled &&
                                (it.notificationTime != null || it.advanceNotificationDays != 0)
                        }
                    _uiState.update {
                        it.copy(totalPeople = birthdays.size, customReminders = custom)
                    }
                }
            }
        }

        private fun checkNotificationPermission() {
            viewModelScope.launch {
                val enabled = notificationHelper.areNotificationsEnabled()
                _uiState.update { it.copy(areNotificationsEnabled = enabled) }
            }
        }

        fun refreshNotificationStatus() {
            checkNotificationPermission()
        }

        fun updateDefaultTime(
            hour: Int,
            minute: Int,
        ) {
            viewModelScope.launch {
                settingsRepository.setDefaultNotificationTime(hour, minute)
            }
        }
    }
