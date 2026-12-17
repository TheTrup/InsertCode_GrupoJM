package com.example.insertcode_grupojm.util

// Traduce el código WMO de Open-Meteo a un texto en español.
object DescripcionClima {
    fun de(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Niebla"
        in 51..57 -> "Llovizna"
        in 61..67 -> "Lluvia"
        in 71..77 -> "Nieve"
        in 80..82 -> "Chubascos"
        in 95..99 -> "Tormenta"
        else -> "Sin datos"
    }
}
