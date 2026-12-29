package com.example.ozelimlec

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var previewView: CursorOverlayView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("CursorPrefs", MODE_PRIVATE)
        val root = ScrollView(this)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 48, 48, 48)
        }
        root.addView(layout)

        layout.addView(TextView(this).apply {
            text = "Özel İmleç Pro (e-Tab 20)"
            textSize = 24f
        })

        previewView = CursorOverlayView(this).apply {
            layoutParams = LinearLayout.LayoutParams(250, 250).apply {
                setMargins(0, 32, 0, 32)
            }
        }
        layout.addView(previewView)

        layout.addView(TextView(this).apply { text = "İmleç Şekli:" })
        val shapes = CursorOverlayView.CursorShape.values()
        val shapeSpinner = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, shapes.map { it.name })
            setSelection(shapes.indexOfFirst { it.name == prefs.getString("shape", "ARROW") }.coerceAtLeast(0))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p0: AdapterView<*>?, p1: android.view.View?, pos: Int, p3: Long) {
                    previewView.cursorShape = shapes[pos]
                    prefs.edit().putString("shape", shapes[pos].name).apply()
                    previewView.invalidate()
                }
                override fun onNothingSelected(p0: AdapterView<*>?) {}
            }
        }
        layout.addView(shapeSpinner)

        layout.addView(TextView(this).apply { text = "İmleç Rengi:" })
        val colorRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val colors = listOf(Color.CYAN, Color.RED, Color.GREEN, Color.YELLOW, Color.MAGENTA, Color.WHITE, Color.parseColor("#FF6600"))
        colors.forEach { c ->
            colorRow.addView(Button(this).apply {
                setBackgroundColor(c)
                layoutParams = LinearLayout.LayoutParams(100, 100).apply { setMargins(8, 8, 8, 8) }
                setOnClickListener {
                    previewView.cursorColor = c
                    previewView.glowColor = c
                    prefs.edit().putInt("color", c).apply()
                    previewView.invalidate()
                }
            })
        }
        layout.addView(colorRow)

        layout.addView(TextView(this).apply { text = "Boyut:" })
        layout.addView(SeekBar(this).apply {
            max = 150
            progress = prefs.getFloat("size", 64f).toInt()
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    val size = p.coerceAtLeast(24).toFloat()
                    previewView.cursorSize = size
                    prefs.edit().putFloat("size", size).apply()
                    previewView.invalidate()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })

        layout.addView(TextView(this).apply { text = "Saydamlık:" })
        layout.addView(SeekBar(this).apply {
            max = 255
            progress = prefs.getInt("alpha", 255)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    val a = p.coerceAtLeast(50)
                    previewView.cursorAlpha = a
                    prefs.edit().putInt("alpha", a).apply()
                    previewView.invalidate()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        })

        layout.addView(Switch(this).apply {
            text = "Neon Parlama (Glow) Efekti"
            isChecked = prefs.getBoolean("glow", true)
            setOnCheckedChangeListener { _, isChecked ->
                previewView.glowEnabled = isChecked
                prefs.edit().putBoolean("glow", isChecked).apply()
                previewView.invalidate()
            }
        })

        layout.addView(Button(this).apply {
            text = "1. Ekran Üstü İzni Ver"
            setOnClickListener {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                startActivity(intent)
            }
        })

        layout.addView(Button(this).apply {
            text = "2. Erişilebilirlik Servisini Aç"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        })

        setContentView(root)
    }
}
