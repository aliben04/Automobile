package com.example.automobile.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.automobile.data.AppDatabase
import com.example.automobile.model.Car
import com.example.automobile.model.HistoryEntry
import com.example.automobile.model.Reservation
import com.example.automobile.repository.AuthRepository
import com.example.automobile.repository.CarRepository
import com.example.automobile.repository.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class UserViewModel(context: Context) : ViewModel() {

    private val carRepository = CarRepository()
    private val authRepository = AuthRepository()
    private val historyRepository = HistoryRepository(AppDatabase.getDatabase(context).historyDao())

    private val _cars = MutableStateFlow<List<Car>>(emptyList())
    val cars: StateFlow<List<Car>> = _cars

    private val _history = MutableStateFlow<List<HistoryEntry>>(emptyList())
    val history: StateFlow<List<HistoryEntry>> = _history

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchCars()
        fetchHistory()
    }

    fun fetchCars() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _cars.value = carRepository.getAllCars()
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "Failed to load cars"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun fetchHistory() {
        viewModelScope.launch {
            historyRepository.allHistory.collect { entries ->
                _history.value = entries
            }
        }
    }

    fun reserveCar(car: Car, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            val userId = authRepository.getUserId() ?: return@launch
            val date = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
            
            val reservation = Reservation(
                id = UUID.randomUUID().toString(),
                userId = userId,
                carId = car.id,
                date = date
            )

            if (carRepository.reserveCar(reservation)) {
                historyRepository.insertHistory("Reserved", car.name, date)
                fetchCars()
                onSuccess()
            } else {
                _errorMessage.value = "Failed to reserve car"
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
