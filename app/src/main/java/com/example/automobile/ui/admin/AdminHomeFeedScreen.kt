package com.example.automobile.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.automobile.model.Car
import com.example.automobile.viewmodel.AdminViewModel
import coil.compose.AsyncImage

@Composable
fun AdminHomeFeedScreen(
    adminViewModel: AdminViewModel,
    onCarSelected: (String) -> Unit
) {
    val cars by adminViewModel.cars.collectAsState()
    val isLoading by adminViewModel.isLoading.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Available", "Cars Out")

    LaunchedEffect(Unit) {
        adminViewModel.fetchCars()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTabIndex) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = { Text(title) }
                )
            }
        }

        if (isLoading) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        val filteredCars = cars.filter { 
            if (selectedTabIndex == 0) it.status == "Available" else it.status == "Out" 
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(filteredCars) { car ->
                AdminCarCard(car = car, onClick = { onCarSelected(car.id) })
            }
        }
    }
}

@Composable
fun AdminCarCard(car: Car, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp)) {
            AsyncImage(
                model = car.image.ifEmpty { "https://via.placeholder.com/150" },
                contentDescription = "Car image",
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = car.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Status: ${car.status}", color = if (car.status == "Available") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "$${car.price} / day", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
