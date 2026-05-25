package com.example.data

object PosyanduStandards {

    data class GrowthPoint(
        val x: Double,
        val s2Minus: Double, // -2 SD
        val median: Double,   // Median (0 SD)
        val s2Plus: Double   // +2 SD
    )

    // Data standard Tinggi Badan berdasarkan Umur (TB/U) - Umur dalam bulan, TB dalam cm
    // Rentang 0 - 36 bulan
    val tbUBoys = listOf(
        GrowthPoint(0.0, 46.3, 49.9, 53.4),
        GrowthPoint(3.0, 57.3, 61.4, 65.5),
        GrowthPoint(6.0, 63.3, 67.6, 71.9),
        GrowthPoint(9.0, 67.5, 72.0, 76.5),
        GrowthPoint(12.0, 71.0, 75.7, 80.5),
        GrowthPoint(18.0, 76.9, 82.3, 87.7),
        GrowthPoint(24.0, 81.7, 87.8, 93.9),
        GrowthPoint(30.0, 85.1, 91.9, 98.7),
        GrowthPoint(36.0, 88.7, 96.1, 103.5)
    )

    val tbUGirls = listOf(
        GrowthPoint(0.0, 45.4, 49.1, 52.7),
        GrowthPoint(3.0, 55.6, 59.8, 64.0),
        GrowthPoint(6.0, 61.2, 65.7, 70.2),
        GrowthPoint(9.0, 65.3, 70.1, 74.9),
        GrowthPoint(12.0, 68.9, 74.0, 79.2),
        GrowthPoint(18.0, 74.9, 80.7, 86.5),
        GrowthPoint(24.0, 80.0, 86.4, 92.9),
        GrowthPoint(30.0, 83.6, 90.7, 97.7),
        GrowthPoint(36.0, 87.4, 95.1, 102.7)
    )

    // Data standard Berat Badan berdasarkan Tinggi Badan (BB/TB) - TB dalam cm, BB dalam kg
    // Rentang 50 cm - 110 cm
    val bbTbBoys = listOf(
        GrowthPoint(50.0, 2.6, 3.3, 4.1),
        GrowthPoint(60.0, 4.6, 5.7, 7.0),
        GrowthPoint(70.0, 6.8, 8.2, 9.8),
        GrowthPoint(80.0, 8.7, 10.4, 12.3),
        GrowthPoint(90.0, 10.4, 12.4, 14.8),
        GrowthPoint(100.0, 12.4, 15.0, 18.0),
        GrowthPoint(110.0, 14.8, 18.2, 22.2)
    )

    val bbTbGirls = listOf(
        GrowthPoint(50.0, 2.6, 3.2, 4.1),
        GrowthPoint(60.0, 4.4, 5.4, 6.7),
        GrowthPoint(70.0, 6.3, 7.7, 9.4),
        GrowthPoint(80.0, 8.1, 9.8, 12.2),
        GrowthPoint(90.0, 9.9, 12.0, 14.9),
        GrowthPoint(100.0, 11.9, 14.5, 18.1),
        GrowthPoint(110.0, 14.2, 17.6, 22.0)
    )

    // Fungsi interpretasi status gizi sederhana
    fun interpretasiTbu(gender: String, ageInMonths: Int, height: Double): String {
        val standard = if (gender.contains("perempuan", ignoreCase = true)) tbUGirls else tbUBoys
        
        // Cari dua titik pembanding untuk pencarian linear terdekat
        val lower = standard.lastOrNull { it.x <= ageInMonths } ?: standard.first()
        val upper = standard.firstOrNull { it.x >= ageInMonths } ?: standard.last()
        
        val weightFactor = if (upper.x != lower.x) {
            (ageInMonths - lower.x) / (upper.x - lower.x)
        } else {
            0.0
        }
        
        val s2Minus = lower.s2Minus + (upper.s2Minus - lower.s2Minus) * weightFactor
        val median = lower.median + (upper.median - lower.median) * weightFactor
        
        return when {
            height < s2Minus -> "Sangat Pendek (Severely Stunted)"
            height < (s2Minus + (median - s2Minus)*0.5) -> "Pendek (Stunted)"
            else -> "Normal"
        }
    }

    fun interpretasiBbtb(gender: String, height: Double, weight: Double): String {
        val standard = if (gender.contains("perempuan", ignoreCase = true)) bbTbGirls else bbTbBoys
        
        // Cari dua titik pembanding untuk pencarian linear terdekat
        val lower = standard.lastOrNull { it.x <= height } ?: standard.first()
        val upper = standard.firstOrNull { it.x >= height } ?: standard.last()
        
        val weightFactor = if (upper.x != lower.x) {
            (height - lower.x) / (upper.x - lower.x)
        } else {
            0.0
        }
        
        val s2Minus = lower.s2Minus + (upper.s2Minus - lower.s2Minus) * weightFactor
        val median = lower.median + (upper.median - lower.median) * weightFactor
        val s2Plus = lower.s2Plus + (upper.s2Plus - lower.s2Plus) * weightFactor
        
        return when {
            weight < s2Minus -> "Gizi Buruk (Severely Wasted)"
            weight < (s2Minus + (median - s2Minus)*0.5) -> "Gizi Kurang (Wasted)"
            weight > s2Plus -> "Gizi Lebih (Overweight/Obese)"
            else -> "Gizi Baik (Normal)"
        }
    }
}
