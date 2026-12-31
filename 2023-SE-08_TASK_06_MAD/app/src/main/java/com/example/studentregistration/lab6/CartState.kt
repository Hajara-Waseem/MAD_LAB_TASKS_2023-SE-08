package com.example.studentregistration.lab6

import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.saveable.Saver

class CartState(initial: Map<Int, Int> = emptyMap()) {
    // item id -> quantity
    private val quantities = mutableStateMapOf<Int, Int>().apply { putAll(initial) }

    val lines: List<CartLine>
        get() = menuItems.mapNotNull { item ->
            quantities[item.id]?.let { CartLine(item, it) }
        }

    val totalQuantity: Int get() = quantities.values.sum()
    val totalPrice: Int get() = lines.sumOf { it.subtotal }

    fun add(id: Int) {
        quantities[id] = (quantities[id] ?: 0) + 1
    }

    fun clear() = quantities.clear()

    fun asMap(): Map<Int, Int> = quantities.toMap()

    companion object {
        // Stores the cart as [id, qty, id, qty, ...] so it survives rotation
        val Saver = Saver<CartState, ArrayList<Int>>(
            save = { state ->
                ArrayList(state.asMap().flatMap { listOf(it.key, it.value) })
            },
            restore = { flat ->
                CartState(flat.chunked(2).associate { it[0] to it[1] })
            }
        )
    }
}