package com.example.automobile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.automobile.model.Car
import com.example.automobile.repository.CarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AdminViewModel : ViewModel() {

    private val carRepository = CarRepository()

    private val _cars = MutableStateFlow<List<Car>>(emptyList())
    val cars: StateFlow<List<Car>> = _cars

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    init {
        fetchCars()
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

    fun addCar(car: Car, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            if (carRepository.addCar(car)) {
                fetchCars()
                onSuccess()
            } else {
                _errorMessage.value = "Failed to add car"
            }
            _isLoading.value = false
        }
    }

    fun updateCar(car: Car, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            if (carRepository.updateCar(car)) {
                fetchCars()
                onSuccess()
            } else {
                _errorMessage.value = "Failed to update car"
            }
            _isLoading.value = false
        }
    }

    fun deleteCar(carId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            if (carRepository.deleteCar(carId)) {
                fetchCars()
                onSuccess()
            } else {
                _errorMessage.value = "Failed to delete car"
            }
            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
