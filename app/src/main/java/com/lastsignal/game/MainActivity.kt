package com.lastsignal.game

import android.app.Activity
import android.app.AlertDialog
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
    private lateinit var objective: TextView
    private lateinit var reportButton: Button
    private lateinit var installButton: Button
    private lateinit var transmitButton: Button
    private var stage = 0
    private var reported = false
    private var deviceFound = false
    private var ending = false
    private val earthYears = intArrayOf(2, 7, 18, 45, 90, 140, 260, 410, 700, 1100, 1800, 2500)
    private val deviceNames = arrayOf("ANCHOR", "SENTINEL", "CALDERA", "LITHOS", "AEGIS", "HORIZON",
        "QUIETUS", "OBLIVION", "GENESIS", "EPOCH", "PARALLAX", "LAST LIGHT")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
        game = PlanetView(this)
        val root = FrameLayout(this)
        root.addView(game)
        val hud = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 12, 18, 12)
            setBackgroundColor(0xB008121D.toInt())
        }
        status = TextView(this).apply {
            setTextColor(0xFF8BE9FF.toInt()); textSize = 15f; text = "LAST SIGNAL  •  VULCAN-9"
        }
        objective = TextView(this).apply {
            setTextColor(Color.WHITE); textSize = 13f
            text = "MISSION: Locate the first unstable volcanic region."
        }
        hud.addView(status); hud.addView(objective)
        root.addView(hud, FrameLayout.LayoutParams(-1, -2, Gravity.TOP))
        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER
            setPadding(6, 6, 6, 6); setBackgroundColor(0xCC030A12.toInt())
        }
        fun makeButton(label: String, action: () -> Unit): Button = Button(this).apply {
            text = label; textSize = 11f; isAllCaps = false; setTextColor(Color.WHITE)
            setOnClickListener { action() }
        }
        controls.addView(makeButton("◀\nMOVE", { game.move(-0.65f) }), LinearLayout.LayoutParams(0, 62, 0.8f))
        controls.addView(makeButton("MOVE\n▶", { game.move(0.65f) }), LinearLayout.LayoutParams(0, 62, 0.8f))
        reportButton = makeButton("SCAN +\nREPORT", { report() })
        controls.addView(reportButton, LinearLayout.LayoutParams(0, 62, 1.15f))
        installButton = makeButton("FIND OLD\nDEVICE", { install() })
        controls.addView(installButton, LinearLayout.LayoutParams(0, 62, 1.15f))
        transmitButton = makeButton("FINAL\nREPORT", { finalReport() })
        controls.addView(transmitButton, LinearLayout.LayoutParams(0, 62, 1.15f))
        root.addView(controls, FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM))
        setContentView(root)
        refresh()
        AlertDialog.Builder(this).setTitle("LAST SIGNAL")
            .setMessage("VULCAN-9\n\nEarth has detected another unstable planet. You are the only field operator available. Your life-support system will keep you alive while you work.\n\nScan volcanic activity, report it to Earth, then locate and replace the previous suppression device. Earth will send a new generation after every successful report.\n\nA day here may mean decades back home.")
            .setCancelable(false).setPositiveButton("BEGIN MISSION") { _, _ -> }.show()
    }

    private fun report() {
        if (ending || stage >= 12 || reported) return
        reported = true; deviceFound = false
        game.setStage(stage, 0)
        val years = earthYears[stage]
        objective.text = "REPORT SENT. Earth has begun manufacturing ${deviceNames[stage]}-class hardware."
        refresh()
        AlertDialog.Builder(this).setTitle("FIELD REPORT TRANSMITTED")
            .setMessage("Volcanic activity recorded. Your report reached Earth.\n\nWhile you spent a few days in the field, approximately $years years passed on Earth. A new device generation is on its way.\n\nNow find the previous implant and replace it.")
            .setPositiveButton("CONTINUE") { _, _ -> }.show()
    }

    private fun install() {
        if (ending || !reported || stage >= 12) return
        if (!deviceFound) {
            deviceFound = true
            objective.text = "OLD DEVICE LOCATED. Prepare the replacement."
            installButton.text = "IMPLANT NEW\nDEVICE"
            AlertDialog.Builder(this).setTitle("OLD DEVICE LOCATED")
                .setMessage("Your scanner has found the previous generation buried near the volcanic ridge. Its stabilizer is failing. You recover it and prepare the new unit.")
                .setPositiveButton("INSTALL") { _, _ -> install() }.show()
            return
        }
        stage++; reported = false; deviceFound = false
        game.setStage(stage, 1)
        if (stage < 12) {
            objective.text = "DEVICE ${stage + 1}/12: ${deviceNames[stage]} generation ready. Find the next active region."
            AlertDialog.Builder(this).setTitle("DEVICE $stage/12 INSTALLED")
                .setMessage("${deviceNames[stage - 1]} is online. The volcanic field weakens, but new activity has appeared elsewhere.\n\nEarth has changed. Its cities, languages and generations are different now. Your mission continues.")
                .setPositiveButton("CONTINUE") { _, _ -> }.show()
        } else {
            objective.text = "ALL TWELVE DEVICES INSTALLED. VOLCANIC ACTIVITY: ZERO."
            AlertDialog.Builder(this).setTitle("THE PLANET IS QUIET")
                .setMessage("The twelfth device is online. Every volcano has gone silent. For the first time in recorded history, VULCAN-9 is stable.\n\nYou prepare the final transmission to Earth.")
                .setPositiveButton("TRANSMIT FINAL REPORT") { _, _ -> finalReport() }.show()
        }
        refresh()
    }

    private fun finalReport() {
        if (stage < 12 || ending) return
        ending = true; game.triggerEnding()
        status.text = "SIGNAL LOST  •  CRITICAL CORE FAILURE"
        objective.text = "NO RESPONSE FROM EARTH."
        reportButton.isEnabled = false; installButton.isEnabled = false; transmitButton.isEnabled = false
        AlertDialog.Builder(this).setTitle("LAST SIGNAL")
            .setMessage("The twelfth implant flickers.\n\nA sharp crackle cuts through your radio. Sparks burst from the device. The core overloads.\n\nThe ground splits open beneath you as the planet erupts in one final, impossible explosion. Your life-support system fails.\n\nYour final report never reaches Earth.\n\n                         THE END")
            .setCancelable(false).setPositiveButton("END") { _, _ -> }.show()
    }

    private fun refresh() {
        val earth = if (stage == 0) 0 else earthYears[(stage - 1).coerceIn(0, 11)]
        val localDay = stage * 3 + 1
        status.text = if (stage < 12) "VULCAN-9  •  DEVICE ${stage + 1}/12  •  EARTH: +$earth YEARS  •  DAY $localDay"
            else "ALL 12 DEVICES ACTIVE  •  ERUPTIONS: 0  •  FINAL TRANSMISSION"
        reportButton.isEnabled = stage < 12 && !reported
        installButton.isEnabled = stage < 12 && reported
        installButton.text = when {
            !reported -> "AWAIT\nREPORT"
            !deviceFound -> "FIND OLD\nDEVICE"
            else -> "IMPLANT NEW\nDEVICE"
        }
        transmitButton.isEnabled = stage == 12 && !ending
        transmitButton.text = if (stage == 12) "TRANSMIT\nFINAL REPORT" else "LOCKED"
    }

    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); game.onResume() }
}
