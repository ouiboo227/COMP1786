package com.huy.mhike

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Activity for adding a new observation to a specific hike.
 *
 * This activity allows users to enter observation details, including the description,
 * the time of the observation (defaults to current time), and optional comments.
 * The data is saved to the local SQLite database.
 */
class AddObservationActivity : AppCompatActivity() {

    private lateinit var etObservation: EditText
    private lateinit var etTime: EditText
    private lateinit var etComments: EditText
    private lateinit var btnSave: Button
    private var hikeId: Int = -1
    private var observationId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_observation)

        dbHelper = DatabaseHelper(this)
        hikeId = intent.getIntExtra("hikeId", -1)
        observationId = intent.getIntExtra("observationId", -1)

        etObservation = findViewById(R.id.etObservation)
        etTime = findViewById(R.id.etTime)
        etComments = findViewById(R.id.etComments)
        btnSave = findViewById(R.id.btnSave)

        if (observationId != -1) {
            etObservation.setText(intent.getStringExtra("observationText"))
            etTime.setText(intent.getStringExtra("observationTime"))
            etComments.setText(intent.getStringExtra("observationComments"))
            btnSave.text = "Update Observation"
        } else {
            val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            etTime.setText(now)
        }

        btnSave.setOnClickListener {
            val observationText = etObservation.text.toString()
            if (observationText.isBlank()) {
                etObservation.error = "Observation required"
                return@setOnClickListener
            }

            val obs = Observation(
                id = if (observationId != -1) observationId else 0,
                hikeId = hikeId,
                observation = observationText,
                time = etTime.text.toString(),
                comments = etComments.text.toString()
            )

            if (observationId != -1) {
                dbHelper.updateObservation(obs)
            } else {
                dbHelper.insertObservation(obs)
            }
            finish()
        }
    }

    private lateinit var dbHelper: DatabaseHelper
}
