package com.codmw4.progressbar.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import java.awt.Color

enum class OperatorType(val displayName: String, val callsign: String) {
    GHOST("Simon \"Ghost\" Riley", "GHOST"),
    PRICE("Capt. John Price", "BRAVO-6"),
    SOAP("Sgt. \"Soap\" MacTavish", "SOAP"),
    GAZ("Sgt. Kyle \"Gaz\" Garrick", "GAZ");

    override fun toString(): String = displayName
}

enum class WeaponType(
    val displayName: String,
    val fireRateMs: Long,
    val barrelLength: Int
) {
    M4A1("M4A1 Carbine", 110L, 18),
    AK47("AK-47", 135L, 19),
    MP5("MP5 SMG", 85L, 14),
    INTERVENTION("Intervention Sniper", 260L, 23);

    override fun toString(): String = displayName
}

enum class CompanionType(val displayName: String) {
    RILEY("Riley (Tactical K9)"),
    UAV_DRONE("Mini UAV Drone"),
    RC_XD("RC-XD Recon Car"),
    NONE("None");

    override fun toString(): String = displayName
}

enum class HudTheme(
    val displayName: String,
    val primary: Color,
    val secondary: Color,
    val trackBg: Color,
    val border: Color,
    val text: Color
) {
    NVG_GREEN(
        "NVG Tactical Green",
        Color(0x4A, 0xF6, 0x68),
        Color(0x1B, 0x8A, 0x35),
        Color(0x0D, 0x15, 0x10),
        Color(0x2B, 0x5E, 0x39),
        Color(0xD7, 0xFF, 0xDE)
    ),
    MW4_AMBER(
        "MW4 Amber Gold",
        Color(0xFF, 0xB8, 0x30),
        Color(0xC9, 0x7A, 0x10),
        Color(0x16, 0x13, 0x0E),
        Color(0x6E, 0x4E, 0x1F),
        Color(0xFF, 0xF0, 0xCC)
    ),
    SPEC_OPS_RED(
        "Spec Ops Crimson",
        Color(0xFF, 0x44, 0x44),
        Color(0xA6, 0x1C, 0x1C),
        Color(0x17, 0x0E, 0x10),
        Color(0x66, 0x24, 0x24),
        Color(0xFF, 0xDC, 0xDC)
    );

    override fun toString(): String = displayName
}

@State(
    name = "Mw4ProgressBarSettings",
    storages = [Storage("codMw4ProgressBar.xml")]
)
class Mw4ProgressBarSettings : PersistentStateComponent<Mw4ProgressBarSettings.State> {

    data class State(
        var operator: OperatorType = OperatorType.GHOST,
        var weapon: WeaponType = WeaponType.M4A1,
        var companion: CompanionType = CompanionType.RILEY,
        var hudTheme: HudTheme = HudTheme.NVG_GREEN,
        var showMuzzleFlashAndTracers: Boolean = true,
        var showShellCasings: Boolean = true,
        var showRangefinderTicks: Boolean = true,
        var showHitmarker: Boolean = true,
        var barHeight: Int = 22
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    companion object {
        val instance: Mw4ProgressBarSettings
            get() = ApplicationManager.getApplication().getService(Mw4ProgressBarSettings::class.java)
    }
}
