package com.codmw4.progressbar.settings

import com.codmw4.progressbar.Mw4ProgressBarLafListener
import com.codmw4.progressbar.ui.Mw4ProgressBarUi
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

class Mw4ProgressBarConfigurable : Configurable {

    private var operatorCombo: ComboBox<OperatorType>? = null
    private var weaponCombo: ComboBox<WeaponType>? = null
    private var companionCombo: ComboBox<CompanionType>? = null
    private var themeCombo: ComboBox<HudTheme>? = null
    private var heightSpinner: JSpinner? = null
    private var muzzleFlashCheck: JCheckBox? = null
    private var shellCasingsCheck: JCheckBox? = null
    private var rangefinderCheck: JCheckBox? = null
    private var hitmarkerCheck: JCheckBox? = null

    private var determinatePreview: JProgressBar? = null
    private var indeterminatePreview: JProgressBar? = null
    private var previewTimer: Timer? = null
    private var mainPanel: JPanel? = null

    override fun getDisplayName(): String = "COD MW4 Progress Bar"

    override fun createComponent(): JComponent {
        val settings = Mw4ProgressBarSettings.instance.state

        val opCombo = ComboBox(OperatorType.values()).apply { selectedItem = settings.operator }
        val wpnCombo = ComboBox(WeaponType.values()).apply { selectedItem = settings.weapon }
        val petCombo = ComboBox(CompanionType.values()).apply { selectedItem = settings.companion }
        val thmCombo = ComboBox(HudTheme.values()).apply { selectedItem = settings.hudTheme }
        val hSpinner = JSpinner(SpinnerNumberModel(settings.barHeight, 16, 36, 1))

        val muzzleCheck = JCheckBox("Muzzle flash & tracer rounds", settings.showMuzzleFlashAndTracers)
        val casingCheck = JCheckBox("Ejecting brass shell casings", settings.showShellCasings)
        val ticksCheck = JCheckBox("Tactical rangefinder ticks", settings.showRangefinderTicks)
        val hitCheck = JCheckBox("Target reticle & hitmarker", settings.showHitmarker)

        val detBar = JProgressBar(0, 100).apply {
            value = 45
            isStringPainted = true
            string = "DEPLOYING... 45%"
            preferredSize = Dimension(360, settings.barHeight)
            setUI(Mw4ProgressBarUi())
        }
        val indetBar = JProgressBar().apply {
            isIndeterminate = true
            isStringPainted = true
            string = "UAV RECON ACTIVE"
            preferredSize = Dimension(360, settings.barHeight)
            setUI(Mw4ProgressBarUi())
        }

        operatorCombo = opCombo
        weaponCombo = wpnCombo
        companionCombo = petCombo
        themeCombo = thmCombo
        heightSpinner = hSpinner
        muzzleFlashCheck = muzzleCheck
        shellCasingsCheck = casingCheck
        rangefinderCheck = ticksCheck
        hitmarkerCheck = hitCheck
        determinatePreview = detBar
        indeterminatePreview = indetBar

        // Animate determinate preview bar smoothly
        previewTimer = Timer(120) {
            val bar = determinatePreview ?: return@Timer
            val next = (bar.value + 1) % 101
            bar.value = next
            bar.string = if (next >= 100) "MISSION COMPLETE" else "LOADING... $next%"
        }.apply { start() }

        val panel = FormBuilder.createFormBuilder()
            .addComponent(TitledSeparator("Live Tactical Preview"))
            .addLabeledComponent("Determinate:", detBar)
            .addLabeledComponent("Indeterminate:", indetBar)
            .addComponent(TitledSeparator("Task Force 141 Loadout"))
            .addLabeledComponent("Operator:", opCombo)
            .addLabeledComponent("Weapon:", wpnCombo)
            .addLabeledComponent("Companion / Pet:", petCombo)
            .addLabeledComponent("HUD Theme:", thmCombo)
            .addLabeledComponent("Bar Height (px):", hSpinner)
            .addComponent(TitledSeparator("Combat Effects"))
            .addComponent(muzzleCheck)
            .addComponent(casingCheck)
            .addComponent(ticksCheck)
            .addComponent(hitCheck)
            .addComponentFillVertically(JPanel(), 0)
            .panel

        mainPanel = panel
        return panel
    }

    override fun isModified(): Boolean {
        val s = Mw4ProgressBarSettings.instance.state
        return operatorCombo?.selectedItem != s.operator ||
            weaponCombo?.selectedItem != s.weapon ||
            companionCombo?.selectedItem != s.companion ||
            themeCombo?.selectedItem != s.hudTheme ||
            (heightSpinner?.value as? Int) != s.barHeight ||
            muzzleFlashCheck?.isSelected != s.showMuzzleFlashAndTracers ||
            shellCasingsCheck?.isSelected != s.showShellCasings ||
            rangefinderCheck?.isSelected != s.showRangefinderTicks ||
            hitmarkerCheck?.isSelected != s.showHitmarker
    }

    override fun apply() {
        val s = Mw4ProgressBarSettings.instance.state
        s.operator = operatorCombo?.selectedItem as? OperatorType ?: s.operator
        s.weapon = weaponCombo?.selectedItem as? WeaponType ?: s.weapon
        s.companion = companionCombo?.selectedItem as? CompanionType ?: s.companion
        s.hudTheme = themeCombo?.selectedItem as? HudTheme ?: s.hudTheme
        s.barHeight = heightSpinner?.value as? Int ?: s.barHeight
        s.showMuzzleFlashAndTracers = muzzleFlashCheck?.isSelected ?: s.showMuzzleFlashAndTracers
        s.showShellCasings = shellCasingsCheck?.isSelected ?: s.showShellCasings
        s.showRangefinderTicks = rangefinderCheck?.isSelected ?: s.showRangefinderTicks
        s.showHitmarker = hitmarkerCheck?.isSelected ?: s.showHitmarker

        determinatePreview?.preferredSize = Dimension(360, s.barHeight)
        indeterminatePreview?.preferredSize = Dimension(360, s.barHeight)
        Mw4ProgressBarLafListener.registerProgressBarUi()
    }

    override fun reset() {
        val s = Mw4ProgressBarSettings.instance.state
        operatorCombo?.selectedItem = s.operator
        weaponCombo?.selectedItem = s.weapon
        companionCombo?.selectedItem = s.companion
        themeCombo?.selectedItem = s.hudTheme
        heightSpinner?.value = s.barHeight
        muzzleFlashCheck?.isSelected = s.showMuzzleFlashAndTracers
        shellCasingsCheck?.isSelected = s.showShellCasings
        rangefinderCheck?.isSelected = s.showRangefinderTicks
        hitmarkerCheck?.isSelected = s.showHitmarker
    }

    override fun disposeUIResources() {
        previewTimer?.stop()
        previewTimer = null
        mainPanel = null
        determinatePreview = null
        indeterminatePreview = null
    }
}
