package com.badcompanydevz.ui

import com.badcompanydevz.Strings
import com.badcompanydevz.data.AdbDevice
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBLabel
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.DefaultComboBoxModel
import javax.swing.JComponent
import javax.swing.JPanel

/** Lets the user choose which adb device to track; "-none-" is shown when nothing is selected. */
class ConfigurationDialog(devices: List<AdbDevice>, selectedSerial: String?) : DialogWrapper(true) {
    private val none = AdbDevice("", Strings["config_none"])
    private val options = listOf(none) + devices
    private val combo = ComboBox(DefaultComboBoxModel(options.toTypedArray())).apply {
        selectedItem = options.firstOrNull { it.serial == selectedSerial } ?: none
        renderer = javax.swing.DefaultListCellRenderer().let { base ->
            javax.swing.ListCellRenderer<AdbDevice> { list, value, index, selected, focus ->
                base.getListCellRendererComponent(list, value?.name, index, selected, focus)
            }
        }
    }
    private val availableCount = devices.size

    /** Serial picked by the user, or null for "-none-". */
    val selectedSerial: String?
        get() = (combo.selectedItem as? AdbDevice)?.serial?.ifEmpty { null }

    init {
        title = Strings["config_title"]
        setOKButtonText(Strings["action_apply"])
        isResizable = false
        init()
    }

    override fun createCenterPanel(): JComponent {
        val heading = JBLabel(Strings["config_select_device"]).apply {
            font = font.deriveFont(java.awt.Font.BOLD, 16f)
            border = JBUI.Borders.emptyBottom(6)
        }
        val description = JBLabel(Strings["config_devices_available"].replace("%d", availableCount.toString())).apply {
            border = JBUI.Borders.emptyBottom(16)
        }
        val top = JPanel(BorderLayout()).apply {
            add(heading, BorderLayout.NORTH)
            add(description, BorderLayout.CENTER)
        }
        return JPanel(BorderLayout()).apply {
            border = JBUI.Borders.empty(12, 12, 8, 12)
            preferredSize = Dimension(JBUI.scale(380), preferredSize.height)
            add(top, BorderLayout.NORTH)
            add(combo, BorderLayout.CENTER)
        }
    }
}
