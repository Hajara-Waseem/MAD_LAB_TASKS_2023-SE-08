package com.example.studentregistration.lab5

import kotlinx.serialization.Serializable

@Serializable object WelcomeGraph
@Serializable object EventsGraph

@Serializable object Welcome
@Serializable object YourName
@Serializable data class Confirm(val name: String)

@Serializable object EventList
@Serializable data class EventDetail(val id: Int)
@Serializable object Help
@Serializable object SeatPicker