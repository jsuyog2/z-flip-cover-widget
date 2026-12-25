package com.jsuyog.zflipcoverwidget.service

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.Window
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Translucent popup dialog shown before enabling the flashlight from the widget
 * or quick actions. Styled to match the matte charcoal + coral-orange theme.
 */
class FlashlightConfirmActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setBackgroundDrawableResource(android.R.color.transparent)
        setFinishOnTouchOutside(true)

        val dp = { value: Float ->
            TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                value,
                resources.displayMetrics
            ).toInt()
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24f), dp(24f), dp(24f), dp(24f))
            setOnClickListener { finish() }
        }

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(24f), dp(22f), dp(24f), dp(20f))
            isClickable = true
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24f).toFloat()
                setColor(Color.parseColor("#1D2027"))
                setStroke(dp(1f), Color.parseColor("#323642"))
            }
        }

        val title = TextView(this).apply {
            text = "Turn on Flashlight?"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
        }

        val message = TextView(this).apply {
            text = "Tap OK to turn on your device flashlight."
            setTextColor(Color.parseColor("#A3AAB5"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(8f), 0, dp(20f))
        }

        val buttonRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.END
        }

        val cancelBtn = Button(this).apply {
            text = "Cancel"
            isAllCaps = false
            setTextColor(Color.parseColor("#D1D5DB"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24f).toFloat()
                setColor(Color.parseColor("#282C35"))
            }
            setPadding(dp(20f), dp(10f), dp(20f), dp(10f))
            setOnClickListener { finish() }
        }

        val spacer = android.view.View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(10f), 1)
        }

        val okBtn = Button(this).apply {
            text = "OK"
            isAllCaps = false
            setTextColor(Color.WHITE)
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dp(24f).toFloat()
                setColor(Color.parseColor("#F36835"))
            }
            setPadding(dp(26f), dp(10f), dp(26f), dp(10f))
            setOnClickListener {
                CoverActionExecutor.setFlashlight(applicationContext, true)
                finish()
            }
        }

        buttonRow.addView(cancelBtn)
        buttonRow.addView(spacer)
        buttonRow.addView(okBtn)

        card.addView(title)
        card.addView(message)
        card.addView(buttonRow)

        val cardParams = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        root.addView(card, cardParams)
        setContentView(root)
    }

    companion object {
        fun show(context: Context) {
            runCatching {
                val intent = Intent(context, FlashlightConfirmActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
                }
                context.startActivity(intent)
            }
        }
    }
}
