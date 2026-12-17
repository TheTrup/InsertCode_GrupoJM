package com.example.insertcode_grupojm.util

import java.util.Locale

object Formato {
    // 125000.0 -> "$125.000"
    fun pesos(valor: Double): String {
        val entero = Math.round(valor)
        return "$" + String.format(Locale.US, "%,d", entero).replace(',', '.')
    }

    fun km(valor: Double): String = String.format(Locale.US, "%.1f km", valor)
}
