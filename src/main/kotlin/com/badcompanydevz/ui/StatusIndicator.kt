package com.badcompanydevz.ui

import com.badcompanydevz.Strings
import com.badcompanydevz.data.Adb
import com.badcompanydevz.data.AdbState
import com.intellij.openapi.Disposable
import com.intellij.openapi.application.ApplicationManager
import com.intellij.ui.JBColor
import com.intellij.ui.components.JBLabel
import com.intellij.util.concurrency.AppExecutorUtil
import com.intellij.util.ui.JBUI
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.util.concurrent.TimeUnit

/**
 * Dot that shows whether an adb device is tracked (green), not selected (orange), missing (red) or not checked yet (gray).
 * Polls adb off the UI thread and reports connection changes.
 */
class StatusIndicator(private val onConnectionChanged: (Boolean) -> Unit) : JBLabel(), Disposable {
    /** Last state seen; null until the first check completes. */
    private var state: AdbState? = null

    private val poll = AppExecutorUtil.getAppScheduledExecutorService().scheduleWithFixedDelay(
        ::check, 0, POLL_SECONDS, TimeUnit.SECONDS
    )

    private fun check() {
        val now = Adb.refreshSelection()
        ApplicationManager.getApplication().invokeLater { update(now) }
    }

    /** Re-evaluates the device right away (e.g. after the user picked another one). */
    fun checkNow() {
        AppExecutorUtil.getAppExecutorService().execute(::check)
    }

    private fun update(now: AdbState) {
        val previous = state
        if (previous == now) return
        state = now
        toolTipText = when {
            now.connected -> Strings["status_connected"]
            now.noneSelected -> Strings["status_none_selected"].format(now.deviceCount)
            else -> Strings["status_disconnected"]
        }
        repaint()
        // Only a change of tracked device matters to listeners; device-count changes just refresh the tooltip.
        if (previous == null || previous.selectedSerial != now.selectedSerial) onConnectionChanged(now.connected)
    }

    override fun getPreferredSize() = Dimension(JBUI.scale(14), JBUI.scale(22))
    override fun getMinimumSize() = preferredSize
    override fun getMaximumSize() = preferredSize

    override fun paintComponent(g: Graphics) {
        val g2 = g.create() as Graphics2D
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        val s = state
        g2.color = when {
            s == null -> JBColor.GRAY
            s.connected -> CONNECTED
            s.noneSelected -> NONE_SELECTED
            else -> DISCONNECTED
        }
        val d = JBUI.scale(8)
        g2.fillOval((width - d) / 2, (height - d) / 2, d, d)
        g2.dispose()
    }

    override fun dispose() {
        poll.cancel(true)
    }

    private companion object {
        const val POLL_SECONDS = 2L
        val CONNECTED = JBColor(0x3FB950, 0x3FB950)
        val DISCONNECTED = JBColor(0xE5534B, 0xE5534B)
        val NONE_SELECTED = JBColor(0xF0883E, 0xF0883E)
    }
}
