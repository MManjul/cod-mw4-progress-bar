package com.cr7.progressbar.ui

import com.cr7.progressbar.settings.Cr7ProgressBarSettings
import java.awt.Color
import java.awt.Dimension
import java.awt.Font
import java.awt.GradientPaint
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.geom.RoundRectangle2D
import javax.swing.JComponent
import javax.swing.SwingUtilities
import javax.swing.Timer
import javax.swing.plaf.basic.BasicProgressBarUI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

open class Cr7ProgressBarUiImpl : BasicProgressBarUI() {

    private var cr7Timer: Timer? = null
    private var stepPhase = 0.0
    private var siuBurst = 0
    private var indetPos = 0.0
    private var indetDir = 1
    private val sparks = mutableListOf<CelebrationSpark>()

    override fun installUI(c: JComponent) {
        super.installUI(c)
        startCr7Timer()
    }

    override fun uninstallUI(c: JComponent) {
        cr7Timer?.stop()
        cr7Timer = null
        sparks.clear()
        super.uninstallUI(c)
    }

    private fun startCr7Timer() {
        if (cr7Timer != null) return
        cr7Timer = Timer(33) {
            val bar = progressBar ?: return@Timer
            if (bar.isShowing) {
                stepPhase += 0.34
                bar.repaint()
            }
        }.apply {
            isRepeats = true
            start()
        }
    }

    override fun getPreferredSize(c: JComponent): Dimension {
        val base = super.getPreferredSize(c)
        val configuredHeight = Cr7ProgressBarSettings.instance.state.barHeight
        return Dimension(base.width, max(base.height, configuredHeight))
    }

    override fun paintDeterminate(g: Graphics, c: JComponent) {
        val g2 = g.create() as Graphics2D
        try {
            configureGraphics(g2)
            val settings = Cr7ProgressBarSettings.instance.state
            val theme = settings.kitTheme

            val insets = progressBar.insets
            val barW = progressBar.width - (insets.left + insets.right)
            val barH = progressBar.height - (insets.top + insets.bottom)
            if (barW <= 0 || barH <= 0) return

            val x = insets.left
            val y = insets.top
            val cy = y + barH / 2
            val pct = progressBar.percentComplete
            val amountFull = getAmountFull(insets, barW, barH)

            // Track
            val trackShape = RoundRectangle2D.Double(x.toDouble(), y.toDouble(), barW.toDouble(), barH.toDouble(), 6.0, 6.0)
            g2.color = theme.trackBg
            g2.fill(trackShape)

            // Fill
            if (amountFull > 0) {
                val clip = g2.clip
                g2.clip(RoundRectangle2D.Double(x.toDouble(), y.toDouble(), amountFull.toDouble(), barH.toDouble(), 6.0, 6.0))
                g2.paint = GradientPaint(
                    x.toFloat(), y.toFloat(), theme.secondary,
                    (x + amountFull).toFloat(), y.toFloat(), theme.primary
                )
                g2.fillRect(x, y + 2, amountFull, barH - 4)
                g2.clip = clip
            }

            if (settings.showGoalNet) {
                Cr7SpriteRenderer.drawGoalNet(g2, x + barW - 4, cy, barH)
            }

            val isSiu = settings.showSiuCelebration && pct >= 0.85
            val rx = (x + amountFull).coerceIn(x + 18, x + barW - 26)

            if (isSiu) {
                if (siuBurst == 0 && settings.showSparks) {
                    spawnSparks(rx.toDouble(), cy.toDouble(), theme.primary)
                }
                siuBurst++
                if (settings.showSparks) {
                    Cr7SpriteRenderer.drawShockwave(g2, rx, cy, siuBurst, theme)
                }
            } else {
                siuBurst = 0
            }

            updateAndDrawSparks(g2)

            val leap = if (isSiu) (abs(sin(siuBurst * 0.24)) * 5).toInt() else 0
            Cr7SpriteRenderer.drawRonaldoSprite(
                g2,
                rx,
                cy - leap,
                barH - 2,
                stepPhase,
                isSiu = isSiu,
                facingRight = true
            )

            if (progressBar.isStringPainted) {
                drawProgressText(g2, x, y, barW, barH, theme.text)
            }

            g2.color = theme.border
            g2.draw(RoundRectangle2D.Double(x + 0.5, y + 0.5, barW - 1.0, barH - 1.0, 6.0, 6.0))
        } finally {
            g2.dispose()
        }
    }

    override fun paintIndeterminate(g: Graphics, c: JComponent) {
        val g2 = g.create() as Graphics2D
        try {
            configureGraphics(g2)
            val settings = Cr7ProgressBarSettings.instance.state
            val theme = settings.kitTheme

            val insets = progressBar.insets
            val barW = progressBar.width - (insets.left + insets.right)
            val barH = progressBar.height - (insets.top + insets.bottom)
            if (barW <= 0 || barH <= 0) return

            val x = insets.left
            val y = insets.top
            val cy = y + barH / 2

            val trackShape = RoundRectangle2D.Double(x.toDouble(), y.toDouble(), barW.toDouble(), barH.toDouble(), 6.0, 6.0)
            g2.color = theme.trackBg
            g2.fill(trackShape)

            val minX = x + 20.0
            val maxX = (x + barW - 24).toDouble().coerceAtLeast(minX + 1.0)
            indetPos += indetDir * 3.2
            if (indetPos >= maxX) {
                indetPos = maxX
                indetDir = -1
            } else if (indetPos <= minX) {
                indetPos = minX
                indetDir = 1
            }

            val pulseW = (barW * 0.25).toInt().coerceAtLeast(36)
            val glowX = (indetPos - pulseW / 2).toInt().coerceIn(x, x + barW - pulseW)
            g2.paint = GradientPaint(
                glowX.toFloat(), y.toFloat(), Color(theme.primary.red, theme.primary.green, theme.primary.blue, 12),
                (glowX + pulseW / 2).toFloat(), y.toFloat(), Color(255, 255, 255, 95),
                true
            )
            g2.fillRoundRect(glowX, y + 2, pulseW, barH - 4, 4, 4)

            Cr7SpriteRenderer.drawRonaldoSprite(
                g2,
                indetPos.toInt(),
                cy,
                barH - 2,
                stepPhase,
                isSiu = false,
                facingRight = indetDir > 0
            )

            if (progressBar.isStringPainted) {
                drawProgressText(g2, x, y, barW, barH, theme.text)
            }

            g2.color = theme.border
            g2.draw(RoundRectangle2D.Double(x + 0.5, y + 0.5, barW - 1.0, barH - 1.0, 6.0, 6.0))
        } finally {
            g2.dispose()
        }
    }

    private fun spawnSparks(cx: Double, cy: Double, primary: Color) {
        for (i in 0 until 16) {
            val a = (Math.PI * 2.0 * i) / 16.0
            val spd = 1.6 + Random.nextDouble() * 1.8
            sparks.add(
                CelebrationSpark(
                    x = cx,
                    y = cy,
                    vx = cos(a) * spd,
                    vy = sin(a) * spd,
                    color = if (i % 2 == 0) Color.WHITE else primary
                )
            )
        }
    }

    private fun updateAndDrawSparks(g2: Graphics2D) {
        val iter = sparks.iterator()
        while (iter.hasNext()) {
            val s = iter.next()
            s.x += s.vx
            s.y += s.vy
            s.life -= 0.045f
            if (s.life <= 0.05f) {
                iter.remove()
            } else {
                Cr7SpriteRenderer.drawSpark(g2, s)
            }
        }
    }

    private fun drawProgressText(g2: Graphics2D, x: Int, y: Int, width: Int, height: Int, textColor: Color) {
        val text = progressBar.string ?: return
        if (text.isEmpty()) return

        g2.font = progressBar.font.deriveFont(Font.BOLD, 11f)
        val fm = g2.fontMetrics
        val textWidth = SwingUtilities.computeStringWidth(fm, text)
        val tx = x + (width - textWidth) / 2
        val ty = y + (height + fm.ascent - fm.descent) / 2

        g2.color = Color(0, 0, 0, 190)
        g2.drawString(text, tx + 1, ty + 1)
        g2.color = textColor
        g2.drawString(text, tx, ty)
    }

    private fun configureGraphics(g2: Graphics2D) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    }
}
