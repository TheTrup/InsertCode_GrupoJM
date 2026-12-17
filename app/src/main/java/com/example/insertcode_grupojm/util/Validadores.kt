package com.example.insertcode_grupojm.util

// Todas las validaciones viven aquí (lógica), no en los composables.
// Cada función devuelve el mensaje de error, o null si el dato es válido.
object Validadores {
    private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val TELEFONO = Regex("^[+0-9 ]{8,15}$")
    private val SKU = Regex("^[A-Za-z0-9-]{3,20}$")
    private val CODIGO = Regex("^[0-9]{6}$")

    fun correo(valor: String): String? = when {
        valor.isBlank() -> "Ingresa tu correo"
        !EMAIL.matches(valor.trim()) -> "Correo no válido"
        else -> null
    }

    fun clave(valor: String): String? = when {
        valor.isBlank() -> "Ingresa tu contraseña"
        valor.length < 6 -> "Mínimo 6 caracteres"
        else -> null
    }

    fun confirmarClave(clave: String, confirmacion: String): String? = when {
        confirmacion.isBlank() -> "Repite la contraseña"
        clave != confirmacion -> "Las contraseñas no coinciden"
        else -> null
    }

    fun nombre(valor: String): String? =
        if (valor.trim().length < 2) "El nombre debe tener al menos 2 caracteres" else null

    // El teléfono es opcional: vacío es válido.
    fun telefono(valor: String): String? =
        if (valor.isBlank() || TELEFONO.matches(valor.trim())) null else "Teléfono no válido"

    fun codigo(valor: String): String? =
        if (CODIGO.matches(valor.trim())) null else "El código tiene 6 dígitos"

    fun cantidad(valor: String): String? {
        val n = valor.trim().toIntOrNull() ?: return "Ingresa una cantidad válida"
        return if (n <= 0) "La cantidad debe ser mayor que 0" else null
    }

    fun precio(valor: String): String? {
        val n = valor.trim().replace(',', '.').toDoubleOrNull() ?: return "Ingresa un precio válido"
        return if (n <= 0.0) "El precio debe ser mayor que 0" else null
    }

    fun stock(valor: String): String? {
        val n = valor.trim().toIntOrNull() ?: return "Ingresa un stock válido"
        return if (n < 0) "El stock no puede ser negativo" else null
    }

    fun sku(valor: String): String? = if (SKU.matches(valor.trim())) null else "SKU: 3 a 20 letras, números o guiones"

    fun obligatorio(valor: String, campo: String): String? =
        if (valor.isBlank()) "Selecciona $campo" else null

    fun host(valor: String): String? =
        if (valor.isBlank() || valor.contains(" ") || valor.contains("/") || valor.contains(":")) "Escribe solo la IP, ej: 192.168.1.20" else null
}
