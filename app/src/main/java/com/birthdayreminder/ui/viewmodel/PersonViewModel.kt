package com.birthdayreminder.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.birthdayreminder.domain.error.ErrorHandler
import com.birthdayreminder.domain.model.BirthdayWithCountdown
import com.birthdayreminder.domain.usecase.DeleteBirthdayResult
import com.birthdayreminder.domain.usecase.DeleteBirthdayUseCase
import com.birthdayreminder.domain.usecase.GetAllBirthdaysUseCase
import com.birthdayreminder.domain.usecase.SkipBirthdayForYearUseCase
import com.birthdayreminder.domain.usecase.UpdateBirthdayResult
import com.birthdayreminder.domain.usecase.UpdateBirthdayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime
import javax.inject.Inject

/**
 * One person's countdown and reminder writes.
 *
 * The person is selected from the same sorted flow the list uses, so every
 * write shows up without this class keeping a second copy that can drift.
 */
@HiltViewModel
class PersonViewModel
    @Inject
    constructor(
        savedStateHandle: SavedStateHandle,
        getAllBirthdaysUseCase: GetAllBirthdaysUseCase,
        private val updateBirthdayUseCase: UpdateBirthdayUseCase,
        private val deleteBirthdayUseCase: DeleteBirthdayUseCase,
        private val skipBirthdayForYearUseCase: SkipBirthdayForYearUseCase,
        private val errorHandler: ErrorHandler,
    ) : ViewModel() {
        /** The route's person id; -1 when the route did not carry one. */
        val personId: Long =
            savedStateHandle.get<Long>("personId")
                ?: savedStateHandle.get<String>("personId")?.toLongOrNull()
                ?: -1L

        private val _error = MutableStateFlow<String?>(null)
        val error: StateFlow<String?> = _error.asStateFlow()

        private val _saving = MutableStateFlow(false)
        val saving: StateFlow<Boolean> = _saving.asStateFlow()

        val person: StateFlow<BirthdayWithCountdown?> =
            getAllBirthdaysUseCase
                .getAllBirthdaysSortedByNextOccurrence()
                .map { people -> people.firstOrNull { it.id == personId } }
                .catch { exception ->
                    _error.value = errorHandler.createErrorResult(exception, "load birthday").message
                    emit(null)
                }.stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5_000),
                    initialValue = null,
                )

        /**
         * Turns this person's reminder on or off.
         *
         * @param enabled the new value
         */
        fun setNotificationsEnabled(enabled: Boolean) {
            persist("toggle notifications") {
                updateBirthdayUseCase.updateBirthdayPartial(
                    birthdayId = personId,
                    notificationsEnabled = enabled,
                )
            }
        }

        /**
         * Commits the lead time and time draft.
         *
         * @param leadDays days before the birthday
         * @param time the reminder time
         */
        fun saveReminder(
            leadDays: Int,
            time: LocalTime?,
        ) {
            persist("save birthday") {
                updateBirthdayUseCase.updateBirthdayPartial(
                    birthdayId = personId,
                    advanceNotificationDays = leadDays,
                    notificationTime = time,
                )
            }
        }

        /** Toggles the single pinned person. */
        fun togglePin() {
            val current = person.value ?: return
            persist("update birthday") {
                updateBirthdayUseCase.updateBirthdayPartial(
                    birthdayId = current.id,
                    isPinned = !current.birthday.isPinned,
                )
            }
        }

        /**
         * Deletes the person, then invokes [onDeleted].
         *
         * @param onDeleted navigation callback after a successful delete
         */
        fun delete(onDeleted: () -> Unit) {
            viewModelScope.launch {
                when (val result = deleteBirthdayUseCase.deleteBirthdayById(personId)) {
                    is DeleteBirthdayResult.Success -> onDeleted()
                    is DeleteBirthdayResult.NotFound -> _error.value = result.message
                    is DeleteBirthdayResult.DatabaseError -> {
                        _error.value = result.message
                    }
                }
            }
        }

        /** Marks this year's birthday as not celebrated. */
        fun skipThisYear() {
            viewModelScope.launch {
                runCatching { skipBirthdayForYearUseCase(personId) }
                    .onFailure { _error.value = errorHandler.createErrorResult(it, "skip birthday").message }
            }
        }

        fun clearError() {
            _error.value = null
        }

        private fun persist(
            operation: String,
            update: suspend () -> UpdateBirthdayResult,
        ) {
            viewModelScope.launch {
                _saving.value = true
                try {
                    when (val result = update()) {
                        is UpdateBirthdayResult.Success -> _error.value = null
                        is UpdateBirthdayResult.ValidationError ->
                            _error.value = result.errors.joinToString(", ")
                        is UpdateBirthdayResult.NotFound -> _error.value = result.message
                        is UpdateBirthdayResult.DatabaseError ->
                            _error.value = result.exception.message ?: "Could not save"
                        is UpdateBirthdayResult.ExactAlarmPermissionNotGranted ->
                            _error.value = "Birf Dae needs alarm permission to send reminders"
                    }
                } catch (exception: Exception) {
                    _error.value = errorHandler.createErrorResult(exception, operation).message
                } finally {
                    _saving.value = false
                }
            }
        }
    }
