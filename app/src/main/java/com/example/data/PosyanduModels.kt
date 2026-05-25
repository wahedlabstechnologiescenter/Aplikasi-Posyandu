package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "children")
data class Child(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val birthDate: String, // format: YYYY-MM-DD
    val gender: String,    // "Laki-laki" atau "Perempuan"
    val parentName: String,
    val contactNo: String = "",
    val birthWeight: Double = 0.0, // kg
    val birthHeight: Double = 0.0, // cm
    val notes: String = ""
)

@Entity(tableName = "posyandu_logs")
data class PosyanduLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val childId: Int,
    val date: String,      // format: YYYY-MM-DD
    val weight: Double,    // kg
    val height: Double,    // cm
    val ageInMonths: Int,   // Umur dalam bulan saat penimbangan
    val notes: String = ""
)
