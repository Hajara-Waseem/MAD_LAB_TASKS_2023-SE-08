package com.example.studentregistration.lab6

data class MenuItem(
    val id: Int,
    val name: String,
    val category: String,
    val price: Int
)

val menuItems = listOf(
    MenuItem(1, "Chicken Biryani", "Meals", 350),
    MenuItem(2, "Club Sandwich", "Snacks", 280),
    MenuItem(3, "Chai", "Drinks", 60),
    MenuItem(4, "Fries", "Snacks", 150),
    MenuItem(5, "Mint Lemonade", "Drinks", 120)
)

fun findMenuItem(id: Int): MenuItem? = menuItems.find { it.id == id }

data class CartLine(val item: MenuItem, val quantity: Int) {
    val subtotal: Int get() = item.price * quantity
}