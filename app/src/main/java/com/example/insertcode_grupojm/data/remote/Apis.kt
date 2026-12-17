package com.example.insertcode_grupojm.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Microservicio 1: autenticación y usuarios (puerto 8081)
interface AuthApi {
    @POST("auth/registro") suspend fun registro(@Body body: RegistroRequest): SesionDto
    @POST("auth/login") suspend fun login(@Body body: LoginRequest): SesionDto
    @POST("auth/google") suspend fun google(@Body body: GoogleRequest): SesionDto
    @POST("auth/recuperar") suspend fun recuperar(@Body body: RecuperarRequest): RecuperarResponse
    @POST("auth/restablecer") suspend fun restablecer(@Body body: RestablecerRequest): MensajeDto
    @GET("perfil") suspend fun perfil(): UsuarioDto
    @PUT("perfil") suspend fun actualizarPerfil(@Body body: PerfilRequest): UsuarioDto
    @GET("usuarios") suspend fun usuarios(): List<UsuarioDto>
    @PUT("usuarios/{id}/rol") suspend fun cambiarRol(@Path("id") id: Long, @Body body: RolRequest): UsuarioDto
    @DELETE("usuarios/{id}") suspend fun eliminarUsuario(@Path("id") id: Long)
}

// Microservicio 2: catálogo (puerto 8082)
interface CatalogoApi {
    @GET("productos") suspend fun productos(): List<ProductoDto>
    @POST("productos") suspend fun crearProducto(@Body body: ProductoRequest): ProductoDto
    @PUT("productos/{id}") suspend fun actualizarProducto(@Path("id") id: Long, @Body body: ProductoRequest): ProductoDto
    @DELETE("productos/{id}") suspend fun eliminarProducto(@Path("id") id: Long)
    @GET("clientes") suspend fun clientes(): List<ClienteDto>
}

// Microservicio 3: pedidos, entregas e indicadores (puerto 8083)
interface PedidosApi {
    @GET("pedidos") suspend fun pedidos(): List<PedidoDto>
    @POST("pedidos") suspend fun crearPedido(@Body body: PedidoRequest): PedidoDto
    @PUT("pedidos/{id}") suspend fun editarPedido(@Path("id") id: String, @Body body: PedidoEdicionRequest): PedidoDto
    @PUT("pedidos/{id}/estado") suspend fun cambiarEstado(@Path("id") id: String, @Body body: EstadoRequest): PedidoDto
    @DELETE("pedidos/{id}") suspend fun eliminarPedido(@Path("id") id: String)
    @GET("entregas") suspend fun entregas(): List<EntregaDto>
    @PUT("entregas/{id}/estado") suspend fun cambiarEstadoEntrega(@Path("id") id: Long, @Body body: EstadoRequest): EntregaDto
    @GET("indicadores") suspend fun indicadores(): IndicadoresDto
}

// API pública externa: Open-Meteo (clima actual, sin clave)
interface ClimaApi {
    @GET("v1/forecast")
    suspend fun clima(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") campos: String = "temperature_2m,wind_speed_10m,weather_code"
    ): ClimaDto
}
