package com.example.studentregistration.lab5

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EventDetailScreen(
    event: Event?,
    seat: String?,
    onChooseSeat: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Event Detail") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (event == null) {
                Text("Event not found", style = MaterialTheme.typography.titleLarge)
            } else {
                Text(event.title, style = MaterialTheme.typography.headlineSmall)
                Text("Id: ${event.id}")
                Text("Venue: ${event.venue}")
                Text("Date: ${event.date}")
                Text("Price: Rs ${event.price}")
                if (seat != null) Text("Seat: $seat")
                Button(onClick = onChooseSeat) { Text("Choose seat") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun EventDetailScreenPreview() {
    MaterialTheme {
        EventDetailScreen(
            event = sampleEvents[2],
            seat = "Middle",
            onChooseSeat = {},
            onBack = {}
        )
    }
}