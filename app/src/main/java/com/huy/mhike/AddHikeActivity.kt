package com.huy.mhike

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.Calendar

class AddHikeActivity : AppCompatActivity() {

    private var selectedDate = ""
    private var editingHike: Hike? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_hike)
        supportActionBar?.title = "Add New Hike"

        // Check if we're editing an existing hike
        editingHike = intent.getSerializableExtra("hike") as? Hike

        // Set up difficulty spinner
        val difficulties = arrayOf("Easy", "Moderate", "Hard", "Expert")
        findViewById<Spinner>(R.id.spinnerDifficulty).adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, difficulties)

        // Set up trail type spinner
        val trailTypes = arrayOf("Select type", "Loop", "Out and Back", "Point to Point", "Figure Eight")
        findViewById<Spinner>(R.id.spinnerTrailType).adapter =
            ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, trailTypes)

        // Pre-fill if editing
        editingHike?.let { hike ->
            findViewById<EditText>(R.id.etName).setText(hike.name)
            findViewById<EditText>(R.id.etLocation).setText(hike.location)
            selectedDate = hike.date
            findViewById<Button>(R.id.btnPickDate).text = hike.date
            if (hike.parking == "Yes")
                findViewById<RadioButton>(R.id.rbParkingYes).isChecked = true
            else
                findViewById<RadioButton>(R.id.rbParkingNo).isChecked = true
            findViewById<EditText>(R.id.etLength).setText(hike.length.toString())
            findViewById<EditText>(R.id.etDescription).setText(hike.description)
            findViewById<EditText>(R.id.etDuration).setText(hike.estimatedDuration)
        }

        // Date picker
        findViewById<Button>(R.id.btnPickDate).setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                selectedDate = "$d/${m + 1}/$y"
                findViewById<Button>(R.id.btnPickDate).text = selectedDate
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Submit button
        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            if (validateForm()) {
                val hike = buildHike()
                val intent = Intent(this, ConfirmHikeActivity::class.java)
                intent.putExtra("hike", hike as java.io.Serializable)
                intent.putExtra("isEditing", editingHike != null)
                startActivity(intent)
            }
        }
    }

    private fun validateForm(): Boolean {
        val name = findViewById<EditText>(R.id.etName).text.toString().trim()
        val location = findViewById<EditText>(R.id.etLocation).text.toString().trim()
        val length = findViewById<EditText>(R.id.etLength).text.toString().trim()
        val parkingSelected = findViewById<RadioGroup>(R.id.rgParking).checkedRadioButtonId != -1

        if (name.isEmpty()) { showError("Name is required"); return false }
        if (location.isEmpty()) { showError("Location is required"); return false }
        if (selectedDate.isEmpty()) { showError("Please select a date"); return false }
        if (!parkingSelected) { showError("Please select parking option"); return false }
        if (length.isEmpty()) { showError("Length is required"); return false }
        if (length.toDoubleOrNull() == null) { showError("Length must be a number"); return false }
        return true
    }

    private fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun buildHike(): Hike {
        val parking = if (findViewById<RadioButton>(R.id.rbParkingYes).isChecked) "Yes" else "No"
        val difficulty = findViewById<Spinner>(R.id.spinnerDifficulty).selectedItem.toString()
        val trailType = findViewById<Spinner>(R.id.spinnerTrailType).selectedItem.toString()
        return Hike(
            id = editingHike?.id ?: 0,
            name = findViewById<EditText>(R.id.etName).text.toString().trim(),
            location = findViewById<EditText>(R.id.etLocation).text.toString().trim(),
            date = selectedDate,
            parking = parking,
            length = findViewById<EditText>(R.id.etLength).text.toString().toDouble(),
            difficulty = difficulty,
            description = findViewById<EditText>(R.id.etDescription).text.toString().trim(),
            estimatedDuration = findViewById<EditText>(R.id.etDuration).text.toString().trim(),
            trailType = trailType
        )
    }
}