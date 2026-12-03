package com.cr7.progressbar.ui

import com.cr7.progressbar.settings.Cr7KitTheme
import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics2D
import java.awt.geom.AffineTransform
import java.awt.image.BufferedImage
import javax.imageio.ImageIO
import kotlin.math.abs
import kotlin.math.sin

data class CelebrationSpark(
    var x: Double,
    var y: Double,
    val vx: Double,
    val vy: Double,
    var life: Float = 1.0f,
    val color: Color
)

object Cr7SpriteRenderer {

    private val runSprite: BufferedImage? by lazy { loadSprite("/sprites/cr7_run.png") }
    private val siuSprite: BufferedImage? by lazy { loadSprite("/sprites/cr7_siu.png") }

    private fun loadSprite(path: String): BufferedImage? {
        return try {
            Cr7SpriteRenderer::class.java.getResourceAsStream(path)?.use { ImageIO.read(it) }
        } catch (_: Exception) {
            null
        }
    }

    fun drawRonaldoSprite(
        g: Graphics2D,
        centerX: Int,
        centerY: Int,
        targetHeight: Int,
        stepPhase: Double,
        isSiu: Boolean,
        facingRight: Boolean = true
    ) {
        val img = (if (isSiu) siuSprite else runSprite) ?: return
        val aspect = img.width.toDouble() / img.height.toDouble()
        val drawH = targetHeight.coerceAtLeast(16)
        val drawW = (drawH * aspect).toInt().coerceAtLeast(12)

        val bob = if (isSiu) 0.0 else abs(sin(stepPhase)) * 2.2
        val tilt = if (isSiu) 0.0 else sin(stepPhase) * 0.07

        val oldTransform: AffineTransform = g.transform
        g.translate(centerX.toDouble(), centerY.toDouble() - bob)
        if (!facingRight) {
            g.scale(-1.0, 1.0)
        }
        if (tilt != 0.0) {
            g.rotate(tilt)
        }
        g.drawImage(img, -drawW / 2, -drawH / 2, drawW, drawH, null)
        g.transform = oldTransform
    }

    fun drawGoalNet(g: Graphics2D, gx: Int, cy: Int, barHeight: Int) {
        val gh = (barHeight * 0.72).toInt().coerceAtLeast(12)
        val gy = cy - gh / 2
        val oldStroke = g.stroke
        g.color = Color.WHITE
        g.stroke = BasicStroke(1.8f)
        g.drawRect(gx - 9, gy, 9, gh)

        g.color = Color(255, 255, 255, 90)
        g.stroke = BasicStroke(1.0f)
        g.drawLine(gx - 5, gy, gx - 5, gy + gh)
        g.drawLine(gx - 9, cy, gx, cy)
        g.stroke = oldStroke
    }

    fun drawShockwave(g: Graphics2D, cx: Int, cy: Int, burstTick: Int, theme: Cr7KitTheme) {
        if (burstTick <= 0 || burstTick >= 28) return
        val oldComposite = g.composite
        val oldStroke = g.stroke
        val alpha = (1.0f - burstTick / 28.0f).coerceIn(0f, 1f)
        g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha)
        g.color = theme.text
        g.stroke = BasicStroke(2.0f)
        val r = (burstTick * 1.6).toInt()
        g.drawOval(cx - r, cy - r, r * 2, r * 2)
        g.stroke = oldStroke
        g.composite = oldComposite
    }

    fun drawSpark(g: Graphics2D, s: CelebrationSpark) {
        if (s.life <= 0.05f) return
        val oldComposite = g.composite
        g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, s.life.coerceIn(0f, 1f))
        g.color = s.color
        g.fillRect(s.x.toInt() - 1, s.y.toInt() - 1, 3, 3)
        g.composite = oldComposite
    }
}
