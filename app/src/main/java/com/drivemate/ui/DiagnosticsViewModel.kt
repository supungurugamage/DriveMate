package com.drivemate.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.drivemate.data.DiagLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiagnosticsViewModel(app: Application) : AndroidViewModel(app) {
    val log = MutableStateFlow(DiagLog.read())
    val exportMessage = MutableStateFlow<String?>(null)

    fun refresh() { log.value = DiagLog.read() }
    fun clear() { DiagLog.clear(); refresh() }

    /** Writes the log to a file the user picked (Storage Access Framework - no storage permission needed). */
    fun export(uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                try {
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use {
                        it.write(DiagLog.read().toByteArray())
                    } != null
                } catch (e: Exception) { false }
            }
            exportMessage.value = if (ok) "Log exported" else "Export failed"
        }
    }
}
