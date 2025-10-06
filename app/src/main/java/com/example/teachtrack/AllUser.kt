package com.example.teachtrack

data class AllUser(
    val uid: String,
    val name: String,
    val classes: String,
    val division: String,
    val userType: String,
    val isApproved: Boolean=false
)
