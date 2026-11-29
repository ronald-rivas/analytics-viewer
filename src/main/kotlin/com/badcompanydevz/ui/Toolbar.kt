package com.badcompanydevz.ui

import com.badcompanydevz.Strings
import com.intellij.icons.AllIcons
import com.intellij.ui.JBColor
import com.intellij.util.ui.JBUI
import java.awt.Component
import java.awt.Dimension
import javax.swing.Box
import javax.swing.BoxLayout
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JSeparator
import javax.swing.SwingConstants

/** Status indicator on the left; Run/Pause, Sync and Clear icons on the right, 8dp apart. */
class Toolbar(
    status: JComponent,
    onPause: () -> Unit,
    onSync: () -> Unit,
    onClear: () -> Unit,
    onSave: () -> Unit,
    onSettings: () -> Unit
) : JPanel() {
    val pauseButton = IconButton(runIcon, Strings["action_run"], onPause)
    val syncButton = IconButton(AllIcons.Actions.Refresh, Strings["action_sync"], onSync)
    val saveButton = IconButton(AllIcons.Actions.Download, Strings["action_save"], onSave)
    val clearButton = IconButton(AllIcons.Actions.GC, Strings["action_clear"], onClear)
    val settingsButton = IconButton(AllIcons.Actions.More, Strings["action_settings"], onSettings)
    val separator: Component = add(JSeparator(SwingConstants.VERTICAL).apply {
        foreground = JBColor.border()
        maximumSize = Dimension(JBUI.scale(2), JBUI.scale(16))
    })

    init {
        layout = BoxLayout(this, BoxLayout.X_AXIS)
        add(status)
        add(Box.createHorizontalGlue())
        add(pauseButton)
        add(Box.createRigidArea(Dimension(JBUI.scale(8), 0)))
        add(syncButton)
        add(Box.createRigidArea(Dimension(JBUI.scale(8), 0)))
        add(clearButton)
        add(Box.createRigidArea(Dimension(JBUI.scale(8), 0)))
        add(separator)
        add(Box.createRigidArea(Dimension(JBUI.scale(8), 0)))
        add(saveButton)
        add(Box.createRigidArea(Dimension(JBUI.scale(8), 0)))
        add(settingsButton)
    }

    companion object {
        val runIcon = AllIcons.Toolwindows.ToolWindowRun
    }
}
