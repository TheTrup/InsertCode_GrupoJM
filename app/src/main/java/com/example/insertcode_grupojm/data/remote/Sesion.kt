package com.example.insertcode_grupojm.data.remote

// Dirección del servidor de microservicios. Emulador Android = 10.0.2.2; celular real = IP del PC.
object ServidorConfig {
    const val HOST_EMULADOR = "10.0.2.2"
    @Volatile var host: String = HOST_EMULADOR
}

// Token de la sesión activa. Vive solo en memoria: se borra al cerrar sesión.
object SesionToken {
    @Volatile var valor: String? = null
    fun limpiar() { valor = null }
}
