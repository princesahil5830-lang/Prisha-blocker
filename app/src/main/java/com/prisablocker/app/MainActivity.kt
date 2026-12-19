package com.prisablocker.app

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {
    private val prefs by lazy {
        getSharedPreferences("prisa_focus", Context.MODE_PRIVATE)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        render()
    }

    private fun render() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(26, 34, 26, 24)
            setBackgroundColor(Color.rgb(13, 18, 29))
        }

        root.addView(TextView(this).apply {
            text = "PRISA BLOCKER"
            textSize = 27f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        })

        root.addView(Button(this).apply {
            text = "Enable app blocking permission"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })

        val radios = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        listOf(
            "15 minutes" to 15,
            "30 minutes" to 30,
            "1 hour" to 60,
            "2 hours" to 120
        ).forEach { (name, value) ->
            radios.addView(RadioButton(this).apply {
                text = name
                id = value
                setTextColor(Color.WHITE)
            })
        }

        val customRadio = RadioButton(this).apply {
            text = "Custom duration"
            id = 999
            setTextColor(Color.WHITE)
        }
        radios.addView(customRadio)
        root.addView(radios)

        val custom = EditText(this).apply {
            hint = "Custom minutes"
            inputType = InputType.TYPE_CLASS_NUMBER
            setTextColor(Color.WHITE)
        }
        root.addView(custom)

        root.addView(Button(this).apply {
            text = "START FOCUS"
            setOnClickListener {
                val minutes = if (radios.checkedRadioButtonId == 999) {
                    (custom.text.toString().toIntOrNull() ?: 30)
                        .coerceIn(1, 720)
                } else {
                    radios.checkedRadioButtonId.takeIf { it > 0 } ?: 30
                }

                prefs.edit()
                    .putBoolean("active", true)
                    .putLong(
                        "ends_at",
                        System.currentTimeMillis() + minutes * 60000L
                    )
                    .apply()

                Toast.makeText(
                    this@MainActivity,
                    "Focus started!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        root.addView(Button(this).apply {
            text = "END FOCUS"
            setOnClickListener {
                prefs.edit().putBoolean("active", false).apply()
                Toast.makeText(
                    this@MainActivity,
                    "Focus ended",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        setContentView(ScrollView(this).apply {
            addView(root)
        })
    }
}
