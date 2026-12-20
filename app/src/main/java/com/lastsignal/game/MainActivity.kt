package com.lastsignal.game

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var game: PlanetView
    private lateinit var status: TextView
    private lateinit var reportButton: Button
    private lateinit var installButton: Button
    private lateinit var transmitButton: Button
    private var stage = 0
    private var reported = false
    private var deviceFound = false
    private var ending = false
    private val earthYears = intArrayOf(2, 7, 18,  forty(), 90, 140, 260, 410, 700, 1100, 1800, 2500)

    private fun forty() = 45

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        game = PlanetView(this)
        val root = FrameLayout(this)
        root.addView(game)
        status = TextView(this).apply {
            setTextColor(Color.WHITE); textSize = 15f; setPadding(18, 12, 18, 12)
            setBackgroundColor(0x9908121D.toInt())
            text = "PLANET VULCAN-9  •  FIELD REPORT 01"
        }
        val top = FrameLayout(this)
        top.addView(status, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        root.addView(top, FrameLayout.LayoutParams(-1, -1))

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER; setPadding(8, 8, 8, 8)
            setBackgroundColor(0x88030A12.toInt())
        }
        fun makeButton(label: String, action: () -> Unit): Button {
            return Button(this).apply {
                text = label; textSize = 12f; isAllCaps = false
                setOnClickListener { action() }
            }
        }
        controls.addView(makeButton("◀ MOVE", { game.move(-0.45f) }), LinearLayout.LayoutParams(0, 58, 1f))
        controls.addView(makeButton("MOVE ▶", { game.move(0.45f) }), LinearLayout.LayoutParams(0, 58, 1f))
        reportButton = makeButton("SCAN + REPORT", { report() })
        controls.addView(reportButton, LinearLayout.LayoutParams(0, 58, 1.3f))
        installButton = makeButton("FIND / INSTALL", { install() })
        controls.addView(installButton, LinearLayout.LayoutParams(0, 58, 1.3f))
        transmitButton = makeButton("FINAL REPORT", { finalReport() })
        controls.addView(transmitButton, LinearLayout.LayoutParams(0, 58, 1.2f))
        val bottom = FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM)
        root.addView(controls, bottom)
        setContentView(root)
        refresh()
    }

    private fun report() {
        if (ending || stage >= 12 || reported) return
        reported = true
        deviceFound = false
        game.setStage(stage, 0)
        refresh()
    }

    private fun install() {
        if (ending || !reported || stage >= 12) return
        if (!deviceFound) {
            deviceFound = true
            refresh()
            return
        }
        stage++
        reported = false
        deviceFound = false
        game.setStage(stage, 1)
        refresh()
    }

    private fun finalReport() {
        if (stage < 12 || ending) return
        ending = true
        game.triggerEnding()
        status.text = "SIGNAL LOST  •  CRITICAL CORE FAILURE"
        reportButton.isEnabled = false
        installButton.isEnabled = false
        transmitButton.isEnabled = false
    }

    private fun refresh() {
        val earth = if (stage == 0) 0 else earthYears[(stage - 1).coerceIn(0, 11)]
        val local = if (stage == 0) "MISSION DAY 1" else "MISSION DAY ${stage * 3 + 1}"
        status.text = if (stage < 12) {
            "VULCAN-9  •  DEVICE ${stage + 1}/12  •  EARTH: +${earth} YEARS  •  $local"
        } else {
            "ALL 12 DEVICES ACTIVE  •  ERUPTIONS: 0  •  FINAL TRANSMISSION READY"
        }
        reportButton.isEnabled = stage < 12 && !reported
        installButton.isEnabled = stage < 12 && reported
        installButton.text = when {
            !reported -> "AWAIT REPORT"
            !deviceFound -> "FIND OLD DEVICE"
            else -> "IMPLANT NEW DEVICE"
        }
        transmitButton.isEnabled = stage == 12
        transmitButton.text = if (stage == 12) "TRANSMIT FINAL REPORT" else "LOCKED"
    }

    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); game.onResume() }
}
