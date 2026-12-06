package com.mark.pocketcounter

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("counter", Context.MODE_PRIVATE) }
    private var count = 0
    private lateinit var countLabel: TextView

    private val backgroundColor = Color.rgb(11, 18, 32)
    private val panelColor = Color.rgb(19, 31, 49)
    private val mintColor = Color.rgb(124, 231, 210)
    private val mutedColor = Color.rgb(157, 174, 195)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        count = prefs.getInt("count", 0)
        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        window.decorView.systemUiVisibility = 0
        buildScreen()
    }

    private fun buildScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(28), dp(24), dp(24))
            setBackgroundColor(backgroundColor)
        }

        val eyebrow = text("МАЛЕНЬКИЙ ИНСТРУМЕНТ", 12f, mutedColor, true).apply {
            letterSpacing = 0.14f
            gravity = Gravity.CENTER
        }
        root.addView(eyebrow, matchWrap())

        val title = text("Карманный счётчик", 27f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap().apply { topMargin = dp(10) })

        val subtitle = text("Ничего лишнего. Просто считай.", 14f, mutedColor).apply {
            gravity = Gravity.CENTER
        }
        root.addView(subtitle, matchWrap().apply { topMargin = dp(8) })

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(34), dp(20), dp(28))
            background = rounded(panelColor, 28)
        }
        root.addView(panel, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ).apply {
            topMargin = dp(34)
            bottomMargin = dp(24)
        })

        panel.addView(text("ТЕКУЩЕЕ ЗНАЧЕНИЕ", 11f, mutedColor, true).apply {
            letterSpacing = 0.12f
            gravity = Gravity.CENTER
        }, matchWrap())

        countLabel = text(count.toString(), 76f, Color.WHITE, true).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
        }
        panel.addView(countLabel, matchWrap().apply {
            topMargin = dp(18)
            bottomMargin = dp(22)
        })

        panel.addView(View(this).apply {
            setBackgroundColor(Color.rgb(43, 61, 81))
        }, LinearLayout.LayoutParams(dp(54), dp(2)).apply {
            bottomMargin = dp(24)
        })

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        panel.addView(buttons, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(68)
        ))

        val minusButton = button("−", panelColor, Color.WHITE, 25f).apply {
            setOnClickListener {
                if (count > 0) changeCount(count - 1)
            }
        }
        buttons.addView(minusButton,
            LinearLayout.LayoutParams(0, dp(64), 1f).apply { marginEnd = dp(10) }
        )

        val plusButton = button("+", mintColor, backgroundColor, 29f).apply {
            setOnClickListener { changeCount(count + 1) }
        }
        buttons.addView(plusButton,
            LinearLayout.LayoutParams(0, dp(64), 1f).apply { marginStart = dp(10) }
        )

        panel.addView(text("Счёт сохраняется автоматически", 12f, mutedColor).apply {
            gravity = Gravity.CENTER
        }, matchWrap().apply { topMargin = dp(22) })

        root.addView(button("СБРОСИТЬ СЧЁТ", backgroundColor, mutedColor, 13f).apply {
            letterSpacing = 0.08f
            setOnClickListener {
                if (count == 0) return@setOnClickListener
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Сбросить счёт?")
                    .setMessage("Текущее значение будет обнулено.")
                    .setNegativeButton("Отмена", null)
                    .setPositiveButton("Сбросить") { _, _ -> changeCount(0) }
                    .show()
            }
        }, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
        ))

        setContentView(root)
    }

    private fun changeCount(value: Int) {
        count = value.coerceAtLeast(0)
        countLabel.text = count.toString()
        prefs.edit().putInt("count", count).apply()
        vibrate()
    }

    private fun vibrate() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as? Vibrator ?: return
        if (!vibrator.hasVibrator()) return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(18, 45))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(18)
        }
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean = false) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun button(label: String, color: Int, textColor: Int, size: Float) =
        Button(this).apply {
            text = label
            textSize = size
            setTextColor(textColor)
            isAllCaps = false
            stateListAnimator = null
            background = rounded(color, 18)
            minHeight = 0
            minimumHeight = 0
            minWidth = 0
            minimumWidth = 0
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
