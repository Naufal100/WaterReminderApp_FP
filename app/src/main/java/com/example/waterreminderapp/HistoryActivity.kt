package com.example.waterreminderapp

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class HistoryActivity : AppCompatActivity() {

    private val waterIntakeViewModel: WaterIntakeViewModel by viewModels {
        WaterIntakeViewModelFactory((application as WaterReminderApplication).repository)
    }

    private lateinit var historyAdapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewHistory)
        historyAdapter = HistoryAdapter()
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = historyAdapter

        waterIntakeViewModel.dailySummary.observe(this, Observer {
            it?.let { historyAdapter.submitList(it) }
        })

        setupNavigation()
    }

    private fun setupNavigation() {
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_history

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    true
                }
                R.id.nav_edit -> {
                    startActivity(Intent(this, EditEntryActivity::class.java))
                    true
                }
                R.id.nav_add -> {
                    startActivity(Intent(this, AddEntryActivity::class.java))
                    true
                }
                R.id.nav_history -> true // Already here
                else -> false
            }
        }
    }
}