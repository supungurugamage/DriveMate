package com.drivemate.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.drivemate.DriveMateApp
import com.drivemate.data.AppSettings
import com.drivemate.data.DiagState
import com.drivemate.greeting.GreetingSlot
import com.drivemate.greeting.GreetingType
import com.drivemate.tts.VoiceInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(app: Application) : AndroidViewModel(app) {
    private val a = app as DriveMateApp

    val settings: StateFlow<AppSettings?> =
        a.settingsRepo.settings.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    val diag: StateFlow<DiagState> =
        a.diagRepo.state.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DiagState())

    val voices = MutableStateFlow<List<VoiceInfo>>(emptyList())
    val voicesLoading = MutableStateFlow(false)
    val busy = MutableStateFlow(false)

    fun update(block: (AppSettings) -> AppSettings) { viewModelScope.launch { a.settingsRepo.update(block) } }
    fun updateSlot(type: GreetingType, block: (GreetingSlot) -> GreetingSlot) {
        viewModelScope.launch { a.settingsRepo.updateSlot(type, block) }
    }

    fun testVoice() {
        if (busy.value) return
        viewModelScope.launch {
            busy.value = true
            try { a.greetingPlayer.testVoice() } finally { busy.value = false }
        }
    }

    fun loadVoices(languageTag: String) {
        viewModelScope.launch {
            voicesLoading.value = true
            voices.value = a.ttsManager.listVoices(languageTag)
            voicesLoading.value = false
        }
    }
}
