package com.example.waterreminderapp

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.GridLayout
import android.widget.LinearLayout
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.bottomnavigation.BottomNavigationView
import java.text.SimpleDateFormat
import java.util.*

class AddEntryActivity : AppCompatActivity() {

    private val waterIntakeViewModel: WaterIntakeViewModel by viewModels {
        WaterIntakeViewModelFactory((application as WaterReminderApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_entry)

        setupCustomButton()
        setupQuickAddButtons()
        setupNavigation()
    }

    private fun setupCustomButton() {
        val btnCustom = findViewById<LinearLayout>(R.id.btnCustom)
        btnCustom.setOnClickListener {
            showCustomEntryDialog()
        }
    }

    private fun setupQuickAddButtons() {
        findViewById<LinearLayout>(R.id.btnAdd100ml).setOnClickListener { saveWaterIntake(100) }
        findViewById<LinearLayout>(R.id.btnAdd200ml).setOnClickListener { saveWaterIntake(200) }
        findViewById<LinearLayout>(R.id.btnAdd300ml).setOnClickListener { saveWaterIntake(300) }
        findViewById<LinearLayout>(R.id.btnAdd400ml).setOnClickListener { saveWaterIntake(400) }
        findViewById<LinearLayout>(R.id.btnAdd500ml).setOnClickListener { saveWaterIntake(500) }
    }

    private fun setupNavigation() {
        val bottomNavigation = findViewById<BottomNavigationView>(R.id.bottomNavigation)
        bottomNavigation.selectedItemId = R.id.nav_add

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
                R.id.nav_history -> {
                    startActivity(Intent(this, HistoryActivity::class.java))
                    true
                }
                R.id.nav_add -> true
                else -> false
            }
        }
    }

    private fun showCustomEntryDialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_custom_entry)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        val btnCancel = dialog.findViewById<Button>(R.id.btnCancel)
        val btnSave = dialog.findViewById<Button>(R.id.btnSave)
        val etAmount = dialog.findViewById<EditText>(R.id.etAmount)

        btnCancel.setOnClickListener {
            dialog.dismiss()
        }

        btnSave.setOnClickListener {
            val amount = etAmount.text.toString().toIntOrNull() ?: 0
            saveWaterIntake(amount)
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun saveWaterIntake(amount: Int) {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val currentDate = sdf.format(Date())
        val waterIntake = WaterIntake(amount = amount, date = currentDate)
        waterIntakeViewModel.insert(waterIntake)
        showSuccessDialog()
    }

    private fun showSuccessDialog() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_entry_added)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()

        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (dialog.isShowing) {
                dialog.dismiss()
            }
            navigateToHome()
        }, 2000)
    }

    private fun navigateToHome() {
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
    }
}