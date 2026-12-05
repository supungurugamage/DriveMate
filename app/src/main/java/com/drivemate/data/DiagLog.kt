package com.drivemate.data

import android.content.Context
import java.io.File
import java.time.LocalDateTime

/** Tiny local text log (no network). Capped at ~200 KB. */
object DiagLog {
    private const val MAX_BYTES = 200_000L
    private var file: File? = null

    fun init(context: Context) {
        if (file == null) file = File(context.applicationContext.filesDir, "drivemate.log")
    }

    @Synchronized
    fun add(line: String) {
        val f = file ?: return
        try {
            if (f.exists() && f.length() > MAX_BYTES) {
                val tail = f.readLines().takeLast(500)
                f.writeText(tail.joinToString("\n", postfix = "\n"))
            }
            f.appendText("${LocalDateTime.now().withNano(0)}  $line\n")
        } catch (_: Exception) { /* logging must never crash the app */ }
    }

    @Synchronized
    fun read(): String = try { file?.takeIf { it.exists() }?.readText().orEmpty() } catch (_: Exception) { "" }

    @Synchronized
    fun clear() { try { file?.writeText("") } catch (_: Exception) { } }
}
