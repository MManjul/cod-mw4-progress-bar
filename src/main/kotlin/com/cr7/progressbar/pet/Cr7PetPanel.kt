package com.cr7.progressbar.pet

import com.cr7.progressbar.settings.Cr7ProgressBarSettings
import com.cr7.progressbar.ui.Cr7SpriteRenderer
import com.intellij.openapi.Disposable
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

private enum class Cr7State {
    DRIBBLE,
    IDLE,
    REST,
    SHOOT,
    SIU
}

class Cr7PetPanel : JPanel(BorderLayout()), Disposable {

    private var state = Cr7State.DRIBBLE
    private var px = 160.0
    private var targetX: Double? = null
    private var facingRight = true
    private var stepPhase = 0.0
    private var ticksRemaining = 110
    private var siuBounce = 0.0
    private var shotBallX: Double? = null
    private var shotBallY = 0.0
    private var shotBallVx = 0.0
    private var shotBallVy = 0.0
    private var goalFlash = 0

    private val statusLabel = JLabel("STATUS: DRIBBLING // CR7")
    private val arena = PitchArena()
    private val timer: Timer

    init {
        val toolbar = JPanel(FlowLayout(FlowLayout.LEFT, 8, 4)).apply {
            isOpaque = true
            background = Color(0x1E, 0x20, 0x24)
        }

        val siuBtn = JButton("SIUUU!").apply {
            isFocusable = false
            addActionListener { triggerSiu() }
        }

        val shootBtn = JButton("Free Kick").apply {
            isFocusable = false
            addActionListener { triggerFreeKick() }
        }

        val restBtn = JButton("Rest / Dribble").apply {
            isFocusable = false
            addActionListener {
                state = if (state == Cr7State.REST) Cr7State.DRIBBLE else Cr7State.REST
                ticksRemaining = 140
                updateStatus()
            }
        }

        statusLabel.foreground = Color(0xFF, 0x6B, 0x6B)
        statusLabel.font = Font(Font.MONOSPACED, Font.BOLD, 11)

        toolbar.add(JLabel("CR7 Pitch:").apply { foreground = Color(0xDF, 0xE1, 0xE5) })
        toolbar.add(siuBtn)
        toolbar.add(shootBtn)
        toolbar.add(restBtn)
        toolbar.add(statusLabel)

        add(toolbar, BorderLayout.NORTH)
        add(arena, BorderLayout.CENTER)

        timer = Timer(36) {
            tick()
            arena.repaint()
        }.apply { start() }
    }

    private fun triggerSiu() {
        state = Cr7State.SIU
        ticksRemaining = 55
        siuBounce = 1.0
        updateStatus()
    }

    private fun triggerFreeKick() {
        val floorY = (arena.height - 22).coerceAtLeast(60)
        facingRight = true
        state = Cr7State.SHOOT
        ticksRemaining = 30
        shotBallX = px + 24.0
        shotBallY = (floorY - 6).toDouble()
        shotBallVx = 8.5
        shotBallVy = -2.3
        updateStatus()
    }

    private fun updateStatus() {
        val label = when (state) {
            Cr7State.DRIBBLE -> "DRIBBLING"
            Cr7State.IDLE -> "ON PITCH"
            Cr7State.REST -> "RESTING"
            Cr7State.SHOOT -> "FREE KICK!"
            Cr7State.SIU -> "SIUUU!!"
        }
        statusLabel.text = "STATUS: $label // CR7"
    }

    private fun tick() {
        val w = arena.width.coerceAtLeast(300).toDouble()
        val floorY = (arena.height - 22).coerceAtLeast(60).toDouble()
        ticksRemaining--

        if (goalFlash > 0) goalFlash--

        shotBallX?.let { bx ->
            val nx = bx + shotBallVx
            var ny = shotBallY + shotBallVy
            shotBallVy += 0.16
            if (ny > floorY - 5) {
                ny = floorY - 5
                shotBallVy *= -0.5
            }
            shotBallX = nx
            shotBallY = ny
            if (nx >= w - 22.0) {
                shotBallX = null
                goalFlash = 28
                triggerSiu()
            }
        }

        when (state) {
            Cr7State.DRIBBLE -> {
                stepPhase += 0.32
                val tx = targetX
                if (tx != null) {
                    val diff = tx - px
                    facingRight = diff >= 0
                    if (abs(diff) <= 8.0) {
                        targetX = null
                    } else {
                        px += if (diff > 0) 3.2 else -3.2
                    }
                } else {
                    px += if (facingRight) 2.2 else -2.2
                    if (px >= w - 50.0) {
                        px = w - 50.0
                        facingRight = false
                    } else if (px <= 40.0) {
                        px = 40.0
                        facingRight = true
                    }
                }
                if (ticksRemaining <= 0) {
                    state = if (Random.nextDouble() < 0.25) Cr7State.REST else Cr7State.IDLE
                    ticksRemaining = Random.nextInt(50, 100)
                    updateStatus()
                }
            }
            Cr7State.IDLE -> {
                stepPhase += 0.08
                if (ticksRemaining <= 0) {
                    state = Cr7State.DRIBBLE
                    ticksRemaining = Random.nextInt(100, 180)
                    updateStatus()
                }
            }
            Cr7State.REST -> {
                if (ticksRemaining <= 0) {
                    state = Cr7State.DRIBBLE
                    ticksRemaining = Random.nextInt(100, 180)
                    updateStatus()
                }
            }
            Cr7State.SHOOT -> {
                if (ticksRemaining <= 0) {
                    state = Cr7State.DRIBBLE
                    ticksRemaining = 120
                    updateStatus()
                }
            }
            Cr7State.SIU -> {
                stepPhase += 0.42
                siuBounce = abs(sin(stepPhase * 1.2))
                if (ticksRemaining <= 0) {
                    siuBounce = 0.0
                    state = Cr7State.DRIBBLE
                    ticksRemaining = 120
                    updateStatus()
                }
            }
        }
    }

    override fun dispose() {
        timer.stop()
    }

    private inner class PitchArena : JPanel() {
        init {
            preferredSize = Dimension(600, 120)
            addMouseListener(object : MouseAdapter() {
                override fun mouseClicked(e: MouseEvent) {
                    if (abs(e.x - px) < 32) {
                        triggerSiu()
                    } else {
                        targetX = e.x.toDouble().coerceIn(36.0, (width - 48).toDouble())
                        state = Cr7State.DRIBBLE
                        ticksRemaining = 140
                        updateStatus()
                    }
                }
            })
        }

        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            val g2 = g.create() as Graphics2D
            try {
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)

                val theme = Cr7ProgressBarSettings.instance.state.kitTheme
                val w = width
                val h = height
                val floorY = (h - 22).coerceAtLeast(48)

                // Stadium backdrop & turf
                g2.color = Color(0x14, 0x16, 0x19)
                g2.fillRect(0, 0, w, floorY)
                g2.color = Color(0x1B, 0x3B, 0x24)
                g2.fillRect(0, floorY, w, h - floorY)
                g2.color = theme.border
                g2.drawLine(0, floorY, w, floorY)

                // Goal net on right
                Cr7SpriteRenderer.drawGoalNet(g2, w - 8, floorY - 20, 56)

                if (goalFlash > 0) {
                    g2.color = Color(255, 255, 255, ((goalFlash / 28.0) * 255).toInt().coerceIn(0, 255))
                    g2.font = Font(Font.SANS_SERIF, Font.BOLD, 14)
                    g2.drawString("GOLAZO! SIUUU!", w / 2 - 60, 26)
                }

                val isSiu = state == Cr7State.SIU
                val bounce = if (isSiu) (siuBounce * 14).toInt() else 0
                val spriteY = floorY - 26 - bounce
                Cr7SpriteRenderer.drawRonaldoSprite(
                    g2,
                    px.toInt(),
                    spriteY,
                    54,
                    stepPhase,
                    isSiu = isSiu,
                    facingRight = facingRight
                )

                if (isSiu) {
                    g2.color = Color(0xFF, 0x4D, 0x5A)
                    g2.font = Font(Font.MONOSPACED, Font.BOLD, 12)
                    g2.drawString("SIUUU!", px.toInt() - 22, spriteY - 32)
                } else if (state == Cr7State.REST) {
                    g2.color = Color.WHITE
                    g2.font = Font(Font.MONOSPACED, Font.BOLD, 11)
                    g2.drawString("Zzz...", px.toInt() - 12, spriteY - 30)
                }

                shotBallX?.let { bx ->
                    g2.color = Color.WHITE
                    g2.fillOval(bx.toInt() - 5, shotBallY.toInt() - 5, 10, 10)
                    g2.color = Color(0xD9, 0x1E, 0x2A)
                    g2.fillRect(bx.toInt() - 1, shotBallY.toInt() - 1, 3, 3)
                }
            } finally {
                g2.dispose()
            }
        }
    }
}
