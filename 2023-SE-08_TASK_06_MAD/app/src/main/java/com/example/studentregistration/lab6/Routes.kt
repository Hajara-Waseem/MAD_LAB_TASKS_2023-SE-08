package com.example.studentregistration.lab6

import kotlinx.serialization.Serializable

@Serializable object MenuGraph
@Serializable object CartGraph
@Serializable object AccountGraph

@Serializable object MenuList
@Serializable data class ItemDetail(val id: Int)

@Serializable object Cart
@Serializable object Checkout
@Serializable data class OrderPlaced(val orderNumber: Int)

@Serializable object Account
@Serializable object Settings