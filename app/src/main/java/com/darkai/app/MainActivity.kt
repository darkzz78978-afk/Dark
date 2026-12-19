package com.darkai.app

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val expenses = mutableListOf<Pair<String, Double>>()
    private val rows = mutableListOf<String>()
    private var limit = 0.0

    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var summary: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        summary = findViewById(R.id.summary)
        val limitInput = findViewById<EditText>(R.id.limitInput)
        val limitBtn = findViewById<Button>(R.id.limitBtn)
        val category = findViewById<Spinner>(R.id.category)
        val amountInput = findViewById<EditText>(R.id.amountInput)
        val addBtn = findViewById<Button>(R.id.addBtn)
        val list = findViewById<ListView>(R.id.expenseList)

        category.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            listOf("Food", "Transport", "Bills", "Shopping", "Fun", "Other")
        )

        adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, rows)
        list.adapter = adapter

        load()
        refresh()

        limitBtn.setOnClickListener {
            val value = limitInput.text.toString().toDoubleOrNull()
            if (value == null || value < 0) {
                Toast.makeText(this, "Enter a valid limit", Toast.LENGTH_SHORT).show()
            } else {
                limit = value
                limitInput.text.clear()
                save()
                refresh()
            }
        }

        addBtn.setOnClickListener {
            val value = amountInput.text.toString().toDoubleOrNull()
            if (value == null || value <= 0) {
                Toast.makeText(this, "Enter a valid amount", Toast.LENGTH_SHORT).show()
            } else {
                expenses.add(Pair(category.selectedItem.toString(), value))
                amountInput.text.clear()
                save()
                refresh()
            }
        }

        list.setOnItemLongClickListener { _, _, position, _ ->
            expenses.removeAt(position)
            save()
            refresh()
            true
        }
    }

    private fun refresh() {
        rows.clear()
        for (e in expenses) {
            rows.add(String.format(Locale.US, "%s  -  %.2f", e.first, e.second))
        }
        adapter.notifyDataSetChanged()

        val spent = expenses.sumOf { it.second }
        val left = limit - spent
        summary.text = String.format(
            Locale.US,
            "Limit: %.2f\nSpent: %.2f\nLeft: %.2f%s",
            limit, spent, left,
            if (limit > 0 && left < 0) "  (over budget!)" else ""
        )
    }

    private fun save() {
        val arr = JSONArray()
        for (e in expenses) {
            arr.put(JSONObject().put("c", e.first).put("a", e.second))
        }
        getSharedPreferences("budget", Context.MODE_PRIVATE).edit()
            .putString("limit", limit.toString())
            .putString("expenses", arr.toString())
            .apply()
    }

    private fun load() {
        val prefs = getSharedPreferences("budget", Context.MODE_PRIVATE)
        limit = prefs.getString("limit", "0")?.toDoubleOrNull() ?: 0.0
        val arr = JSONArray(prefs.getString("expenses", "[]"))
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            expenses.add(Pair(o.getString("c"), o.getDouble("a")))
        }
    }
}
