package com.example.automobile.repository

import com.example.automobile.model.Car
import com.example.automobile.model.Reservation
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.UUID

class CarRepository {

    private val db = FirebaseFirestore.getInstance()
    private val carsCollection = db.collection("cars")
    private val reservationsCollection = db.collection("reservations")

    suspend fun getAllCars(): List<Car> {
        return try {
            val snapshot = carsCollection.get().await()
            snapshot.documents.mapNotNull { it.toObject(Car::class.java) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun addCar(car: Car): Boolean {
        return try {
            val id = car.id.ifEmpty { UUID.randomUUID().toString() }
            val newCar = car.copy(id = id)
            carsCollection.document(id).set(newCar).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun updateCar(car: Car): Boolean {
        return try {
            carsCollection.document(car.id).set(car).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deleteCar(carId: String): Boolean {
        return try {
            carsCollection.document(carId).delete().await()
            // Optionally delete associated reservations
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun reserveCar(reservation: Reservation): Boolean {
        return try {
            val id = reservation.id.ifEmpty { UUID.randomUUID().toString() }
            val newReservation = reservation.copy(id = id)
            reservationsCollection.document(id).set(newReservation).await()
            
            // Update car status to 'Out'
            carsCollection.document(reservation.carId).update("status", "Out").await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun returnCar(carId: String): Boolean {
        return try {
            // Update car status back to 'Available'
            carsCollection.document(carId).update("status", "Available").await()
            true
        } catch (e: Exception) {
            false
        }
    }
}
