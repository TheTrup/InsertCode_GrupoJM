package com.example.insertcode_grupojm.repository

import com.example.insertcode_grupojm.data.aDominio
import com.example.insertcode_grupojm.data.remote.ClimaApi
import com.example.insertcode_grupojm.model.Clima
import com.example.insertcode_grupojm.model.ServidorException
import com.example.insertcode_grupojm.model.llamarApi

// API pública externa (Open-Meteo) consumida con Retrofit.
class ClimaRepository(private val api: ClimaApi) {
    suspend fun clima(latitud: Double, longitud: Double): Clima {
        val actual = llamarApi { api.clima(latitud, longitud) }.current
            ?: throw ServidorException("El servicio del clima no devolvió datos")
        return actual.aDominio()
    }
}
