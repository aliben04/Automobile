package com.example.automobile.ui.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.automobile.model.Car
import com.example.automobile.viewmodel.AdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminAddCarScreen(
    carId: String? = null,
    adminViewModel: AdminViewModel,
    onNavigateBack: () -> Unit
) {
    val cars by adminViewModel.cars.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()
    
    val existingCar = remember(carId, cars) {
        if (carId != null) cars.find { it.id == carId } else null
    }

    var name by remember { mutableStateOf(existingCar?.name ?: "") }
    var imageUrl by remember { mutableStateOf(existingCar?.image ?: "") }
    var priceStr by remember { mutableStateOf(existingCar?.price?.toString() ?: "") }
    var location by remember { mutableStateOf(existingCar?.location ?: "") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (carId == null) "Add Car" else "Edit Car") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Car Name") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it },
                label = { Text("Image URL") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = priceStr,
                onValueChange = { priceStr = it },
                label = { Text("Price per Day ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    val price = priceStr.toDoubleOrNull() ?: 0.0
                    if (carId == null) {
                        val newCar = Car(name = name, image = imageUrl, price = price, location = location)
                        adminViewModel.addCar(newCar) { onNavigateBack() }
                    } else {
                        val updatedCar = existingCar!!.copy(name = name, image = imageUrl, price = price, location = location)
                        adminViewModel.updateCar(updatedCar) { onNavigateBack() }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isLoading && name.isNotBlank() && priceStr.isNotBlank() && location.isNotBlank()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (carId == null) "Save Car" else "Update Car")
                }
            }
        }
    }
}
