package com.example.studentregistration.lab5

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = WelcomeGraph,
        modifier = modifier
    ) {
        navigation<WelcomeGraph>(startDestination = Welcome) {
            composable<Welcome> {
                WelcomeScreen(onNext = { navController.navigate(YourName) })
            }
            composable<YourName> {
                YourNameScreen(onNext = { name -> navController.navigate(Confirm(name)) })
            }
            composable<Confirm> { entry ->
                val route = entry.toRoute<Confirm>()
                ConfirmScreen(
                    name = route.name,
                    onContinue = {
                        navController.navigate(EventsGraph) {
                            popUpTo<WelcomeGraph> { inclusive = true }   // R5
                        }
                    }
                )
            }
        }

        // ---------- Nested graph 2: events flow ----------
        navigation<EventsGraph>(startDestination = EventList) {
            composable<EventList> {
                EventListScreen(
                    events = sampleEvents,
                    onEventClick = { id -> navController.navigate(EventDetail(id)) },
                    onHelpClick = {
                        navController.navigate(Help) { launchSingleTop = true }   // R4
                    }
                )
            }
            composable<EventDetail> { entry ->
                val route = entry.toRoute<EventDetail>()
                // Read the seat that the picker wrote into THIS entry's saved state
                val seat by entry.savedStateHandle
                    .getStateFlow<String?>("seat", null)
                    .collectAsState()

                EventDetailScreen(
                    event = findEvent(route.id),
                    seat = seat,
                    onChooseSeat = { navController.navigate(SeatPicker) },
                    onBack = { navController.navigateUp() }
                )
            }
            composable<Help> {
                HelpScreen(onBack = { navController.navigateUp() })
            }
            composable<SeatPicker> {
                SeatPickerScreen(
                    onSeatSelected = { seat ->
                        // Write to the entry that opened the picker (Event Detail)
                        navController.previousBackStackEntry
                            ?.savedStateHandle
                            ?.set("seat", seat)
                        navController.popBackStack()
                    },
                    onBack = { navController.navigateUp() }
                )
            }
        }
    }
}