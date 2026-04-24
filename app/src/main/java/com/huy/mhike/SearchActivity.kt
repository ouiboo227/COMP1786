package com.huy.mhike

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar

class SearchActivity : AppCompatActivity() {

    private lateinit var etSearchName: EditText
    private lateinit var etSearchLocation: EditText
    private lateinit var etSearchLength: EditText
    private lateinit var etSearchDate: EditText
    private lateinit var btnSearch: Button
    private lateinit var rvSearchResults: RecyclerView
    private lateinit var adapter: HikeAdapter
    private val searchResults = mutableListOf<Hike>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        etSearchName = findViewById(R.id.etSearchName)
        etSearchLocation = findViewById(R.id.etSearchLocation)
        etSearchLength = findViewById(R.id.etSearchLength)
        etSearchDate = findViewById(R.id.etSearchDate)
        btnSearch = findViewById(R.id.btnSearch)
        rvSearchResults = findViewById(R.id.rvSearchResults)

        // Setup RecyclerView
        adapter = HikeAdapter(searchResults) { hike ->
            val intent = Intent(this, HikeDetailActivity::class.java)
            intent.putExtra("hikeId", hike.id)
            startActivity(intent)
        }
        rvSearchResults.layoutManager = LinearLayoutManager(this)
        rvSearchResults.adapter = adapter

        // Date Picker for search
        etSearchDate.setOnClickListener {
            val calendar = Calendar.getInstance()
            DatePickerDialog(this, { _, year, month, dayOfMonth ->
                val selectedDate = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year)
                etSearchDate.setText(selectedDate)
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
        }

        btnSearch.setOnClickListener {
            val results = DatabaseHelper(this).searchHikes(
                name = etSearchName.text.toString(),
                location = etSearchLocation.text.toString(),
                length = etSearchLength.text.toString(),
                date = etSearchDate.text.toString()
            )
            adapter.updateData(results)
        }
    }
}
