package com.huy.mhike

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Activity to display the details of a specific hike.
 * Allows users to view hike information, edit it, delete it, or manage observations.
 */
class HikeDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var hikeId: Int = -1
    private var hike: Hike? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_hike_detail)

        // Handle window insets for edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        dbHelper = DatabaseHelper(this)

        // Initialize Views
        val tvHikeName: TextView = findViewById(R.id.tvHikeName)
        val tvLocation: TextView = findViewById(R.id.tvLocation)
        val tvDate: TextView = findViewById(R.id.tvDate)
        val tvParking: TextView = findViewById(R.id.tvParking)
        val tvLength: TextView = findViewById(R.id.tvLength)
        val tvDifficulty: TextView = findViewById(R.id.tvDifficulty)
        val tvDescription: TextView = findViewById(R.id.tvDescription)
        val tvDuration: TextView = findViewById(R.id.tvDuration)
        val tvTrailType: TextView = findViewById(R.id.tvTrailType)
        val btnObservations: Button = findViewById(R.id.btnObservations)
        val btnEdit: Button = findViewById(R.id.btnEdit)
        val btnDelete: Button = findViewById(R.id.btnDelete)

        // Load hike by ID passed via intent
        hikeId = intent.getIntExtra("hikeId", -1)
        hike = dbHelper.getHikeById(hikeId)

        // Populate views with hike data
        hike?.let {
            tvHikeName.text = it.name
            tvLocation.text = "Location: ${it.location}"
            tvDate.text = "Date: ${it.date}"
            tvParking.text = "Parking: ${it.parking}"
            tvLength.text = "Length: ${it.length} km"
            tvDifficulty.text = "Difficulty: ${it.difficulty}"
            tvDescription.text = "Description: ${it.description.ifEmpty { "N/A" }}"
            tvDuration.text = "Duration: ${it.estimatedDuration.ifEmpty { "N/A" }}"
            tvTrailType.text = "Trail Type: ${it.trailType.ifEmpty { "N/A" }}"
        }

        // Delete button logic
        btnDelete.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete Hike")
                .setMessage("Delete this hike and all its observations?")
                .setPositiveButton("Delete") { _, _ ->
                    dbHelper.deleteHike(hikeId)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Edit button logic
        btnEdit.setOnClickListener {
            val intent = Intent(this, AddHikeActivity::class.java)
            intent.putExtra("hike", hike as java.io.Serializable)
            startActivity(intent)
        }

        // Observations button logic
        btnObservations.setOnClickListener {
            val intent = Intent(this, ObservationListActivity::class.java)
            intent.putExtra("hikeId", hikeId)
            intent.putExtra("hikeName", hike?.name)
            startActivity(intent)
        }
    }
}
