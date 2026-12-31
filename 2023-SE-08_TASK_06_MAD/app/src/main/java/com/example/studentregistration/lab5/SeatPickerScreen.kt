package com.example.studentregistration.lab5

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SeatPickerScreen(
    onSeatSelected: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Seat Picker") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf("Front", "Middle", "Back").forEach { seat ->
                Button(
                    onClick = { onSeatSelected(seat) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text(seat) }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SeatPickerScreenPreview() {
    MaterialTheme { SeatPickerScreen(onSeatSelected = {}, onBack = {}) }
}