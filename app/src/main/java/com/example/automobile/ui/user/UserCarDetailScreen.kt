package com.example.automobile.ui.user

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.automobile.viewmodel.UserViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserCarDetailScreen(
    carId: String,
    userViewModel: UserViewModel,
    onNavigateBack: () -> Unit
) {
    val cars by userViewModel.cars.collectAsState()
    val car = cars.find { it.id == carId }
    val isLoading by userViewModel.isLoading.collectAsState()

    if (car == null) {
        LaunchedEffect(Unit) { onNavigateBack() }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(car.name) },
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
                .verticalScroll(rememberScrollState())
        ) {
            AsyncImage(
                model = car.image.ifEmpty { "https://via.placeholder.com/400x250" },
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
            
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Details", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(text = "Status: ${car.status}", color = if (car.status == "Available") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Price: $${car.price} / day")
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Location: ${car.location}")
                
                Spacer(modifier = Modifier.height(32.dp))
                
                if (car.status == "Available") {
                    Button(
                        onClick = { userViewModel.reserveCar(car) { onNavigateBack() } },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = !isLoading
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Reserve Car")
                        }
                    }
                } else {
                    OutlinedButton(
                        onClick = { },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        enabled = false
                    ) {
                        Text("Already Reserved")
                    }
                }
            }
        }
    }
}
