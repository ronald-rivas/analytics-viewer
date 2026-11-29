package com.badcompanydevz.data

import java.io.File
import java.util.concurrent.TimeUnit

data class AdbDevice(val serial: String, val name: String)

/** Snapshot of the device selection taken on a single refresh. */
data class AdbState(val selectedSerial: String?, val noneSelected: Boolean, val deviceCount: Int) {
    val connected: Boolean get() = selectedSerial != null
}

object Adb {
    /** Serial of the device to track; null while none is chosen (e.g. several devices attached). */
    @Volatile
    var selectedSerial: String? = null
        private set

    /** True when the user explicitly applied "-none-"; disables auto-selection. */
    @Volatile
    private var noneChosen = false

    /** Selects the device to track; null means "-none-" (stop tracking, no auto-selection). */
    @Synchronized
    fun select(serial: String?) {
        noneChosen = serial == null
        selectedSerial = serial
    }

    /** Serials seen on the previous refresh, used to detect newly connected devices. */
    private var lastSerials: Set<String>? = null

    private fun path(): String {
        val exe = if (System.getProperty("os.name").startsWith("Windows")) "adb.exe" else "adb"
        val roots = listOfNotNull(
            System.getenv("ANDROID_HOME"),
            System.getenv("ANDROID_SDK_ROOT"),
            System.getenv("LOCALAPPDATA")?.let { "$it/Android/Sdk" },
            System.getProperty("user.home")?.let { "$it/Android/Sdk" },
            System.getProperty("user.home")?.let { "$it/Library/Android/sdk" }
        )
        return roots.map { File(it, "platform-tools/$exe") }
            .firstOrNull { it.isFile }?.absolutePath ?: "adb"
    }

    private fun command(serial: String?, args: Array<out String>): List<String> =
        listOf(path()) + (if (serial != null) listOf("-s", serial) else emptyList()) + args

    /** Starts adb targeting the selected device. */
    fun start(vararg args: String): Process =
        ProcessBuilder(command(selectedSerial, args)).redirectErrorStream(true).start()

    private fun output(serial: String?, vararg args: String): String? = try {
        val p = ProcessBuilder(command(serial, args)).redirectErrorStream(true).start()
        try {
            if (p.waitFor(QUERY_TIMEOUT_SECONDS, TimeUnit.SECONDS) && p.exitValue() == 0) {
                p.inputStream.bufferedReader().readText().trim()
            } else null
        } finally {
            p.destroyForcibly()
        }
    } catch (e: Exception) {
        null
    }

    /** Serials of attached devices that are ready (state "device"). */
    private fun deviceSerials(): List<String> =
        output(null, "devices")?.lines()?.drop(1)?.mapNotNull { line ->
            val parts = line.trim().split(WHITESPACE)
            if (parts.size >= 2 && parts[1] == "device") parts[0] else null
        } ?: emptyList()

    /** Attached devices with a "manufacturer model" display name. */
    fun devices(): List<AdbDevice> = deviceSerials().map { serial ->
        val manufacturer = output(serial, "shell", "getprop", "ro.product.manufacturer").orEmpty()
        val model = output(serial, "shell", "getprop", "ro.product.model").orEmpty()
        val name = "$manufacturer $model".trim().ifEmpty { serial }
        AdbDevice(serial, name)
    }

    /**
     * Keeps [selectedSerial] valid: dropped if its device vanished, auto-picked when exactly one device is attached.
     * Returns a snapshot of the resulting selection.
     */
    @Synchronized
    fun refreshSelection(): AdbState {
        val serials = deviceSerials()
        val previous = lastSerials
        lastSerials = serials.toSet()
        if (noneChosen && previous != null && serials.size == 1 && serials[0] !in previous) noneChosen = false
        if (noneChosen) {
            selectedSerial = null
            return AdbState(null, serials.isNotEmpty(), serials.size)
        }
        val current = selectedSerial
        if (current == null || current !in serials) selectedSerial = serials.singleOrNull()
        val selected = selectedSerial
        return AdbState(selected, selected == null && serials.size > 1, serials.size)
    }

    fun runAndWait(vararg args: String) {
        val p = start(*args)
        try {
            p.waitFor(RUN_TIMEOUT_SECONDS, TimeUnit.SECONDS)
        } finally {
            p.destroyForcibly()
        }
    }

    private const val QUERY_TIMEOUT_SECONDS = 3L
    private const val RUN_TIMEOUT_SECONDS = 10L
    private val WHITESPACE = Regex("\\s+")
}
