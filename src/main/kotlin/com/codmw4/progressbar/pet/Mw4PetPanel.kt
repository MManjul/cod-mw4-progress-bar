package com.codmw4.progressbar.pet

import com.codmw4.progressbar.settings.CompanionType
import com.codmw4.progressbar.settings.HudTheme
import com.codmw4.progressbar.settings.Mw4ProgressBarSettings
import com.codmw4.progressbar.settings.OperatorType
import com.codmw4.progressbar.settings.WeaponType
import com.codmw4.progressbar.ui.Mw4SpriteRenderer
import com.intellij.openapi.Disposable
import com.intellij.openapi.ui.ComboBox
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.Font
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.event.MouseAdapter
import java.awt.event.MouseEvent
import javax.swing.JButton
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.Timer
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

private enum class PetUnit(val displayName: String) {
    SOAP("Capt. Soap MacTavish"),
    RILEY("Riley (Tactical K9)"),
    UAV_DRONE("Mini UAV Drone"),
    RC_XD("RC-XD Recon Car");

    override fun toString(): String = displayName
}

private enum class PetState {
    PATROL,
    IDLE,
    REST,
    CHASE,
    HAPPY
}

private data class FloatingNote(
    var x: Double,
    var y: Double,
    val text: String,
    val color: Color,
    var alpha: Float = 1.0f
)

class Mw4PetPanel : JPanel(BorderLayout()), Disposable {

    private var petUnit: PetUnit = PetUnit.SOAP
    private var petState: PetState = PetState.PATROL
    private var petX: Double = 160.0
    private var targetX: Double? = null
    private var facingRight: Boolean = true
    private var stepPhase: Double = 0.0
    private var stateTicksRemaining: Int = 90
    private var happyBounce: Double = 0.0
    private var ballX: Double? = null
    private var ballVx: Double = 0.0
    private var morale: Int = 100
    private val notes = mutableListOf<FloatingNote>()

    private val statusLabel = JLabel("STATUS: PATROLLING")
    private val arena = PetArena()
    private val timer: Timer

    init {
        val toolbar = JPanel(FlowLayout(FlowLayout.LEFT, 8, 4)).apply {
            isOpaque = true
            background = Color(0x1E, 0x20, 0x24)
        }

        val petCombo = ComboBox(PetUnit.values()).apply {
            selectedItem = petUnit
            addActionListener {
                petUnit = selectedItem as? PetUnit ?: PetUnit.SOAP
                addNote(petX, 40.0, "DEPLOYED", Mw4ProgressBarSettings.instance.state.hudTheme.primary)
            }
        }

        val petBtn = JButton("Pet (+Morale)").apply {
            isFocusable = false
            addActionListener { triggerHappy() }
        }

        val ballBtn = JButton("Deploy Target").apply {
            isFocusable = false
            addActionListener { deployTarget() }
        }

        val restBtn = JButton("Rest / Patrol").apply {
            isFocusable = false
            addActionListener {
                petState = if (petState == PetState.REST) PetState.PATROL else PetState.REST
                stateTicksRemaining = 140
                updateStatusLabel()
            }
        }

        statusLabel.foreground = Color(0xBC, 0xBF, 0xC2)
        statusLabel.font = Font(Font.MONOSPACED, Font.BOLD, 11)

        toolbar.add(JLabel("Unit:").apply { foreground = Color(0xBC, 0xBF, 0xC2) })
        toolbar.add(petCombo)
        toolbar.add(petBtn)
        toolbar.add(ballBtn)
        toolbar.add(restBtn)
        toolbar.add(statusLabel)

        add(toolbar, BorderLayout.NORTH)
        add(arena, BorderLayout.CENTER)

        timer = Timer(40) {
            tickSimulation()
            arena.repaint()
        }.apply { start() }
    }

    private fun triggerHappy() {
        petState = PetState.HAPPY
        stateTicksRemaining = 45
        happyBounce = 1.0
        morale = (morale + 5).coerceAtMost(100)
        addNote(petX, 42.0, "+MORALE ($morale%)", Mw4ProgressBarSettings.instance.state.hudTheme.primary)
        updateStatusLabel()
    }

    private fun deployTarget() {
        val w = arena.width.coerceAtLeast(300)
        val bx = Random.nextDouble(40.0, (w - 40).toDouble())
        ballX = bx
        ballVx = if (bx > petX) 2.5 else -2.5
        targetX = bx
        petState = PetState.CHASE
        stateTicksRemaining = 160
        updateStatusLabel()
    }

    private fun addNote(x: Double, y: Double, text: String, color: Color) {
        notes.add(FloatingNote(x, y, text, color))
    }

    private fun updateStatusLabel() {
        val label = when (petState) {
            PetState.PATROL -> "PATROLLING"
            PetState.IDLE -> "ON WATCH"
            PetState.REST -> "AT BASE (RESTING)"
            PetState.CHASE -> "INTERCEPTING TARGET"
            PetState.HAPPY -> "MORALE BOOSTED"
        }
        statusLabel.text = "STATUS: $label | MORALE: $morale%"
    }

    private fun tickSimulation() {
        val w = arena.width.coerceAtLeast(240).toDouble()
        stateTicksRemaining--

        // Update deployed target ball
        ballX?.let { bx ->
            val nextBx = (bx + ballVx).coerceIn(24.0, w - 24.0)
            ballX = nextBx
            ballVx *= 0.90
            if (abs(ballVx) < 0.15) ballVx = 0.0
            targetX = nextBx
        }

        when (petState) {
            PetState.PATROL -> {
                stepPhase += 0.30
                val speed = if (petUnit == PetUnit.RC_XD) 2.6 else 1.8
                petX += if (facingRight) speed else -speed
                if (petX >= w - 36.0) {
                    petX = w - 36.0
                    facingRight = false
                } else if (petX <= 36.0) {
                    petX = 36.0
                    facingRight = true
                }
                if (stateTicksRemaining <= 0) {
                    petState = if (Random.nextDouble() < 0.25) PetState.REST else PetState.IDLE
                    stateTicksRemaining = Random.nextInt(50, 110)
                    updateStatusLabel()
                }
            }
            PetState.IDLE -> {
                stepPhase += 0.10
                if (stateTicksRemaining <= 0) {
                    petState = PetState.PATROL
                    if (Random.nextBoolean()) facingRight = !facingRight
                    stateTicksRemaining = Random.nextInt(90, 180)
                    updateStatusLabel()
                }
            }
            PetState.REST -> {
                stepPhase += 0.04
                if (stateTicksRemaining <= 0) {
                    petState = PetState.PATROL
                    stateTicksRemaining = Random.nextInt(100, 180)
                    updateStatusLabel()
                }
            }
            PetState.CHASE -> {
                stepPhase += 0.45
                val tx = targetX ?: (w / 2.0)
                val diff = tx - petX
                facingRight = diff >= 0
                if (abs(diff) <= 10.0) {
                    ballX = null
                    targetX = null
                    triggerHappy()
                } else {
                    petX += if (diff > 0) 3.6 else -3.6
                }
            }
            PetState.HAPPY -> {
                stepPhase += 0.45
                happyBounce = abs(sin(stepPhase * 1.3))
                if (stateTicksRemaining <= 0) {
                    happyBounce = 0.0
                    petState = PetState.PATROL
                    stateTicksRemaining = 120
                    updateStatusLabel()
                }
            }
        }

        val iter = notes.iterator()
        while (iter.hasNext()) {
            val n = iter.next()
            n.y -= 0.7
            n.alpha -= 0.025f
            if (n.alpha <= 0.05f) iter.remove()
        }
    }

    override fun dispose() {
        timer.stop()
    }

    private inner class PetArena : JPanel() {
        init {
            preferredSize = Dimension(600, 120)
            addMouseListener(object : MouseAdapter() {
                override fun mouseClicked(e: MouseEvent) {
                    if (abs(e.x - petX) < 28) {
                        triggerHappy()
                    } else {
                        targetX = e.x.toDouble().coerceIn(30.0, (width - 30).toDouble())
                        petState = PetState.CHASE
                        stateTicksRemaining = 140
                        updateStatusLabel()
                    }
                }
            })
        }

        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            val g2 = g.create() as Graphics2D
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
                val theme: HudTheme = Mw4ProgressBarSettings.instance.state.hudTheme
                val w = width
                val h = height
                val floorY = (h - 24).coerceAtLeast(48)

                // Tactical base background
                g2.color = theme.trackBg
                g2.fillRect(0, 0, w, h)

                // Subtle radar grid lines
                g2.color = Color(theme.primary.red, theme.primary.green, theme.primary.blue, 22)
                var gx = 0
                while (gx < w) {
                    g2.drawLine(gx, 0, gx, floorY)
                    gx += 40
                }
                g2.drawLine(0, floorY / 2, w, floorY / 2)

                // Tactical crates / sandbags prop on left & right
                g2.color = Color(0x2A, 0x30, 0x28)
                g2.fillRect(14, floorY - 14, 18, 14)
                g2.color = Color(0x1B, 0x1F, 0x1A)
                g2.drawRect(14, floorY - 14, 18, 14)

                // Floor strip
                g2.color = Color(0x1C, 0x20, 0x24)
                g2.fillRect(0, floorY, w, h - floorY)
                g2.color = theme.border
                g2.drawLine(0, floorY, w, floorY)

                // Deployed target marker / ball
                ballX?.let { bx ->
                    g2.color = theme.primary
                    g2.fillOval(bx.toInt() - 5, floorY - 10, 10, 10)
                    g2.color = Color.WHITE
                    g2.fillOval(bx.toInt() - 2, floorY - 8, 3, 3)
                }

                // Draw pet using Mw4SpriteRenderer (scaled up nicely for the arena)
                val bounceOffset = if (petState == PetState.HAPPY) (happyBounce * 10).toInt() else 0
                val restOffset = if (petState == PetState.REST) 3 else 0
                val petBaseY = floorY - 14 - bounceOffset + restOffset
                when (petUnit) {
                    PetUnit.SOAP -> {
                        Mw4SpriteRenderer.drawOperatorAndWeapon(
                            g2,
                            petX.toInt(),
                            petBaseY,
                            34,
                            OperatorType.SOAP,
                            WeaponType.M4A1,
                            stepPhase,
                            recoilOffset = 0,
                            facingRight = facingRight
                        )
                    }
                    PetUnit.RILEY, PetUnit.UAV_DRONE, PetUnit.RC_XD -> {
                        val comp = when (petUnit) {
                            PetUnit.RILEY -> CompanionType.RILEY
                            PetUnit.UAV_DRONE -> CompanionType.UAV_DRONE
                            PetUnit.RC_XD -> CompanionType.RC_XD
                            PetUnit.SOAP -> CompanionType.NONE
                        }
                        val dirOffset = if (facingRight) 24 else -24
                        Mw4SpriteRenderer.drawCompanion(
                            g2,
                            petX.toInt() + dirOffset,
                            petBaseY,
                            34,
                            comp,
                            theme,
                            stepPhase,
                            facingRight
                        )
                    }
                }

                // Resting Zzz indicator
                if (petState == PetState.REST) {
                    g2.color = theme.text
                    g2.font = Font(Font.MONOSPACED, Font.BOLD, 11)
                    g2.drawString("Zzz...", petX.toInt() - 10, petBaseY - 18)
                }

                // Floating notes
                g2.font = Font(Font.MONOSPACED, Font.BOLD, 11)
                for (n in notes) {
                    g2.color = Color(n.color.red, n.color.green, n.color.blue, (n.alpha * 255).toInt().coerceIn(0, 255))
                    g2.drawString(n.text, n.x.toInt() - 20, n.y.toInt())
                }
            } finally {
                g2.dispose()
            }
        }
    }
}
