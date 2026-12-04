package com.birthdayreminder.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.birthdayreminder.data.settings.SettingsRepository
import com.birthdayreminder.ui.theme.BdAccent
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The Appearance picker's applied accent.
 *
 * The picker owns writes; every other screen observes the same repository
 * flow. The initial value is Aqua while the stored preference is read, as the
 * design specifies for the loading state.
 *
 * @param settingsRepository the persisted accent source
 */
@HiltViewModel
class AppearanceViewModel
    @Inject
    constructor(
        private val settingsRepository: SettingsRepository,
    ) : ViewModel() {
        val accent: StateFlow<BdAccent> =
            settingsRepository.accent.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = BdAccent.Aqua,
            )

        /**
         * Applies [accent] immediately and persists it.
         *
         * @param accent the chosen accent
         */
        fun select(accent: BdAccent) {
            viewModelScope.launch {
                settingsRepository.setAccent(accent)
            }
        }
    }
