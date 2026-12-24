package com.example.service

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import com.example.data.model.ReactorState
import com.example.engine.AccessibilityBridge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * Floating Crimson Hologram Overlay appearing above supported apps when authorized
 * via SYSTEM_ALERT_WINDOW. Includes rotating energy rings, state indicator, drag support,
 * and instant tap-to-stop dismissal.
 */
class HologramOverlayService : Service() {

    private var windowManager: WindowManager? = null
    private var overlayView: HologramReactorView? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onBind(intent: Intent?): IBinder? = null

    @SuppressLint("ClickableViewAccessibility")
    override fun onCreate() {
        super.onCreate()
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val density = resources.displayMetrics.density
        val sizePx = (116 * density).toInt()

        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.END
            x = (16 * density).toInt()
            y = (140 * density).toInt()
        }

        val view = HologramReactorView(this).apply {
            setOnClickListener {
                AccessibilityBridge.onEmergencyStopRequested?.invoke()
                stopSelf()
            }
            var initialX = 0
            var initialY = 0
            var touchX = 0f
            var touchY = 0f
            var moved = false
            setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        touchX = event.rawX
                        touchY = event.rawY
                        moved = false
                        true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (touchX - event.rawX).toInt()
                        val dy = (event.rawY - touchY).toInt()
                        if (kotlin.math.abs(dx) > 8 || kotlin.math.abs(dy) > 8) moved = true
                        params.x = initialX + dx
                        params.y = initialY + dy
                        runCatching { windowManager?.updateViewLayout(v, params) }
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        if (!moved) v.performClick()
                        true
                    }
                    else -> false
                }
            }
        }

        overlayView = view
        runCatching { windowManager?.addView(view, params) }
        AccessibilityBridge.setOverlayVisible(true)

        serviceScope.launch {
            combine(
                AccessibilityBridge.overlayState,
                AccessibilityBridge.overlayCaption
            ) { state, caption -> state to caption }.collect { (state, _) ->
                overlayView?.updateState(state)
            }
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        overlayView?.stopAnimation()
        overlayView?.let { runCatching { windowManager?.removeView(it) } }
        overlayView = null
        AccessibilityBridge.setOverlayVisible(false)
        super.onDestroy()
    }

    private class HologramReactorView(context: Context) : View(context) {
        private var angle = 0f
        private var state: ReactorState = ReactorState.IDLE
        private val arcBounds = RectF()
        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
        private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
        private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = 24f
            isFakeBoldText = true
        }

        private val animator = ValueAnimator.ofFloat(0f, 360f).apply {
            duration = 3200L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener {
                angle = it.animatedValue as Float
                invalidate()
            }
            start()
        }

        fun updateState(newState: ReactorState) {
            state = newState
            invalidate()
        }

        fun stopAnimation() {
            animator.cancel()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val cx = width / 2f
            val cy = height / 2f
            val radius = (minOf(width, height) / 2f) - 8f
            val accentColor = when (state) {
                ReactorState.IDLE -> Color.parseColor("#FF1F3D")
                ReactorState.LISTENING -> Color.parseColor("#00E5FF")
                ReactorState.THINKING -> Color.parseColor("#FF5A36")
                ReactorState.SPEAKING -> Color.parseColor("#FF1F3D")
                ReactorState.SUCCESS -> Color.parseColor("#1EE384")
                ReactorState.ERROR -> Color.parseColor("#FF3B30")
            }

            bgPaint.shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(Color.argb(230, 12, 12, 18), Color.argb(165, 5, 5, 7), Color.TRANSPARENT),
                floatArrayOf(0.55f, 0.85f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawCircle(cx, cy, radius, bgPaint)

            // Outer rotating ring
            ringPaint.color = accentColor
            ringPaint.strokeWidth = 5f
            arcBounds.set(cx - radius * 0.82f, cy - radius * 0.82f, cx + radius * 0.82f, cy + radius * 0.82f)
            canvas.drawArc(arcBounds, angle, 95f, false, ringPaint)
            canvas.drawArc(arcBounds, angle + 140f, 95f, false, ringPaint)
            canvas.drawArc(arcBounds, angle + 280f, 55f, false, ringPaint)

            // Inner counter-rotating ring
            ringPaint.strokeWidth = 3f
            ringPaint.alpha = 180
            arcBounds.set(cx - radius * 0.58f, cy - radius * 0.58f, cx + radius * 0.58f, cy + radius * 0.58f)
            canvas.drawArc(arcBounds, -angle * 1.4f, 130f, false, ringPaint)
            canvas.drawArc(arcBounds, -angle * 1.4f + 190f, 110f, false, ringPaint)

            // Core dot
            corePaint.color = accentColor
            corePaint.alpha = 190
            canvas.drawCircle(cx, cy, radius * 0.28f, corePaint)

            labelPaint.textSize = radius * 0.20f
            canvas.drawText(
                when (state) {
                    ReactorState.LISTENING -> "MIC"
                    ReactorState.THINKING -> "AI"
                    ReactorState.SPEAKING -> "VOX"
                    ReactorState.SUCCESS -> "OK"
                    ReactorState.ERROR -> "!"
                    else -> "STOP"
                },
                cx,
                cy + (labelPaint.textSize * 0.35f),
                labelPaint
            )
        }
    }
}
