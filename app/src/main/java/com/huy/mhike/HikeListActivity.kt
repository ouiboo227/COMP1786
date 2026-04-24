package com.huy.mhike

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HikeListActivity : AppCompatActivity() {

    private lateinit var adapter: HikeAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hike_list)
        supportActionBar?.title = "All Hikes"

        val recycler = findViewById<RecyclerView>(R.id.recyclerHikes)
        adapter = HikeAdapter(mutableListOf()) { hike ->
            val intent = Intent(this, HikeDetailActivity::class.java)
            intent.putExtra("hikeId", hike.id)
            startActivity(intent)
        }
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val hikes = DatabaseHelper(this).getAllHikes()
        adapter.updateData(hikes)
        val empty = findViewById<TextView>(R.id.tvEmpty)
        empty.visibility = if (hikes.isEmpty()) View.VISIBLE else View.GONE
    }
}