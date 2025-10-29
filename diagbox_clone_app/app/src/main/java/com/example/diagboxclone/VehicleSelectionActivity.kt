package com.example.diagboxclone

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.diagboxclone.data.DataManager
import com.example.diagboxclone.data.model.Vehicle

class VehicleSelectionActivity : AppCompatActivity() {
    
    private lateinit var dataManager: DataManager
    private lateinit var makeSpinner: Spinner
    private lateinit var modelSpinner: Spinner
    private lateinit var yearSpinner: Spinner
    private lateinit var connectButton: Button
    private lateinit var statusTextView: TextView
    
    private val makes = listOf("Peugeot", "Citroen", "DS")
    private val models = mapOf(
        "Peugeot" to listOf("208", "307", "308", "3008", "5008", "508", "Partner"),
        "Citroen" to listOf("C3", "C4", "C5", "C6", "Berlingo", "Jumpy"),
        "DS" to listOf("3", "4", "5", "7 Crossback")
    )
    private val years = (2000..2025).toList()
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_vehicle_selection)
        
        initializeComponents()
        setupUI()
    }
    
    private fun initializeComponents() {
        dataManager = DataManager(this)
        makeSpinner = findViewById(R.id.make_spinner)
        modelSpinner = findViewById(R.id.model_spinner)
        yearSpinner = findViewById(R.id.year_spinner)
        connectButton = findViewById(R.id.connect_button)
        statusTextView = findViewById(R.id.status_text_view)
    }
    
    private fun setupUI() {
        // Setup make spinner
        val makeAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, makes)
        makeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        makeSpinner.adapter = makeAdapter
        
        // Setup model spinner
        makeSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                val selectedMake = makes[position]
                val modelList = models[selectedMake] ?: emptyList()
                val modelAdapter = ArrayAdapter(this@VehicleSelectionActivity, android.R.layout.simple_spinner_item, modelList)
                modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
                modelSpinner.adapter = modelAdapter
            }
            
            override fun onNothingSelected(parent: AdapterView<*>) {}
        }
        
        // Setup year spinner
        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years.map { it.toString() })
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        yearSpinner.adapter = yearAdapter
        
        // Setup connect button
        connectButton.setOnClickListener {
            val selectedMake = makeSpinner.selectedItem.toString()
            val selectedModel = modelSpinner.selectedItem.toString()
            val selectedYear = yearSpinner.selectedItem.toString().toInt()
            
            // For demo purposes, we'll just go to the main activity
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("selected_make", selectedMake)
            intent.putExtra("selected_model", selectedModel)
            intent.putExtra("selected_year", selectedYear)
            startActivity(intent)
        }
    }
}