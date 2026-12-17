package com.example.insertcode_grupojm.model

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

// Jerarquía de excepciones propias de la app (clases + herencia + manejo de errores).
sealed class AppException(mensaje: String) : Exception(mensaje)

class SinConexionException : AppException("Sin conexión con el servidor. Revisa la IP del servidor o tu internet.")
class NoAutorizadoException(mensaje: String) : AppException(mensaje)
class ValidacionException(mensaje: String) : AppException(mensaje)
class ServidorException(mensaje: String) : AppException(mensaje)

private data class ErrorCuerpo(val error: String?)

// Convierte cualquier error técnico (red, HTTP, otro) en una excepción entendible por la UI.
fun Throwable.comoAppException(): AppException = when (this) {
    is AppException -> this
    is HttpException -> {
        val texto = try { response()?.errorBody()?.string() } catch (_: Exception) { null }
        val mensaje = try { Gson().fromJson(texto, ErrorCuerpo::class.java)?.error } catch (_: Exception) { null }
            ?: "Error del servidor (${code()})"
        when (code()) {
            400, 404, 409 -> ValidacionException(mensaje)
            401, 403 -> NoAutorizadoException(mensaje)
            else -> ServidorException(mensaje)
        }
    }
    is IOException -> SinConexionException()
    else -> ServidorException(message ?: "Error inesperado")
}

// Envuelve una llamada de red: deja pasar la cancelación y traduce el resto.
suspend fun <T> llamarApi(bloque: suspend () -> T): T = try {
    bloque()
} catch (e: CancellationException) {
    throw e
} catch (e: Throwable) {
    throw e.comoAppException()
}
