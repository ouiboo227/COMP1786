package com.huy.mhike

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        findViewById<Button>(R.id.btnAddHike).setOnClickListener {
            startActivity(Intent(this, AddHikeActivity::class.java))
        }
        findViewById<Button>(R.id.btnViewHikes).setOnClickListener {
            startActivity(Intent(this, HikeListActivity::class.java))
        }
        findViewById<Button>(R.id.btnSearch).setOnClickListener {
            startActivity(Intent(this, SearchActivity::class.java))
        }
        findViewById<Button>(R.id.btnHybrid).setOnClickListener {
            startActivity(Intent(this, HybridAddHikeActivity::class.java))
        }
        findViewById<Button>(R.id.btnReset).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Reset Database")
                .setMessage("This will delete ALL hikes and observations. Are you sure?")
                .setPositiveButton("Delete All") { _, _ ->
                    DatabaseHelper(this).resetDatabase()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}