package com.example.waterreminderapp

import android.app.AlertDialog
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView

class EditEntryActivity : AppCompatActivity() {

    private val waterIntakeViewModel: WaterIntakeViewModel by viewModels {
        WaterIntakeViewModelFactory((application as WaterReminderApplication).repository)
    }

    private lateinit var editEntryAdapter: EditEntryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_entry)

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewEntries)
        editEntryAdapter = EditEntryAdapter(
            onEditClicked = { waterIntake -> showEditDialog(waterIntake) },
            onDeleteClicked = { waterIntake -> showDeleteDialog(waterIntake) }
        )
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = editEntryAdapter

        waterIntakeViewModel.getTodayIntake().observe(this, Observer {
            it?.let { editEntryAdapter.submitList(it) }
        })

        setupNavigation()
    }

    private fun showEditDialog(waterIntake: WaterIntake) {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_custom_entry) // Re-using the custom entry dialog
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val etAmount = dialog.findViewById<EditText>(R.id.etAmount)
        etAmount.setText(waterIntake.amount.toString())

        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialog.findViewById<Button>(R.id.btnSave)

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSave.setOnClickListener {
            val newAmount = etAmount.text.toString().toIntOrNull()
            if (newAmount != null) {
                val updatedIntake = waterIntake.copy(amount = newAmount)
                waterIntakeViewModel.update(updatedIntake)
                dialog.dismiss()
            } else {
                // Optional: Show an error if the input is not a valid number
            }
        }

        dialog.show()
    }

    private fun showDeleteDialog(waterIntake: WaterIntake) {
        AlertDialog.Builder(this)
            .setTitle("Delete Entry")
            .setMessage("Are you sure you want to delete this entry?")
            .setPositiveButton("Delete") { _, _ ->
                waterIntakeViewModel.delete(waterIntake)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun setupNavigation() {
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_edit

        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    val intent = Intent(this, MainActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    true
                }
                R.id.nav_edit -> true // Already here
                R.id.nav_add -> {
                    startActivity(Intent(this, AddEntryActivity::class.java))
                    true
                }
                R.id.nav_history -> {
                    startActivity(Intent(this, HistoryActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }
}