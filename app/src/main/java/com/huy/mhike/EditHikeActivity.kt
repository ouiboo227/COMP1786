package com.huy.mhike

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class EditHikeActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private var hikeId: Int = -1

    private lateinit var etName: EditText
    private lateinit var etLocation: EditText
    private lateinit var btnPickDate: Button
    private lateinit var rgParking: RadioGroup
    private lateinit var etLength: EditText
    private lateinit var spinnerDifficulty: Spinner
    private lateinit var etDescription: EditText
    private lateinit var etDuration: EditText
    private lateinit var spinnerTrailType: Spinner
    private lateinit var btnUpdate: Button

    private var selectedDate: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_hike)

        dbHelper = DatabaseHelper(this)
        hikeId = intent.getIntExtra("hikeId", -1)

        // Initialize Views
        etName = findViewById(R.id.etEditName)
        etLocation = findViewById(R.id.etEditLocation)
        btnPickDate = findViewById(R.id.btnEditPickDate)
        rgParking = findViewById(R.id.rgEditParking)
        etLength = findViewById(R.id.etEditLength)
        spinnerDifficulty = findViewById(R.id.spinnerEditDifficulty)
        etDescription = findViewById(R.id.etEditDescription)
        etDuration = findViewById(R.id.etEditDuration)
        spinnerTrailType = findViewById(R.id.spinnerEditTrailType)
        btnUpdate = findViewById(R.id.btnUpdate)

        // Setup Spinners (Difficulty & Trail Type)
        val difficulties = arrayOf("Easy", "Medium", "Hard")
        spinnerDifficulty.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, difficulties)
        
        val trailTypes = arrayOf("Loop", "Out and Back", "Point to Point")
        spinnerTrailType.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, trailTypes)

        // Load existing hike data
        val hike = dbHelper.getHikeById(hikeId)
        hike?.let {
            etName.setText(it.name)
            etLocation.setText(it.location)
            selectedDate = it.date
            btnPickDate.text = selectedDate
            if (it.parking == "Yes") rgParking.check(R.id.rbEditParkingYes) else rgParking.check(R.id.rbEditParkingNo)
            etLength.setText(it.length.toString())
            spinnerDifficulty.setSelection(difficulties.indexOf(it.difficulty))
            etDescription.setText(it.description)
            etDuration.setText(it.estimatedDuration)
            spinnerTrailType.setSelection(trailTypes.indexOf(it.trailType))
        }

        // Date Picker
        btnPickDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, day ->
                selectedDate = String.format("%02d/%02d/%04d", day, month + 1, year)
                btnPickDate.text = selectedDate
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        // Update Button
        btnUpdate.setOnClickListener {
            val updatedHike = Hike(
                id = hikeId,
                name = etName.text.toString(),
                location = etLocation.text.toString(),
                date = selectedDate,
                parking = if (rgParking.checkedRadioButtonId == R.id.rbEditParkingYes) "Yes" else "No",
                length = etLength.text.toString().toDoubleOrNull() ?: 0.0,
                difficulty = spinnerDifficulty.selectedItem.toString(),
                description = etDescription.text.toString(),
                estimatedDuration = etDuration.text.toString(),
                trailType = spinnerTrailType.selectedItem.toString()
            )

            if (updatedHike.name.isBlank() || updatedHike.location.isBlank()) {
                Toast.makeText(this, "Name and Location are required", Toast.LENGTH_SHORT).show()
            } else {
                dbHelper.updateHike(updatedHike)
                Toast.makeText(this, "Hike Updated Successfully", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}