package com.codmw4.progressbar.ui

import com.codmw4.progressbar.settings.CompanionType
import com.codmw4.progressbar.settings.HudTheme
import com.codmw4.progressbar.settings.OperatorType
import com.codmw4.progressbar.settings.WeaponType
import java.awt.AlphaComposite
import java.awt.BasicStroke
import java.awt.Color
import java.awt.Graphics2D
import java.awt.Polygon
import java.awt.geom.AffineTransform
import kotlin.math.abs
import kotlin.math.sin

data class TracerBullet(
    var x: Double,
    val y: Double,
    val speed: Double,
    val length: Double
)

data class ShellCasing(
    var x: Double,
    var y: Double,
    var vx: Double,
    var vy: Double,
    var angle: Double,
    val spin: Double,
    var alpha: Float = 1.0f
)

object Mw4SpriteRenderer {

    private val BRASS = Color(0xE8, 0xB9, 0x31)
    private val BRASS_DARK = Color(0x9E, 0x78, 0x18)
    private val GUN_METAL = Color(0x3B, 0x42, 0x48)
    private val GUN_DARK = Color(0x1E, 0x22, 0x26)
    private val WOOD_AK = Color(0x9C, 0x52, 0x21)
    private val SKIN = Color(0xE0, 0xB1, 0x8A)

    /**
     * Draws the selected Task Force 141 operator and weapon centered vertically at [baseY],
     * with the operator's back at [x] and weapon extending to the right.
     * Returns the X coordinate of the weapon's muzzle tip.
     */
    fun drawOperatorAndWeapon(
        g: Graphics2D,
        x: Int,
        baseY: Int,
        height: Int,
        operator: OperatorType,
        weapon: WeaponType,
        stepPhase: Double,
        recoilOffset: Int,
        facingRight: Boolean = true
    ): Int {
        val oldTransform = g.transform
        val scale = (height / 22.0).coerceIn(0.75, 1.6)

        g.translate(x.toDouble(), baseY.toDouble())
        if (!facingRight) {
            g.scale(-scale, scale)
        } else {
            g.scale(scale, scale)
        }

        val legSwing = (sin(stepPhase) * 2.2).toInt()

        // Boots & Legs
        g.color = Color(0x22, 0x26, 0x29)
        g.fillRect(-5 - legSwing, 4, 3, 5)
        g.fillRect(-1 + legSwing, 4, 3, 5)

        // Tactical Vest / Torso
        g.color = when (operator) {
            OperatorType.GHOST -> Color(0x2B, 0x30, 0x36)
            OperatorType.PRICE -> Color(0x3E, 0x4A, 0x35)
            OperatorType.SOAP -> Color(0x34, 0x3B, 0x42)
            OperatorType.GAZ -> Color(0x2F, 0x3A, 0x44)
        }
        g.fillRoundRect(-6, -4, 9, 9, 2, 2)
        // Plate carrier pouches
        g.color = Color(0x1B, 0x1F, 0x23)
        g.fillRect(-5, -1, 7, 3)

        // Head
        g.color = when (operator) {
            OperatorType.GHOST -> Color(0x20, 0x23, 0x27) // black balaclava
            else -> SKIN
        }
        g.fillRoundRect(-5, -11, 7, 7, 3, 3)

        // Operator-specific headgear & face details
        when (operator) {
            OperatorType.GHOST -> {
                // White skull mask jaw/nose print
                g.color = Color(0xE8, 0xEC, 0xEF)
                g.fillRect(-2, -7, 4, 3)
                g.color = Color(0x20, 0x23, 0x27)
                g.fillRect(-1, -6, 1, 1)
                // Tactical shades
                g.color = Color(0x11, 0x11, 0x11)
                g.fillRect(-2, -9, 4, 2)
                g.color = Color(0x5A, 0x7D, 0x9A)
                g.fillRect(-1, -9, 2, 1)
                // Headset
                g.color = Color(0x45, 0x4C, 0x52)
                g.fillRect(-5, -10, 2, 4)
            }
            OperatorType.PRICE -> {
                // Boonie hat
                g.color = Color(0x4E, 0x5A, 0x3C)
                g.fillRect(-7, -12, 11, 2)
                g.fillRect(-5, -14, 7, 2)
                // Beard
                g.color = Color(0x4A, 0x35, 0x25)
                g.fillRect(-3, -7, 5, 3)
                // Eye
                g.color = Color(0x1E, 0x1E, 0x1E)
                g.fillRect(0, -9, 1, 1)
            }
            OperatorType.SOAP -> {
                // Iconic mohawk
                g.color = Color(0x2C, 0x22, 0x1C)
                g.fillRect(-3, -14, 4, 3)
                // Headset
                g.color = Color(0x45, 0x4C, 0x52)
                g.fillRect(-5, -10, 2, 4)
                // Eye
                g.color = Color(0x1E, 0x1E, 0x1E)
                g.fillRect(0, -9, 1, 1)
            }
            OperatorType.GAZ -> {
                // Tactical cap
                g.color = Color(0x26, 0x33, 0x42)
                g.fillRect(-5, -13, 8, 3)
                g.fillRect(1, -11, 3, 1) // cap brim
                // Headset
                g.color = Color(0x45, 0x4C, 0x52)
                g.fillRect(-5, -10, 2, 4)
                // Eye
                g.color = Color(0x1E, 0x1E, 0x1E)
                g.fillRect(0, -9, 1, 1)
            }
        }

        // Weapon (shifted slightly back on recoil)
        val wx = -recoilOffset
        val muzzleLocalX = drawWeapon(g, wx, -2, weapon)

        g.transform = oldTransform
        return if (facingRight) {
            x + (muzzleLocalX * scale).toInt()
        } else {
            x - (muzzleLocalX * scale).toInt()
        }
    }

    private fun drawWeapon(g: Graphics2D, x: Int, y: Int, weapon: WeaponType): Int {
        return when (weapon) {
            WeaponType.M4A1 -> {
                // Stock
                g.color = GUN_DARK
                g.fillRect(x - 2, y, 4, 3)
                // Receiver
                g.color = GUN_METAL
                g.fillRect(x + 2, y, 7, 3)
                // Holo sight
                g.color = GUN_DARK
                g.fillRect(x + 4, y - 2, 3, 2)
                // Magazine
                g.color = Color(0x4E, 0x56, 0x5E)
                g.fillRect(x + 5, y + 3, 2, 4)
                // Barrel & rail
                g.color = GUN_DARK
                g.fillRect(x + 9, y + 1, 9, 2)
                x + 18
            }
            WeaponType.AK47 -> {
                // Wooden stock
                g.color = WOOD_AK
                g.fillRect(x - 3, y + 1, 5, 3)
                // Receiver
                g.color = GUN_METAL
                g.fillRect(x + 2, y, 7, 3)
                // Wooden handguard
                g.color = WOOD_AK
                g.fillRect(x + 9, y + 1, 4, 2)
                // Curved banana magazine
                g.color = Color(0x75, 0x42, 0x1B)
                g.fillRect(x + 6, y + 3, 2, 3)
                g.fillRect(x + 7, y + 5, 2, 2)
                // Barrel
                g.color = GUN_DARK
                g.fillRect(x + 13, y + 1, 6, 1)
                x + 19
            }
            WeaponType.MP5 -> {
                // Compact receiver
                g.color = GUN_DARK
                g.fillRect(x, y, 8, 3)
                // Stick mag
                g.color = GUN_METAL
                g.fillRect(x + 5, y + 3, 2, 4)
                // Suppressor
                g.color = Color(0x2E, 0x34, 0x3A)
                g.fillRect(x + 8, y, 6, 3)
                x + 14
            }
            WeaponType.INTERVENTION -> {
                // Heavy stock
                g.color = GUN_DARK
                g.fillRect(x - 3, y + 1, 5, 3)
                // Receiver
                g.color = Color(0x4A, 0x52, 0x59)
                g.fillRect(x + 2, y, 8, 3)
                // Long scope
                g.color = GUN_DARK
                g.fillRect(x + 3, y - 3, 7, 2)
                g.color = Color(0x4E, 0xA8, 0xDE) // scope lens glint
                g.fillRect(x + 9, y - 3, 1, 1)
                // Long fluted barrel + muzzle brake
                g.color = GUN_METAL
                g.fillRect(x + 10, y + 1, 11, 1)
                g.color = GUN_DARK
                g.fillRect(x + 21, y, 2, 3)
                x + 23
            }
        }
    }

    fun drawMuzzleFlash(g: Graphics2D, muzzleX: Int, muzzleY: Int, intensity: Float, facingRight: Boolean = true) {
        if (intensity <= 0.05f) return
        val oldComposite = g.composite
        g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, intensity.coerceIn(0f, 1f))

        val dir = if (facingRight) 1 else -1
        val poly = Polygon(
            intArrayOf(muzzleX, muzzleX + dir * 7, muzzleX + dir * 3, muzzleX + dir * 9, muzzleX + dir * 3, muzzleX + dir * 6),
            intArrayOf(muzzleY, muzzleY - 4, muzzleY - 1, muzzleY, muzzleY + 1, muzzleY + 4),
            6
        )
        g.color = Color(0xFF, 0xA2, 0x1A)
        g.fillPolygon(poly)

        g.color = Color(0xFF, 0xF3, 0xB0)
        g.fillOval(muzzleX - 1, muzzleY - 2, 4, 4)

        g.composite = oldComposite
    }

    fun drawTracer(g: Graphics2D, tracer: TracerBullet, theme: HudTheme, facingRight: Boolean = true) {
        val x = tracer.x.toInt()
        val y = tracer.y.toInt()
        val tailX = if (facingRight) (tracer.x - tracer.length).toInt() else (tracer.x + tracer.length).toInt()

        val oldStroke = g.stroke
        g.stroke = BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
        g.color = Color(theme.primary.red, theme.primary.green, theme.primary.blue, 140)
        g.drawLine(tailX, y, x, y)

        g.color = Color(0xFF, 0xE6, 0x80)
        g.fillRect(x - 1, y - 1, 3, 2)
        g.stroke = oldStroke
    }

    fun drawShellCasing(g: Graphics2D, casing: ShellCasing) {
        if (casing.alpha <= 0.05f) return
        val oldComposite = g.composite
        val oldTransform: AffineTransform = g.transform

        g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, casing.alpha.coerceIn(0f, 1f))
        g.translate(casing.x, casing.y)
        g.rotate(casing.angle)
        g.color = BRASS
        g.fillRect(-2, -1, 3, 2)
        g.color = BRASS_DARK
        g.fillRect(1, -1, 1, 2)

        g.transform = oldTransform
        g.composite = oldComposite
    }

    fun drawHitmarker(g: Graphics2D, cx: Int, cy: Int, flashAlpha: Float, theme: HudTheme) {
        val oldStroke = g.stroke
        val oldComposite = g.composite

        // Subtle target reticle
        g.color = Color(theme.primary.red, theme.primary.green, theme.primary.blue, 110)
        g.stroke = BasicStroke(1.1f)
        g.drawOval(cx - 5, cy - 5, 10, 10)
        g.drawLine(cx - 7, cy, cx - 3, cy)
        g.drawLine(cx + 3, cy, cx + 7, cy)
        g.drawLine(cx, cy - 7, cx, cy - 3)
        g.drawLine(cx, cy + 3, cx, cy + 7)

        // Classic COD white/red X-hitmarker on impact
        if (flashAlpha > 0.05f) {
            g.composite = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, flashAlpha.coerceIn(0f, 1f))
            g.color = Color.WHITE
            g.stroke = BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
            val inner = 2
            val outer = 6
            g.drawLine(cx - outer, cy - outer, cx - inner, cy - inner)
            g.drawLine(cx + inner, cy - inner, cx + outer, cy - outer)
            g.drawLine(cx - outer, cy + outer, cx - inner, cy + inner)
            g.drawLine(cx + inner, cy + inner, cx + outer, cy + outer)
        }

        g.composite = oldComposite
        g.stroke = oldStroke
    }

    fun drawRangefinderTicks(g: Graphics2D, x: Int, y: Int, width: Int, height: Int, theme: HudTheme) {
        val tickColor = Color(theme.primary.red, theme.primary.green, theme.primary.blue, 55)
        g.color = tickColor
        val steps = 8
        for (i in 1 until steps) {
            val tx = x + (width * i) / steps
            val tickLen = if (i % 2 == 0) 4 else 2
            g.drawLine(tx, y + 1, tx, y + tickLen)
            g.drawLine(tx, y + height - 1, tx, y + height - tickLen)
        }
    }

    fun computePulse(timeMs: Long, periodMs: Long): Float {
        val phase = (timeMs % periodMs).toDouble() / periodMs.toDouble()
        return abs(sin(phase * Math.PI)).toFloat()
    }

    /**
     * Draws the selected tactical companion/pet trailing behind the operator.
     */
    fun drawCompanion(
        g: Graphics2D,
        operatorX: Int,
        baseY: Int,
        height: Int,
        companion: CompanionType,
        theme: HudTheme,
        stepPhase: Double,
        facingRight: Boolean = true
    ) {
        if (companion == CompanionType.NONE) return
        val oldTransform = g.transform
        val scale = (height / 22.0).coerceIn(0.75, 1.6)
        val dir = if (facingRight) 1 else -1
        val cx = operatorX - dir * (16 * scale).toInt()

        g.translate(cx.toDouble(), baseY.toDouble())
        if (!facingRight) {
            g.scale(-scale, scale)
        } else {
            g.scale(scale, scale)
        }

        when (companion) {
            CompanionType.RILEY -> {
                val legSwing = (sin(stepPhase * 1.4) * 2.0).toInt()
                val tailWag = (sin(stepPhase * 2.0) * 1.5).toInt()
                // Tail
                g.color = Color(0x6E, 0x4A, 0x2B)
                g.fillRect(-9, -1 + tailWag, 3, 2)
                // Legs
                g.color = Color(0x8C, 0x62, 0x39)
                g.fillRect(-6 - legSwing, 4, 2, 5)
                g.fillRect(-1 + legSwing, 4, 2, 5)
                // Body (German Shepherd tan/brown)
                g.color = Color(0xA6, 0x76, 0x46)
                g.fillRoundRect(-7, 0, 9, 5, 2, 2)
                // Tactical K9 harness
                g.color = Color(0x2B, 0x30, 0x36)
                g.fillRect(-4, 0, 4, 4)
                // Head & snout
                g.color = Color(0xA6, 0x76, 0x46)
                g.fillRoundRect(0, -4, 5, 5, 2, 2)
                g.fillRect(4, -2, 3, 2)
                // Pointed ears & dark muzzle
                g.color = Color(0x3B, 0x28, 0x18)
                g.fillRect(1, -6, 2, 2)
                g.fillRect(6, -2, 1, 1)
                g.color = Color(0x1E, 0x1E, 0x1E)
                g.fillRect(3, -3, 1, 1)
            }
            CompanionType.UAV_DRONE -> {
                val bob = (sin(stepPhase * 1.2) * 2.0).toInt()
                val rotorW = if (((stepPhase * 3).toInt() % 2) == 0) 6 else 3
                // Rotors
                g.color = Color(0x9A, 0xA4, 0xAE)
                g.fillRect(-5 - rotorW / 2, -8 + bob, rotorW, 1)
                g.fillRect(3 - rotorW / 2, -8 + bob, rotorW, 1)
                // Struts
                g.color = GUN_DARK
                g.fillRect(-5, -7 + bob, 1, 2)
                g.fillRect(3, -7 + bob, 1, 2)
                // Drone body
                g.color = GUN_METAL
                g.fillRoundRect(-6, -5 + bob, 11, 4, 2, 2)
                // Glowing sensor eye
                g.color = theme.primary
                g.fillRect(2, -4 + bob, 2, 2)
            }
            CompanionType.RC_XD -> {
                // Antenna
                g.color = Color(0x88, 0x90, 0x96)
                g.fillRect(-4, -3, 1, 5)
                // Blinking LED
                val ledOn = ((stepPhase * 2).toInt() % 2) == 0
                g.color = if (ledOn) Color(0xFF, 0x3B, 0x30) else Color(0x66, 0x18, 0x18)
                g.fillRect(-4, -4, 2, 2)
                // Chassis
                g.color = Color(0x38, 0x42, 0x36)
                g.fillRoundRect(-6, 2, 11, 4, 2, 2)
                // Wheels
                g.color = Color(0x15, 0x17, 0x19)
                g.fillOval(-6, 5, 4, 4)
                g.fillOval(1, 5, 4, 4)
            }
            CompanionType.NONE -> Unit
        }

        g.transform = oldTransform
    }
}
