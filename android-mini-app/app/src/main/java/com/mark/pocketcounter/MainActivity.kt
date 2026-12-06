package com.mark.pocketcounter

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.StateListDrawable
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("counter", Context.MODE_PRIVATE) }
    private var count = 0
    private lateinit var countLabel: TextView

    private var backgroundColor = Color.rgb(10, 14, 25)
    private var panelColor = Color.rgb(22, 29, 45)
    private var tileColor = Color.rgb(13, 19, 32)
    private var mintColor = Color.rgb(67, 230, 177)
    private var mintSoft = Color.rgb(31, 91, 79)
    private var mutedColor = Color.rgb(157, 171, 194)
    private var primaryTextColor = Color.WHITE
    private var pressedTextColor = backgroundColor
    private var panelBorderColor = Color.rgb(43, 58, 78)
    private var dividerColor = Color.rgb(48, 65, 83)
    private var isDarkTheme = true
    private val landscape: Boolean
        get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        count = prefs.getInt("count", 0)
        applyThemeColors()
        buildScreen()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        applyThemeColors()
        buildScreen()
    }

    private fun applyThemeColors() {
        isDarkTheme = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        if (isDarkTheme) {
            backgroundColor = Color.rgb(10, 14, 25)
            panelColor = Color.rgb(22, 29, 45)
            tileColor = Color.rgb(13, 19, 32)
            mintColor = Color.rgb(67, 230, 177)
            mintSoft = Color.rgb(31, 91, 79)
            mutedColor = Color.rgb(157, 171, 194)
            primaryTextColor = Color.WHITE
            pressedTextColor = backgroundColor
            panelBorderColor = Color.rgb(43, 58, 78)
            dividerColor = Color.rgb(48, 65, 83)
        } else {
            backgroundColor = Color.rgb(241, 245, 248)
            panelColor = Color.rgb(255, 255, 255)
            tileColor = Color.rgb(232, 238, 242)
            mintColor = Color.rgb(25, 145, 111)
            mintSoft = Color.rgb(166, 213, 198)
            mutedColor = Color.rgb(91, 106, 119)
            primaryTextColor = Color.rgb(25, 36, 47)
            pressedTextColor = Color.WHITE
            panelBorderColor = Color.rgb(218, 227, 232)
            dividerColor = Color.rgb(210, 220, 226)
        }

        window.statusBarColor = backgroundColor
        window.navigationBarColor = backgroundColor
        var systemBarFlags = 0
        if (!isDarkTheme) {
            systemBarFlags = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                systemBarFlags = systemBarFlags or View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            }
        }
        window.decorView.systemUiVisibility = systemBarFlags
    }

    private fun buildScreen() {
        if (landscape) buildLandscape() else buildPortrait()
    }

    private fun buildPortrait() {
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(24))
            setBackgroundColor(backgroundColor)
        }
        addHeader(content, centered = true)

        content.addView(buildCounterPanel(compact = false), LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(28)
            bottomMargin = dp(20)
        })
        content.addView(buildResetButton(), LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(54)
        ))
        addAuthorSignature(content, centered = true)

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            clipToPadding = false
            setBackgroundColor(backgroundColor)
            addView(content, ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ))
        }
        setContentView(scroll)
    }

    private fun buildLandscape() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(26), dp(16), dp(26), dp(16))
            setBackgroundColor(backgroundColor)
        }

        val left = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
        }
        addHeader(left, centered = false)
        left.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        left.addView(buildResetButton(), LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(50)
        ))
        addAuthorSignature(left, centered = false)

        root.addView(left, LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 0.82f
        ).apply { marginEnd = dp(22) })

        root.addView(buildCounterPanel(compact = true), LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1.18f
        ))
        setContentView(root)
    }

    private fun addHeader(parent: LinearLayout, centered: Boolean) {
        val alignment = if (centered) Gravity.CENTER else Gravity.START
        parent.addView(text("КАРМАННЫЙ ИНСТРУМЕНТ", 10f, mintColor, true).apply {
            gravity = alignment
            letterSpacing = 0.18f
        }, matchWrap())

        parent.addView(text("Карманный\nсчётчик", if (landscape) 27f else 30f, primaryTextColor, true).apply {
            gravity = alignment
            setLineSpacing(0f, 0.96f)
        }, matchWrap().apply { topMargin = dp(9) })

        parent.addView(text("Ничего лишнего. Просто считай.", 13f, mutedColor).apply {
            gravity = alignment
        }, matchWrap().apply { topMargin = dp(9) })
    }

    private fun addAuthorSignature(parent: LinearLayout, centered: Boolean) {
        val signature = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            val mark = TextView(this@MainActivity).apply {
                text = "M"
                textSize = 17f
                setTextColor(mintColor)
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
                gravity = Gravity.CENTER
                background = rounded(tileColor, 10).apply {
                    setStroke(dp(1), mintSoft)
                }
            }
            addView(mark, LinearLayout.LayoutParams(dp(34), dp(34)))

            val labels = LinearLayout(this@MainActivity).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_VERTICAL
                addView(text("CRAFTED BY PAVEL & MARK", 9f, mintColor, true).apply {
                    letterSpacing = 0.15f
                }, matchWrap())
                addView(text("Small tools. Thoughtfully made.", 9f, mutedColor), matchWrap().apply {
                    topMargin = dp(3)
                })
            }
            addView(labels, LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginStart = dp(9) })
        }
        parent.addView(signature, LinearLayout.LayoutParams(
            if (centered) ViewGroup.LayoutParams.WRAP_CONTENT else ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(18)
            if (centered) gravity = Gravity.CENTER
        })
    }

    private fun buildCounterPanel(compact: Boolean): LinearLayout {
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(
                dp(if (compact) 18 else 20),
                dp(if (compact) 14 else 26),
                dp(if (compact) 18 else 20),
                dp(if (compact) 14 else 22)
            )
            background = rounded(panelColor, 26).apply {
                setStroke(dp(1), panelBorderColor)
            }
        }

        panel.addView(text("ТЕКУЩЕЕ ЗНАЧЕНИЕ", 10f, mutedColor, true).apply {
            gravity = Gravity.CENTER
            letterSpacing = 0.16f
        }, matchWrap())

        countLabel = text(count.toString(), if (compact) 64f else 76f, primaryTextColor, true).apply {
            gravity = Gravity.CENTER
            includeFontPadding = false
            setShadowLayer(dp(18).toFloat(), 0f, 0f, Color.argb(55, 67, 230, 177))
        }
        panel.addView(countLabel, matchWrap().apply {
            topMargin = dp(if (compact) 8 else 16)
            bottomMargin = dp(if (compact) 14 else 20)
        })

        panel.addView(View(this).apply {
            background = rounded(dividerColor, 2)
        }, LinearLayout.LayoutParams(dp(48), dp(2)).apply {
            bottomMargin = dp(if (compact) 14 else 22)
        })

        val buttons = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        panel.addView(buttons, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(if (compact) 58 else 66)
        ))

        val minusButton = button("−", tileColor, primaryTextColor, if (compact) 27f else 30f, outlined = true).apply {
            setOnClickListener {
                if (count > 0) changeCount(count - 1)
            }
        }
        buttons.addView(minusButton, LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 1f
        ).apply { marginEnd = dp(8) })

        val plusButton = button("+", tileColor, primaryTextColor, if (compact) 29f else 32f, outlined = true).apply {
            setOnClickListener { if (count < Int.MAX_VALUE) changeCount(count + 1) }
        }
        buttons.addView(plusButton, LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 1f
        ).apply { marginStart = dp(8) })

        panel.addView(text("Счёт сохраняется автоматически", 11f, mutedColor).apply {
            gravity = Gravity.CENTER
        }, matchWrap().apply { topMargin = dp(if (compact) 12 else 18) })

        return panel
    }

    private fun buildResetButton() = button(
        "СБРОСИТЬ СЧЁТ", tileColor, mutedColor, 12f, outlined = true
    ).apply {
        letterSpacing = 0.12f
        setOnClickListener {
            if (count != 0) changeCount(0)
        }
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

    private fun button(
        label: String,
        color: Int,
        textColor: Int,
        size: Float,
        outlined: Boolean = false
    ) = Button(this).apply {
        text = label
        textSize = size
        isAllCaps = false
        stateListAnimator = null
        val normalBackground = rounded(color, 18).apply {
            if (outlined) setStroke(dp(1), mintSoft)
        }
        val pressedBackground = rounded(mintColor, 18)
        background = StateListDrawable().apply {
            addState(intArrayOf(android.R.attr.state_pressed), pressedBackground)
            addState(intArrayOf(), normalBackground)
        }
        setTextColor(ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_pressed),
                intArrayOf()
            ),
            intArrayOf(pressedTextColor, textColor)
        ))
        minHeight = 0
        minimumHeight = 0
        minWidth = 0
        minimumWidth = 0
        setPadding(dp(8), 0, dp(8), 0)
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