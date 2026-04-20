package com.example.q5emp.model

data class Employee(
    val id: Long = 0L,
    val remoteId: Long? = null,
    val name: String,
    val department: String,
    val salary: Double,
    val latitude: Double,
    val longitude: Double
)