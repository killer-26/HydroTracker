package com.example.ui

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class DrinkLog(
    val id: String,
    val amountMl: Int,
    val timestamp: String
)

class WaterViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs: SharedPreferences = application.getSharedPreferences(
        "water_tracker_prefs",
        Context.MODE_PRIVATE
    )

    private val _currentIntake = MutableStateFlow(0)
    val currentIntake: StateFlow<Int> = _currentIntake.asStateFlow()

    private val _dailyGoal = MutableStateFlow(2000) // Default 2L as requested
    val dailyGoal: StateFlow<Int> = _dailyGoal.asStateFlow()

    private val _drinkLogs = MutableStateFlow<List<DrinkLog>>(emptyList())
    val drinkLogs: StateFlow<List<DrinkLog>> = _drinkLogs.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        _currentIntake.value = prefs.getInt("current_intake", 0)
        _dailyGoal.value = prefs.getInt("daily_goal", 2000)
        
        val logsJson = prefs.getString("drink_logs", "[]") ?: "[]"
        val loadedLogs = mutableListOf<DrinkLog>()
        try {
            val jsonArray = JSONArray(logsJson)
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                loadedLogs.add(
                    DrinkLog(
                        id = obj.getString("id"),
                        amountMl = obj.getInt("amountMl"),
                        timestamp = obj.getString("timestamp")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _drinkLogs.value = loadedLogs
    }

    private fun saveData() {
        val editor = prefs.edit()
        editor.putInt("current_intake", _currentIntake.value)
        editor.putInt("daily_goal", _dailyGoal.value)
        
        val jsonArray = JSONArray()
        _drinkLogs.value.forEach { log ->
            val obj = JSONObject().apply {
                put("id", log.id)
                put("amountMl", log.amountMl)
                put("timestamp", log.timestamp)
            }
            jsonArray.put(obj)
        }
        editor.putString("drink_logs", jsonArray.toString())
        editor.apply()
    }

    fun addWater(amountMl: Int) {
        val newIntake = _currentIntake.value + amountMl
        _currentIntake.value = newIntake
        
        val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
        val currentTime = sdf.format(Date())
        
        val newLog = DrinkLog(
            id = UUID.randomUUID().toString(),
            amountMl = amountMl,
            timestamp = currentTime
        )
        
        _drinkLogs.value = listOf(newLog) + _drinkLogs.value
        saveData()
    }

    fun resetIntake() {
        _currentIntake.value = 0
        _drinkLogs.value = emptyList()
        saveData()
    }

    fun updateGoal(newGoalMl: Int) {
        if (newGoalMl > 0) {
            _dailyGoal.value = newGoalMl
            saveData()
        }
    }

    fun deleteLog(log: DrinkLog) {
        val updatedLogs = _drinkLogs.value.filter { it.id != log.id }
        _drinkLogs.value = updatedLogs
        
        val newIntake = (currentIntake.value - log.amountMl).coerceAtLeast(0)
        _currentIntake.value = newIntake
        saveData()
    }
}
