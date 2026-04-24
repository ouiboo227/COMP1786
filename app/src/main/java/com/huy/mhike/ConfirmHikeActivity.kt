package com.huy.mhike

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class ConfirmHikeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_confirm_hike)
        supportActionBar?.title = "Confirm Hike"

        val hike = intent.getSerializableExtra("hike") as Hike
        val isEditing = intent.getBooleanExtra("isEditing", false)

        findViewById<TextView>(R.id.tvConfirmDetails).text = """
            📍 Name:        ${hike.name}
            🗺 Location:    ${hike.location}
            📅 Date:        ${hike.date}
            🅿 Parking:     ${hike.parking}
            📏 Length:      ${hike.length} km
            ⛰ Difficulty:  ${hike.difficulty}
            ⏱ Duration:    ${hike.estimatedDuration.ifEmpty { "Not specified" }}
            🥾 Trail Type:  ${hike.trailType}
            📝 Description: ${hike.description.ifEmpty { "None" }}
        """.trimIndent()

        findViewById<Button>(R.id.btnConfirm).setOnClickListener {
            val db = DatabaseHelper(this)
            if (isEditing) {
                db.updateHike(hike)
                Toast.makeText(this, "Hike updated!", Toast.LENGTH_SHORT).show()
            } else {
                db.insertHike(hike)
                Toast.makeText(this, "Hike saved!", Toast.LENGTH_SHORT).show()
            }
            val intent = Intent(this, HikeListActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        findViewById<Button>(R.id.btnGoBack).setOnClickListener {
            finish() // Goes back to AddHikeActivity
        }
    }
}