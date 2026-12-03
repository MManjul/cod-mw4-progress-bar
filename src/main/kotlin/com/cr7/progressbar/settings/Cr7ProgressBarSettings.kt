package com.cr7.progressbar.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import java.awt.Color

enum class Cr7KitTheme(
    val displayName: String,
    val primary: Color,
    val secondary: Color,
    val trackBg: Color,
    val border: Color,
    val text: Color
) {
    WHITE_RED(
        "White & Red (CR7 #7)",
        Color(0xD9, 0x1E, 0x2A),
        Color(0xFF, 0xFF, 0xFF),
        Color(0x18, 0x12, 0x14),
        Color(0xD9, 0x1E, 0x2A),
        Color(0xFF, 0xFF, 0xFF)
    ),
    RED_WHITE(
        "Red & White (Home #7)",
        Color(0xFF, 0xFF, 0xFF),
        Color(0xD9, 0x1E, 0x2A),
        Color(0x1B, 0x11, 0x13),
        Color(0xF4, 0xF4, 0xF5),
        Color(0xFF, 0xFF, 0xFF)
    );

    override fun toString(): String = displayName
}

@State(
    name = "Cr7ProgressBarSettings",
    storages = [Storage("cr7ProgressBar.xml")]
)
class Cr7ProgressBarSettings : PersistentStateComponent<Cr7ProgressBarSettings.State> {

    data class State(
        var kitTheme: Cr7KitTheme = Cr7KitTheme.WHITE_RED,
        var showSiuCelebration: Boolean = true,
        var showGoalNet: Boolean = true,
        var showSparks: Boolean = true,
        var barHeight: Int = 26
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    companion object {
        val instance: Cr7ProgressBarSettings
            get() = ApplicationManager.getApplication().getService(Cr7ProgressBarSettings::class.java)
    }
}
