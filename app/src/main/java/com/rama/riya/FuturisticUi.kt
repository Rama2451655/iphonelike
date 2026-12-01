package com.rama.riya

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable

/**
 * HIGH-GLOW deep-space background: bright blue / violet / magenta / cyan / teal light orbs blended with SCREEN so they
 * really glow, diagonal light beams, a starfield with sparkle stars, glowing HUD rings, corner brackets, a faint tech
 * grid and a soft vignette so text stays readable. It is drawn ONCE into a bitmap and then only blitted, so it is
 * rich but costs almost no battery.
 */
class AuroraDrawable(private val density: Float) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var w = 0f
    private var h = 0f
    private var cache: android.graphics.Bitmap? = null

    override fun onBoundsChange(b: Rect) {
        w = b.width().toFloat()
        h = b.height().toFloat()
        cache = null
    }

    private fun orb(c: Canvas, cx: Float, cy: Float, r: Float, color: Int, a: Int) {
        val rr = Color.red(color); val gg = Color.green(color); val bb = Color.blue(color)
        paint.shader = RadialGradient(cx, cy, r,
            intArrayOf(Color.argb(a, rr, gg, bb), Color.argb((a * 0.45f).toInt(), rr, gg, bb), Color.argb(0, rr, gg, bb)),
            floatArrayOf(0f, 0.38f, 1f), Shader.TileMode.CLAMP)
        c.drawCircle(cx, cy, r, paint)
        paint.shader = null
    }

    private fun beam(c: Canvas, angle: Float, cx: Float, cy: Float, len: Float, thick: Float, color: Int, a: Int) {
        val rr = Color.red(color); val gg = Color.green(color); val bb = Color.blue(color)
        c.save()
        c.rotate(angle, cx, cy)
        paint.shader = LinearGradient(0f, cy - thick, 0f, cy + thick,
            intArrayOf(Color.argb(0, rr, gg, bb), Color.argb(a, rr, gg, bb), Color.argb(0, rr, gg, bb)), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(cx - len, cy - thick, cx + len, cy + thick, paint)
        paint.shader = null
        c.restore()
    }

    private fun ring(c: Canvas, cx: Float, cy: Float, r: Float, a: Int, sweepStart: Float) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 1.2f * density }
        p.color = Color.argb(a / 2, 100, 210, 255)
        c.drawCircle(cx, cy, r, p)
        p.strokeWidth = 2.4f * density; p.strokeCap = Paint.Cap.ROUND; p.color = Color.argb(a, 140, 230, 255)
        val oval = android.graphics.RectF(cx - r, cy - r, cx + r, cy + r)
        c.drawArc(oval, sweepStart, 70f, false, p)
        c.drawArc(oval, sweepStart + 150f, 28f, false, p)
        c.drawArc(oval, sweepStart + 230f, 12f, false, p)
    }

    private fun render(c: Canvas) {
        // 1) deep base
        paint.shader = LinearGradient(0f, 0f, 0f, h,
            intArrayOf(Color.rgb(2, 3, 14), Color.rgb(9, 8, 34), Color.rgb(3, 5, 20)), floatArrayOf(0f, 0.5f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, paint); paint.shader = null

        // 2) glowing orbs (SCREEN blend = they brighten each other like real light)
        paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SCREEN)
        orb(c, w * 0.02f, h * 0.00f, w * 1.15f, Color.rgb(10, 132, 255), 205)     // electric blue, top-left
        orb(c, w * 1.02f, h * 0.28f, w * 1.00f, Color.rgb(150, 70, 255), 190)     // violet, right
        orb(c, w * 0.92f, h * 0.78f, w * 0.90f, Color.rgb(255, 55, 160), 150)     // hot magenta, lower right
        orb(c, w * 0.05f, h * 1.00f, w * 1.10f, Color.rgb(40, 215, 255), 175)     // cyan, bottom-left
        orb(c, w * 0.00f, h * 0.52f, w * 0.70f, Color.rgb(191, 90, 242), 110)     // purple, left
        orb(c, w * 0.55f, h * 0.60f, w * 0.65f, Color.rgb(48, 209, 190), 70)      // teal haze, middle
        orb(c, w * 0.62f, h * 0.10f, w * 0.55f, Color.rgb(255, 255, 255), 40)     // white bloom, top
        // 3) light beams
        beam(c, -32f, w * 0.5f, h * 0.22f, w * 1.6f, 26f * density, Color.rgb(100, 210, 255), 70)
        beam(c, -32f, w * 0.5f, h * 0.30f, w * 1.6f, 7f * density, Color.rgb(255, 255, 255), 55)
        beam(c, 24f, w * 0.5f, h * 0.70f, w * 1.6f, 30f * density, Color.rgb(191, 90, 242), 62)
        beam(c, 24f, w * 0.5f, h * 0.77f, w * 1.6f, 6f * density, Color.rgb(255, 120, 220), 50)
        paint.xfermode = null

        // 4) faint tech grid
        val grid = Paint().apply { color = Color.argb(16, 140, 200, 255); strokeWidth = 1f }
        val step = 40f * density
        var x = 0f
        while (x <= w) { c.drawLine(x, 0f, x, h, grid); x += step }
        var y = 0f
        while (y <= h) { c.drawLine(0f, y, w, y, grid); y += step }

        // 5) glowing HUD rings
        ring(c, w * 0.86f, h * 0.17f, w * 0.34f, 150, 200f)
        ring(c, w * 0.86f, h * 0.17f, w * 0.22f, 120, 20f)
        ring(c, w * 0.10f, h * 0.90f, w * 0.40f, 130, 300f)
        ring(c, w * 0.10f, h * 0.90f, w * 0.27f, 100, 110f)

        // 6) starfield + sparkle stars
        val rnd = java.util.Random(7L)
        val star = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 170) {
            val sx = rnd.nextFloat() * w; val sy = rnd.nextFloat() * h
            val sr = (0.5f + rnd.nextFloat() * 1.3f) * density
            val al = 70 + rnd.nextInt(185)
            val tint = rnd.nextInt(3)
            star.color = when (tint) { 0 -> Color.argb(al, 255, 255, 255); 1 -> Color.argb(al, 150, 215, 255); else -> Color.argb(al, 220, 170, 255) }
            c.drawCircle(sx, sy, sr, star)
        }
        val spark = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }
        for (i in 0 until 16) {
            val sx = rnd.nextFloat() * w; val sy = rnd.nextFloat() * h
            val sr = (5f + rnd.nextFloat() * 9f) * density
            spark.shader = RadialGradient(sx, sy, sr, intArrayOf(Color.argb(210, 200, 235, 255), Color.argb(0, 120, 190, 255)), null, Shader.TileMode.CLAMP)
            c.drawCircle(sx, sy, sr, spark); spark.shader = null
            spark.strokeWidth = 1.1f * density; spark.color = Color.argb(190, 235, 248, 255)
            c.drawLine(sx - sr * 1.5f, sy, sx + sr * 1.5f, sy, spark)
            c.drawLine(sx, sy - sr * 1.5f, sx, sy + sr * 1.5f, spark)
        }

        // 7) corner brackets
        val br = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f * density; strokeCap = Paint.Cap.ROUND; color = Color.argb(150, 120, 225, 255) }
        val m = 12f * density; val l = 22f * density
        c.drawLine(m, m + l, m, m, br); c.drawLine(m, m, m + l, m, br)
        c.drawLine(w - m - l, m, w - m, m, br); c.drawLine(w - m, m, w - m, m + l, br)
        c.drawLine(m, h - m - l, m, h - m, br); c.drawLine(m, h - m, m + l, h - m, br)
        c.drawLine(w - m - l, h - m, w - m, h - m, br); c.drawLine(w - m, h - m, w - m, h - m - l, br)

        // 8) soft vignette keeps text readable on top of all that light
        paint.shader = RadialGradient(w * 0.5f, h * 0.5f, Math.hypot(w.toDouble(), h.toDouble()).toFloat() * 0.62f,
            intArrayOf(Color.argb(0, 0, 0, 0), Color.argb(0, 0, 0, 0), Color.argb(105, 0, 0, 8)), floatArrayOf(0f, 0.55f, 1f), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, paint); paint.shader = null
    }

    /** Drawn once into a bitmap; every later frame is a single blit. */
    override fun draw(canvas: Canvas) {
        if (w <= 0f || h <= 0f) return
        var b = cache
        if (b == null || b.width != w.toInt() || b.height != h.toInt()) {
            b = try { android.graphics.Bitmap.createBitmap(w.toInt(), h.toInt(), android.graphics.Bitmap.Config.ARGB_8888) } catch (e: Throwable) { null }
            if (b != null) { render(Canvas(b)); cache = b } else { render(canvas); return }
        }
        canvas.drawBitmap(b, 0f, 0f, null)
    }

    override fun setAlpha(alpha: Int) {}
    override fun setColorFilter(colorFilter: ColorFilter?) {}
    @Deprecated("Deprecated in Java")
    override fun getOpacity(): Int = PixelFormat.OPAQUE
}

/** Glass, inset and neon-accent surfaces used by every screen. */
object Fx {
    val cyan: Int = Color.rgb(100, 210, 255)

    /** Frosted glass card: translucent white gradient with a thin cyan edge. */
    fun glass(radius: Float, density: Float): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(Color.argb(58, 255, 255, 255), Color.argb(20, 255, 255, 255))).apply {
            cornerRadius = radius
            setStroke(maxOf(1, (density * 1.3f).toInt()), Color.argb(135, 110, 220, 255))
        }

    /** Recessed field / unselected control. */
    fun inset(radius: Float): GradientDrawable = GradientDrawable().apply {
        setColor(Color.argb(38, 255, 255, 255))
        cornerRadius = radius
        setStroke(1, Color.argb(30, 255, 255, 255))
    }

    /** Primary button: blue to violet to magenta neon gradient. */
    fun accent(radius: Float): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
            intArrayOf(Color.rgb(10, 132, 255), Color.rgb(94, 92, 230), Color.rgb(191, 90, 242))).apply {
            cornerRadius = radius
            setStroke(1, Color.argb(100, 255, 255, 255))
        }
}

/** Shown once per app launch. */
object Boot { @Volatile var shown = false }

/**
 * Neon microphone button. A glowing ring turns slowly while the assistant is busy (listening, thinking, speaking)
 * and sits still and dim when it is stopped. The animation loop only runs while something is happening and the window is visible.
 */
class NeonMicView(ctx: android.content.Context) : android.view.View(ctx) {
    @Volatile var mode = "stopped"       // stopped | idle | listening | thinking | speaking
        set(v) { if (field != v) { field = v; if (v == "stopped" || v == "idle") stopLoop() else startLoop(); invalidate() } }

    private val d = resources.displayMetrics.density
    private val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3.2f * d }
    private val disk = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = Color.argb(150, 8, 10, 26) }
    private val glow = Paint(Paint.ANTI_ALIAS_FLAG)
    private val icon = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.6f * d; strokeCap = Paint.Cap.ROUND }
    private val body = android.graphics.RectF()
    private val cup = android.graphics.RectF()
    private var sweep: android.graphics.SweepGradient? = null
    private var haze: RadialGradient? = null
    private var angle = 0f
    private var last = 0L
    private var looping = false
    private val frame = object : Runnable {
        override fun run() {
            if (!looping) return
            val now = System.nanoTime()
            if (last != 0L) angle = (angle + (now - last) / 1_000_000_000f * (if (mode == "listening") 110f else 60f)) % 360f
            last = now
            invalidate()
            postOnAnimation(this)
        }
    }

    private fun startLoop() { if (looping || windowVisibility != VISIBLE || !isAttachedToWindow) return; looping = true; last = 0L; postOnAnimation(frame) }
    private fun stopLoop() { looping = false; removeCallbacks(frame) }
    override fun onAttachedToWindow() { super.onAttachedToWindow(); if (mode != "stopped" && mode != "idle") startLoop() }
    override fun onDetachedFromWindow() { stopLoop(); super.onDetachedFromWindow() }
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) { if (mode != "stopped" && mode != "idle") startLoop() } else stopLoop()
    }

    override fun onSizeChanged(w: Int, h: Int, ow: Int, oh: Int) {
        val cx = w / 2f; val cy = h / 2f
        sweep = android.graphics.SweepGradient(cx, cy,
            intArrayOf(Color.rgb(10, 132, 255), Color.rgb(191, 90, 242), Color.rgb(255, 55, 95), Color.rgb(100, 210, 255), Color.rgb(10, 132, 255)), null)
        haze = RadialGradient(cx, cy, minOf(w, h) / 2f, intArrayOf(Color.argb(120, 100, 150, 255), Color.argb(0, 100, 150, 255)), null, Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat(); val h = height.toFloat()
        val cx = w / 2f; val cy = h / 2f
        val r = minOf(w, h) / 2f - 8f * d
        val on = mode != "stopped"
        if (on) { glow.shader = haze; canvas.drawCircle(cx, cy, minOf(w, h) / 2f, glow) }
        canvas.drawCircle(cx, cy, r, disk)
        if (on) {
            ring.shader = sweep
            canvas.save(); canvas.rotate(angle, cx, cy); canvas.drawCircle(cx, cy, r, ring); canvas.restore()
        } else {
            ring.shader = null; ring.color = Color.argb(120, 142, 142, 147)
            canvas.drawCircle(cx, cy, r, ring)
        }
        icon.color = if (on) Color.WHITE else Color.rgb(142, 142, 147)
        val u = r / 10f
        body.set(cx - 2.4f * u, cy - 5.6f * u, cx + 2.4f * u, cy + 1.6f * u)
        canvas.drawRoundRect(body, 2.4f * u, 2.4f * u, icon)
        cup.set(cx - 4.4f * u, cy - 3.2f * u, cx + 4.4f * u, cy + 3.8f * u)
        canvas.drawArc(cup, 0f, 180f, false, icon)
        canvas.drawLine(cx, cy + 3.8f * u, cx, cy + 6.2f * u, icon)
        canvas.drawLine(cx - 2.2f * u, cy + 6.2f * u, cx + 2.2f * u, cy + 6.2f * u, icon)
    }
}
