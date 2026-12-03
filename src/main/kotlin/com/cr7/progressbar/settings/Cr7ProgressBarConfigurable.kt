package com.cr7.progressbar.settings

import com.cr7.progressbar.Cr7ProgressBarLafListener
import com.cr7.progressbar.ui.Cr7ProgressBarUi
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.ComboBox
import com.intellij.ui.TitledSeparator
import com.intellij.util.ui.FormBuilder
import java.awt.Dimension
import javax.swing.JCheckBox
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.JProgressBar
import javax.swing.JSpinner
import javax.swing.SpinnerNumberModel
import javax.swing.Timer

class Cr7ProgressBarConfigurable : Configurable {

    private var themeCombo: ComboBox<Cr7KitTheme>? = null
    private var heightSpinner: JSpinner? = null
    private var siuCheck: JCheckBox? = null
    private var goalCheck: JCheckBox? = null
    private var sparksCheck: JCheckBox? = null

    private var detPreview: JProgressBar? = null
    private var indetPreview: JProgressBar? = null
    private var previewTimer: Timer? = null
    private var mainPanel: JPanel? = null

    override fun getDisplayName(): String = "CR7 Progress Bar"

    override fun createComponent(): JComponent {
        val settings = Cr7ProgressBarSettings.instance.state

        val tCombo = ComboBox(Cr7KitTheme.values()).apply { selectedItem = settings.kitTheme }
        val hSpinner = JSpinner(SpinnerNumberModel(settings.barHeight, 18, 40, 1))
        val sCheck = JCheckBox("SIUUU! celebration at 85%–100%", settings.showSiuCelebration)
        val gCheck = JCheckBox("Goal net at 100%", settings.showGoalNet)
        val spCheck = JCheckBox("Shockwave & sparks on SIUUU!", settings.showSparks)

        val detBar = JProgressBar(0, 100).apply {
            value = 40
            isStringPainted = true
            string = "DRIBBLING... 40%"
            preferredSize = Dimension(380, settings.barHeight)
            setUI(Cr7ProgressBarUi())
        }
        val indetBar = JProgressBar().apply {
            isIndeterminate = true
            isStringPainted = true
            string = "CR7 SPRINT"
            preferredSize = Dimension(380, settings.barHeight)
            setUI(Cr7ProgressBarUi())
        }

        themeCombo = tCombo
        heightSpinner = hSpinner
        siuCheck = sCheck
        goalCheck = gCheck
        sparksCheck = spCheck
        detPreview = detBar
        indetPreview = indetBar

        previewTimer = Timer(110) {
            val bar = detPreview ?: return@Timer
            val next = (bar.value + 1) % 101
            bar.value = next
            bar.string = if (next >= 85) "SIUUU!! $next%" else "$next%"
        }.apply { start() }

        val panel = FormBuilder.createFormBuilder()
            .addComponent(TitledSeparator("Live CR7 Preview"))
            .addLabeledComponent("Determinate:", detBar)
            .addLabeledComponent("Indeterminate:", indetBar)
            .addComponent(TitledSeparator("CR7 Kit & Style"))
            .addLabeledComponent("Kit Theme:", tCombo)
            .addLabeledComponent("Bar Height (px):", hSpinner)
            .addComponent(TitledSeparator("Celebration & Effects"))
            .addComponent(sCheck)
            .addComponent(gCheck)
            .addComponent(spCheck)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        mainPanel = panel
        return panel
    }

    override fun isModified(): Boolean {
        val s = Cr7ProgressBarSettings.instance.state
        return themeCombo?.selectedItem != s.kitTheme ||
            (heightSpinner?.value as? Int) != s.barHeight ||
            siuCheck?.isSelected != s.showSiuCelebration ||
            goalCheck?.isSelected != s.showGoalNet ||
            sparksCheck?.isSelected != s.showSparks
    }

    override fun apply() {
        val s = Cr7ProgressBarSettings.instance.state
        s.kitTheme = themeCombo?.selectedItem as? Cr7KitTheme ?: s.kitTheme
        s.barHeight = heightSpinner?.value as? Int ?: s.barHeight
        s.showSiuCelebration = siuCheck?.isSelected ?: s.showSiuCelebration
        s.showGoalNet = goalCheck?.isSelected ?: s.showGoalNet
        s.showSparks = sparksCheck?.isSelected ?: s.showSparks

        detPreview?.preferredSize = Dimension(380, s.barHeight)
        indetPreview?.preferredSize = Dimension(380, s.barHeight)
        Cr7ProgressBarLafListener.registerProgressBarUi()
    }

    override fun reset() {
        val s = Cr7ProgressBarSettings.instance.state
        themeCombo?.selectedItem = s.kitTheme
        heightSpinner?.value = s.barHeight
        siuCheck?.isSelected = s.showSiuCelebration
        goalCheck?.isSelected = s.showGoalNet
        sparksCheck?.isSelected = s.showSparks
    }

    override fun disposeUIResources() {
        previewTimer?.stop()
        previewTimer = null
        mainPanel = null
        detPreview = null
        indetPreview = null
    }
}
