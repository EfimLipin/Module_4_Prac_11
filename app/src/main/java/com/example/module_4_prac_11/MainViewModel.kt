package com.example.module_4_prac_11

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class AlarmState(
    val isEnabled: Boolean = false,
    val nextAlarmTime: String? = null,
    val isToday: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val scheduler = AlarmScheduler(application)

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<AlarmState> = _state.asStateFlow()

    private fun loadInitialState(): AlarmState {
        val isEnabled = scheduler.isAlarmEnabled()
        return if (isEnabled) {
            AlarmState(
                isEnabled = true,
                nextAlarmTime = formatTime(scheduler.calculateNextAlarmTime()),
                isToday = scheduler.isAlarmToday()
            )
        } else {
            AlarmState()
        }
    }

    fun enableReminder() {
        val alarmTime = scheduler.scheduleAlarm()
        _state.value = AlarmState(
            isEnabled = true,
            nextAlarmTime = formatTime(alarmTime),
            isToday = scheduler.isAlarmToday()
        )
    }

    fun disableReminder() {
        scheduler.cancelAlarm()
        _state.value = AlarmState(isEnabled = false)
    }

    fun toggleReminder() {
        if (_state.value.isEnabled) {
            disableReminder()
        } else {
            enableReminder()
        }
    }

    private fun formatTime(timeMillis: Long): String {
        val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        return dateFormat.format(Date(timeMillis))
    }
}
