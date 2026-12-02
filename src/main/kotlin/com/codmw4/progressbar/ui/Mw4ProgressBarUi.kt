package com.codmw4.progressbar.ui

import com.codmw4.progressbar.settings.HudTheme
import com.codmw4.progressbar.settings.Mw4ProgressBarSettings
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
import javax.swing.plaf.ComponentUI
import javax.swing.plaf.basic.BasicProgressBarUI
import kotlin.math.max
import kotlin.random.Random

open class Mw4ProgressBarUiImpl : BasicProgressBarUI() {

    private var mw4AnimationTimer: Timer? = null
    private val tracers = mutableListOf<TracerBullet>()
    private val casings = mutableListOf<ShellCasing>()
    private var lastFireTimeMs = 0L
    private var muzzleFlashAlpha = 0f
    private var hitmarkerAlpha = 0f
    private var recoilOffset = 0
    private var stepPhase = 0.0
    private var indeterminatePos = 0.0
    private var indeterminateDir = 1

    override fun installUI(c: JComponent) {
        super.installUI(c)
        startMw4AnimationTimer()
    }

    override fun uninstallUI(c: JComponent) {
        mw4AnimationTimer?.stop()
        mw4AnimationTimer = null
        tracers.clear()
        casings.clear()
        super.uninstallUI(c)
    }

    private fun startMw4AnimationTimer() {
        if (mw4AnimationTimer != null) return
        mw4AnimationTimer = Timer(33) {
            val bar = progressBar ?: return@Timer
            if (bar.isShowing) {
                stepPhase += 0.35
                muzzleFlashAlpha = (muzzleFlashAlpha - 0.18f).coerceAtLeast(0f)
                hitmarkerAlpha = (hitmarkerAlpha - 0.12f).coerceAtLeast(0f)
                if (recoilOffset > 0) recoilOffset--
                bar.repaint()
            }
        }.apply {
            isRepeats = true
            start()
        }
    }

    override fun getPreferredSize(c: JComponent): Dimension {
        val base = super.getPreferredSize(c)
        val configuredHeight = Mw4ProgressBarSettings.instance.state.barHeight
        return Dimension(base.width, max(base.height, configuredHeight))
    }

    override fun paintDeterminate(g: Graphics, c: JComponent) {
        val g2 = g.create() as Graphics2D
        try {
            configureGraphics(g2)
            val settings = Mw4ProgressBarSettings.instance.state
            val theme = settings.hudTheme

            val insets = progressBar.insets
            val barRectWidth = progressBar.width - (insets.right + insets.left)
            val barRectHeight = progressBar.height - (insets.top + insets.bottom)
            if (barRectWidth <= 0 || barRectHeight <= 0) return

            val x = insets.left
            val y = insets.top
            val amountFull = getAmountFull(insets, barRectWidth, barRectHeight)

            drawHudTrack(g2, x, y, barRectWidth, barRectHeight, theme, settings.showRangefinderTicks)

            // Filled tactical progress bar
            if (amountFull > 0) {
                val clip = g2.clip
                g2.clip(RoundRectangle2D.Double(x.toDouble(), y.toDouble(), amountFull.toDouble(), barRectHeight.toDouble(), 6.0, 6.0))
                val fillGrad = GradientPaint(
                    x.toFloat(), y.toFloat(), theme.secondary,
                    (x + amountFull).toFloat(), y.toFloat(), theme.primary
                )
                g2.paint = fillGrad
                g2.fillRect(x, y + 2, amountFull, barRectHeight - 4)

                // Subtle diagonal tactical stripes
                g2.color = Color(255, 255, 255, 28)
                var sx = x - barRectHeight
                while (sx < x + amountFull) {
                    g2.drawLine(sx, y + barRectHeight - 2, sx + 8, y + 2)
                    sx += 12
                }
                g2.clip = clip
            }

            // Target reticle / hitmarker on the right side
            val targetX = x + barRectWidth - 10
            val centerY = y + barRectHeight / 2
            if (settings.showHitmarker) {
                Mw4SpriteRenderer.drawHitmarker(g2, targetX, centerY, hitmarkerAlpha, theme)
            }

            // Operator + Companion + Weapon at progress head
            val minOpX = if (settings.companion.name == "NONE") x + 12 else x + 28
            val operatorX = (x + amountFull).coerceIn(minOpX, x + barRectWidth - 26)
            Mw4SpriteRenderer.drawCompanion(
                g2,
                operatorX,
                centerY + 1,
                barRectHeight,
                settings.companion,
                theme,
                stepPhase,
                facingRight = true
            )
            val muzzleX = Mw4SpriteRenderer.drawOperatorAndWeapon(
                g2,
                operatorX,
                centerY + 1,
                barRectHeight,
                settings.operator,
                settings.weapon,
                stepPhase,
                recoilOffset,
                facingRight = true
            )
            val muzzleY = centerY - 1

            // Fire weapons while progressing (< 100%)
            val isActive = progressBar.percentComplete < 0.999
            val now = System.currentTimeMillis()
            if (isActive && settings.showMuzzleFlashAndTracers && now - lastFireTimeMs >= settings.weapon.fireRateMs) {
                lastFireTimeMs = now
                muzzleFlashAlpha = 1.0f
                recoilOffset = 2
                if (muzzleX < targetX - 6) {
                    tracers.add(
                        TracerBullet(
                            x = muzzleX.toDouble(),
                            y = muzzleY + Random.nextDouble(-1.0, 1.0),
                            speed = 9.5,
                            length = 12.0
                        )
                    )
                }
                if (settings.showShellCasings) {
                    casings.add(
                        ShellCasing(
                            x = (muzzleX - 10).toDouble(),
                            y = (muzzleY - 1).toDouble(),
                            vx = Random.nextDouble(-2.2, -0.8),
                            vy = Random.nextDouble(-2.4, -1.2),
                            angle = Random.nextDouble(0.0, Math.PI),
                            spin = Random.nextDouble(-0.4, 0.4)
                        )
                    )
                }
            } else if (!isActive && settings.showHitmarker && hitmarkerAlpha <= 0f) {
                // Flash hitmarker once at completion
                hitmarkerAlpha = 0.85f
            }

            updateAndDrawParticles(g2, x, targetX, y + barRectHeight, theme, facingRight = true)

            if (settings.showMuzzleFlashAndTracers) {
                Mw4SpriteRenderer.drawMuzzleFlash(g2, muzzleX, muzzleY, muzzleFlashAlpha, facingRight = true)
            }

            if (progressBar.isStringPainted) {
                drawProgressText(g2, x, y, barRectWidth, barRectHeight, theme)
            }
        } finally {
            g2.dispose()
        }
    }

    override fun paintIndeterminate(g: Graphics, c: JComponent) {
        val g2 = g.create() as Graphics2D
        try {
            configureGraphics(g2)
            val settings = Mw4ProgressBarSettings.instance.state
            val theme = settings.hudTheme

            val insets = progressBar.insets
            val barRectWidth = progressBar.width - (insets.right + insets.left)
            val barRectHeight = progressBar.height - (insets.top + insets.bottom)
            if (barRectWidth <= 0 || barRectHeight <= 0) return

            val x = insets.left
            val y = insets.top
            val centerY = y + barRectHeight / 2

            drawHudTrack(g2, x, y, barRectWidth, barRectHeight, theme, settings.showRangefinderTicks)

            // Update sweeping operator patrol position
            val minX = x + 22.0
            val maxX = (x + barRectWidth - 26).toDouble().coerceAtLeast(minX + 1.0)
            indeterminatePos += indeterminateDir * 3.2
            if (indeterminatePos >= maxX) {
                indeterminatePos = maxX
                indeterminateDir = -1
            } else if (indeterminatePos <= minX) {
                indeterminatePos = minX
                indeterminateDir = 1
            }

            // Sweeping UAV radar pulse glow behind operator
            val pulseWidth = (barRectWidth * 0.25).toInt().coerceAtLeast(32)
            val glowX = (indeterminatePos - pulseWidth / 2).toInt().coerceIn(x, x + barRectWidth - pulseWidth)
            val radarGrad = GradientPaint(
                glowX.toFloat(), y.toFloat(), Color(theme.primary.red, theme.primary.green, theme.primary.blue, 10),
                (glowX + pulseWidth / 2).toFloat(), y.toFloat(), Color(theme.primary.red, theme.primary.green, theme.primary.blue, 95),
                true
            )
            g2.paint = radarGrad
            g2.fillRoundRect(glowX, y + 2, pulseWidth, barRectHeight - 4, 4, 4)

            val facingRight = indeterminateDir > 0
            Mw4SpriteRenderer.drawCompanion(
                g2,
                indeterminatePos.toInt(),
                centerY + 1,
                barRectHeight,
                settings.companion,
                theme,
                stepPhase,
                facingRight = facingRight
            )
            val muzzleX = Mw4SpriteRenderer.drawOperatorAndWeapon(
                g2,
                indeterminatePos.toInt(),
                centerY + 1,
                barRectHeight,
                settings.operator,
                settings.weapon,
                stepPhase,
                recoilOffset,
                facingRight = facingRight
            )
            val muzzleY = centerY - 1

            val now = System.currentTimeMillis()
            if (settings.showMuzzleFlashAndTracers && now - lastFireTimeMs >= settings.weapon.fireRateMs * 2) {
                lastFireTimeMs = now
                muzzleFlashAlpha = 0.9f
                recoilOffset = 1
                tracers.add(
                    TracerBullet(
                        x = muzzleX.toDouble(),
                        y = muzzleY.toDouble(),
                        speed = if (facingRight) 9.0 else -9.0,
                        length = 11.0
                    )
                )
            }

            updateAndDrawParticles(g2, x + 6, x + barRectWidth - 6, y + barRectHeight, theme, facingRight)

            if (settings.showMuzzleFlashAndTracers) {
                Mw4SpriteRenderer.drawMuzzleFlash(g2, muzzleX, muzzleY, muzzleFlashAlpha, facingRight)
            }

            if (progressBar.isStringPainted) {
                drawProgressText(g2, x, y, barRectWidth, barRectHeight, theme)
            }
        } finally {
            g2.dispose()
        }
    }

    private fun updateAndDrawParticles(
        g2: Graphics2D,
        minX: Int,
        maxX: Int,
        bottomY: Int,
        theme: HudTheme,
        facingRight: Boolean
    ) {
        val tracerIter = tracers.iterator()
        while (tracerIter.hasNext()) {
            val t = tracerIter.next()
            t.x += t.speed
            if (t.x >= maxX || t.x <= minX) {
                if (t.x >= maxX) hitmarkerAlpha = 1.0f
                tracerIter.remove()
            } else {
                Mw4SpriteRenderer.drawTracer(g2, t, theme, facingRight)
            }
        }

        val casingIter = casings.iterator()
        while (casingIter.hasNext()) {
            val c = casingIter.next()
            c.x += c.vx
            c.y += c.vy
            c.vy += 0.35 // gravity
            c.angle += c.spin
            c.alpha -= 0.06f
            if (c.alpha <= 0.05f || c.y > bottomY) {
                casingIter.remove()
            } else {
                Mw4SpriteRenderer.drawShellCasing(g2, c)
            }
        }
    }

    private fun drawHudTrack(
        g2: Graphics2D,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        theme: HudTheme,
        showTicks: Boolean
    ) {
        val shape = RoundRectangle2D.Double(x.toDouble(), y.toDouble(), width.toDouble(), height.toDouble(), 6.0, 6.0)
        g2.color = theme.trackBg
        g2.fill(shape)

        if (showTicks) {
            Mw4SpriteRenderer.drawRangefinderTicks(g2, x, y, width, height, theme)
        }

        g2.color = theme.border
        g2.draw(RoundRectangle2D.Double(x + 0.5, y + 0.5, width - 1.0, height - 1.0, 6.0, 6.0))
    }

    private fun drawProgressText(
        g2: Graphics2D,
        x: Int,
        y: Int,
        width: Int,
        height: Int,
        theme: HudTheme
    ) {
        val text = progressBar.string ?: return
        if (text.isEmpty()) return

        g2.font = progressBar.font.deriveFont(Font.BOLD, 11f)
        val fm = g2.fontMetrics
        val textWidth = SwingUtilities.computeStringWidth(fm, text)
        val tx = x + (width - textWidth) / 2
        val ty = y + (height + fm.ascent - fm.descent) / 2

        g2.color = Color(0, 0, 0, 180)
        g2.drawString(text, tx + 1, ty + 1)
        g2.color = theme.text
        g2.drawString(text, tx, ty)
    }

    private fun configureGraphics(g2: Graphics2D) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON)
    }
}
