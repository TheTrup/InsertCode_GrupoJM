package com.example.insertcode_grupojm.data.remote

import com.google.gson.GsonBuilder
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

private class HostInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val url = original.url.newBuilder().host(ServidorConfig.host).build()
        return chain.proceed(original.newBuilder().url(url).build())
    }
}

private class TokenInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = SesionToken.valor
        val request = if (token != null) chain.request().newBuilder().header("Authorization", "Bearer $token").build() else chain.request()
        return chain.proceed(request)
    }
}

object Remoto {
    private val gson = GsonBuilder().setLenient().create()

    private val clienteLocal: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(HostInterceptor())
            .addInterceptor(TokenInterceptor())
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun <T> servicio(url: String, cliente: OkHttpClient, clase: Class<T>): T =
        Retrofit.Builder().baseUrl(url).client(cliente)
            .addConverterFactory(GsonConverterFactory.create(gson)).build().create(clase)

    val authApi: AuthApi by lazy { servicio("http://10.0.2.2:8081/", clienteLocal, AuthApi::class.java) }
    val catalogoApi: CatalogoApi by lazy { servicio("http://10.0.2.2:8082/", clienteLocal, CatalogoApi::class.java) }
    val pedidosApi: PedidosApi by lazy { servicio("http://10.0.2.2:8083/", clienteLocal, PedidosApi::class.java) }
    val climaApi: ClimaApi by lazy {
        servicio("https://api.open-meteo.com/", OkHttpClient.Builder().connectTimeout(8, TimeUnit.SECONDS).build(), ClimaApi::class.java)
    }
}
