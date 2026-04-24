package com.huy.mhike

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ObservationListActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ObservationAdapter
    private var hikeId: Int = -1
    private var hikeName: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_observation_list)

        dbHelper = DatabaseHelper(this)
        hikeId = intent.getIntExtra("hikeId", -1)
        hikeName = intent.getStringExtra("hikeName")

        findViewById<TextView>(R.id.tvHikeTitle).text = "Observations for $hikeName"

        val rv = findViewById<RecyclerView>(R.id.rvObservations)
        adapter = ObservationAdapter(mutableListOf(), 
            onEdit = { obs ->
                val intent = Intent(this, AddObservationActivity::class.java)
                intent.putExtra("hikeId", hikeId)
                intent.putExtra("observationId", obs.id)
                intent.putExtra("observationText", obs.observation)
                intent.putExtra("observationTime", obs.time)
                intent.putExtra("observationComments", obs.comments)
                startActivity(intent)
            },
            onDelete = { obs ->
                AlertDialog.Builder(this)
                    .setTitle("Delete Observation")
                    .setMessage("Are you sure you want to delete this observation?")
                    .setPositiveButton("Delete") { _, _ ->
                        dbHelper.deleteObservation(obs.id)
                        loadObservations()
                    }
                    .setNegativeButton("Cancel", null)
                    .show()
            }
        )
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        findViewById<Button>(R.id.btnAddObs).setOnClickListener {
            val intent = Intent(this, AddObservationActivity::class.java)
            intent.putExtra("hikeId", hikeId)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        loadObservations()
    }

    private fun loadObservations() {
        val obsList = dbHelper.getObservationsForHike(hikeId)
        adapter.updateData(obsList)
        findViewById<TextView>(R.id.tvEmptyObs).visibility = 
            if (obsList.isEmpty()) View.VISIBLE else View.GONE
    }
}