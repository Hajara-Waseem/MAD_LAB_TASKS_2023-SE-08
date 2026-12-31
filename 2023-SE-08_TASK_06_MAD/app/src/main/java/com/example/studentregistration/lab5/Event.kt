package com.example.studentregistration.lab5

data class Event(
    val id: Int,
    val title: String,
    val venue: String,
    val date: String,
    val price: Int
)

val sampleEvents = listOf(
    Event(1, "Kotlin Flows Talk", "Seminar Hall", "18 Dec 2026", 500),
    Event(2, "Mobile App Expo", "Main Auditorium", "20 Dec 2026", 800),
    Event(3, "Interface Design Workshop", "Lab 3", "22 Dec 2026", 1200),
    Event(4, "Hackathon Final", "Library Hall", "27 Dec 2026", 300),
    Event(5, "Alumni Meetup", "Convocation Hall", "30 Dec 2026", 1000)
)

fun findEvent(id: Int): Event? = sampleEvents.find { it.id == id }