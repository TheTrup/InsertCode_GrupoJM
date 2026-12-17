package com.example.insertcode_grupojm

import android.content.Context
import com.example.insertcode_grupojm.data.local.AppDatabase
import com.example.insertcode_grupojm.data.local.PreferencesManager
import com.example.insertcode_grupojm.data.remote.Remoto
import com.example.insertcode_grupojm.repository.AjustesRepository
import com.example.insertcode_grupojm.repository.AuthRepository
import com.example.insertcode_grupojm.repository.CatalogoRepository
import com.example.insertcode_grupojm.repository.ClimaRepository
import com.example.insertcode_grupojm.repository.PedidosRepository
import com.example.insertcode_grupojm.util.UbicacionHelper

// Inyección de dependencias manual: crea una sola vez los repositorios y los comparte.
object AppContainer {
    lateinit var authRepository: AuthRepository private set
    lateinit var catalogoRepository: CatalogoRepository private set
    lateinit var pedidosRepository: PedidosRepository private set
    lateinit var climaRepository: ClimaRepository private set
    lateinit var ajustesRepository: AjustesRepository private set
    lateinit var ubicacionHelper: UbicacionHelper private set

    private var iniciado = false

    fun init(context: Context) {
        if (iniciado) return
        val app = context.applicationContext
        val db = AppDatabase.getDatabase(app)
        authRepository = AuthRepository(Remoto.authApi)
        catalogoRepository = CatalogoRepository(Remoto.catalogoApi)
        pedidosRepository = PedidosRepository(Remoto.pedidosApi, db.pedidoDao())
        climaRepository = ClimaRepository(Remoto.climaApi)
        ajustesRepository = AjustesRepository(PreferencesManager(app))
        ubicacionHelper = UbicacionHelper(app)
        iniciado = true
    }
}
