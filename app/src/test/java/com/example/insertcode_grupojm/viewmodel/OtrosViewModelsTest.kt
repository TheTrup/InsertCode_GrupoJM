package com.example.insertcode_grupojm.viewmodel

import android.net.Uri
import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.MainDispatcherRule
import com.example.insertcode_grupojm.model.Clima
import com.example.insertcode_grupojm.model.Coordenada
import com.example.insertcode_grupojm.model.EstadoEntrega
import com.example.insertcode_grupojm.model.Indicadores
import com.example.insertcode_grupojm.model.NoAutorizadoException
import com.example.insertcode_grupojm.model.Rol
import com.example.insertcode_grupojm.model.ServidorException
import com.example.insertcode_grupojm.model.SinConexionException
import com.example.insertcode_grupojm.repository.AuthRepository
import com.example.insertcode_grupojm.repository.CatalogoRepository
import com.example.insertcode_grupojm.repository.ClimaRepository
import com.example.insertcode_grupojm.repository.PedidosRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class DashboardViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var pedidos: PedidosRepository
    private lateinit var clima: ClimaRepository
    private lateinit var vm: DashboardViewModel

    @Before fun preparar() {
        pedidos = mockk()
        clima = mockk()
        coEvery { pedidos.indicadores() } returns Indicadores(totalPedidos = 3, ventasTotales = 300000.0)
        coEvery { clima.clima(any(), any()) } returns Clima(20.0, 5.0, "Despejado")
        vm = DashboardViewModel(pedidos, clima)
    }

    @Test fun cargarTraeIndicadoresYClimaDeSantiago() {
        vm.cargar()
        assertEquals(3, vm.estado.value.indicadores.totalPedidos)
        assertEquals("Despejado", vm.estado.value.clima?.descripcion)
        coVerify { clima.clima(DashboardViewModel.SANTIAGO.latitud, DashboardViewModel.SANTIAGO.longitud) }
    }

    @Test fun conUbicacionGpsPideElClimaDeEsaPosicion() {
        vm.onUbicacion(Coordenada(-33.0, -71.0))
        coVerify { clima.clima(-33.0, -71.0) }
        assertEquals(Coordenada(-33.0, -71.0), vm.estado.value.ubicacion)
    }

    @Test fun sinUbicacionMuestraAviso() {
        vm.onUbicacion(null)
        assertNotNull(vm.estado.value.mensaje)
        coVerify(exactly = 0) { clima.clima(any(), any()) }
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }

    @Test fun errorDelClimaNoRompeLosIndicadores() {
        coEvery { clima.clima(any(), any()) } throws ServidorException("clima caído")
        vm.cargar()
        assertEquals("clima caído", vm.estado.value.errorClima)
        assertEquals(3, vm.estado.value.indicadores.totalPedidos)
    }

    @Test fun errorEnIndicadoresMuestraMensaje() {
        coEvery { pedidos.indicadores() } throws NoAutorizadoException("Sesión expirada")
        vm.cargar()
        assertEquals("Sesión expirada", vm.estado.value.mensaje)
        assertFalse(vm.estado.value.cargando)
    }
}

class CatalogoViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var repo: CatalogoRepository
    private lateinit var vm: CatalogoViewModel

    @Before fun preparar() {
        repo = mockk()
        coEvery { repo.productos() } returns listOf(Datos.producto)
        vm = CatalogoViewModel(repo)
    }

    @Test fun cargarTraeLosProductos() {
        vm.cargar()
        assertEquals(1, vm.estado.value.productos.size)
        assertFalse(vm.estado.value.cargando)
    }

    @Test fun cargarConErrorMuestraMensaje() {
        coEvery { repo.productos() } throws SinConexionException()
        vm.cargar()
        assertNotNull(vm.estado.value.mensaje)
    }

    @Test fun guardarVacioMuestraErroresDeLosCuatroCampos() {
        vm.abrirFormulario()
        vm.guardar()
        val f = vm.estado.value.formulario!!
        assertNotNull(f.errorNombre)
        assertNotNull(f.errorSku)
        assertNotNull(f.errorPrecio)
        assertNotNull(f.errorStock)
    }

    @Test fun guardarNuevoProductoLoCreaYRecarga() {
        coEvery { repo.crear("Café", "CAF-9", 9990.0, 20) } returns Datos.producto
        vm.abrirFormulario()
        vm.onNombre("Café")
        vm.onSku("CAF-9")
        vm.onPrecio("9990")
        vm.onStock("20")
        vm.guardar()
        assertNull(vm.estado.value.formulario)
        assertEquals("Producto guardado", vm.estado.value.mensaje)
        coVerify { repo.crear("Café", "CAF-9", 9990.0, 20) }
    }

    @Test fun editarProductoLlamaAActualizar() {
        coEvery { repo.actualizar(1, any(), any(), any(), any()) } returns Datos.producto
        vm.abrirFormulario(Datos.producto)
        vm.onStock("50")
        vm.guardar()
        coVerify { repo.actualizar(1, "Bebidas", "BEB-001", 12500.0, 50) }
    }

    @Test fun skuDuplicadoMuestraElMensajeDelServidor() {
        coEvery { repo.crear(any(), any(), any(), any()) } throws com.example.insertcode_grupojm.model.ValidacionException("Ya existe un producto con ese SKU")
        vm.abrirFormulario()
        vm.onNombre("Café")
        vm.onSku("CAF-9")
        vm.onPrecio("100")
        vm.onStock("1")
        vm.guardar()
        assertEquals("Ya existe un producto con ese SKU", vm.estado.value.mensaje)
    }

    @Test fun eliminarProducto() {
        coEvery { repo.eliminar(1) } just Runs
        vm.eliminar(Datos.producto)
        coVerify { repo.eliminar(1) }
        assertEquals("Producto eliminado", vm.estado.value.mensaje)
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }

    @Test fun cerrarFormularioLoQuita() {
        vm.abrirFormulario()
        vm.cerrarFormulario()
        assertNull(vm.estado.value.formulario)
    }
}

class RutaViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var pedidos: PedidosRepository
    private lateinit var vm: RutaViewModel

    private val lejana = Datos.entrega.copy(id = 1, cliente = "Lejos", latitud = -33.0, longitud = -71.6)
    private val cercana = Datos.entrega.copy(id = 2, cliente = "Cerca", latitud = -33.45, longitud = -70.66)

    @Before fun preparar() {
        pedidos = mockk()
        coEvery { pedidos.entregas() } returns listOf(lejana, cercana)
        vm = RutaViewModel(pedidos)
    }

    @Test fun cargarMuestraLasEntregasSinDistancia() {
        vm.cargar()
        assertEquals(2, vm.estado.value.entregas.size)
        assertNull(vm.estado.value.entregas.first().distanciaKm)
    }

    @Test fun conGpsSeOrdenanPorCercania() {
        vm.cargar()
        vm.onUbicacion(Coordenada(-33.4489, -70.6693))
        val nombres = vm.estado.value.entregas.map { it.entrega.cliente }
        assertEquals(listOf("Cerca", "Lejos"), nombres)
        assertNotNull(vm.estado.value.entregas.first().distanciaKm)
        assertTrue(vm.estado.value.entregas[0].distanciaKm!! < vm.estado.value.entregas[1].distanciaKm!!)
    }

    @Test fun sinGpsMuestraAviso() {
        vm.onUbicacion(null)
        assertNotNull(vm.estado.value.mensaje)
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }

    @Test fun marcarEntregaLlamaAlRepositorioYRecarga() {
        coEvery { pedidos.cambiarEstadoEntrega(1, EstadoEntrega.ENTREGADA) } returns lejana.copy(estado = EstadoEntrega.ENTREGADA)
        vm.marcarEstado(lejana, EstadoEntrega.ENTREGADA)
        coVerify { pedidos.cambiarEstadoEntrega(1, EstadoEntrega.ENTREGADA) }
        coVerify(atLeast = 1) { pedidos.entregas() }
        assertTrue(vm.estado.value.mensaje!!.contains("Entregada"))
    }

    @Test fun errorAlMarcarMuestraMensaje() {
        coEvery { pedidos.cambiarEstadoEntrega(any(), any()) } throws NoAutorizadoException("Tu rol no tiene permiso")
        vm.marcarEstado(lejana, EstadoEntrega.ENTREGADA)
        assertEquals("Tu rol no tiene permiso", vm.estado.value.mensaje)
    }

    @Test fun errorAlCargarMuestraMensaje() {
        coEvery { pedidos.entregas() } throws SinConexionException()
        vm.cargar()
        assertNotNull(vm.estado.value.mensaje)
    }
}

class UsuariosViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var auth: AuthRepository
    private lateinit var vm: UsuariosViewModel

    @Before fun preparar() {
        auth = mockk()
        coEvery { auth.usuarios() } returns listOf(Datos.usuario)
        vm = UsuariosViewModel(auth)
    }

    @Test fun cargarListaLosUsuarios() {
        vm.cargar()
        assertEquals(1, vm.estado.value.usuarios.size)
    }

    @Test fun cargarSinPermisoMuestraMensaje() {
        coEvery { auth.usuarios() } throws NoAutorizadoException("Tu rol no tiene permiso")
        vm.cargar()
        assertEquals("Tu rol no tiene permiso", vm.estado.value.mensaje)
    }

    @Test fun cambiarRolLlamaAlRepositorio() {
        coEvery { auth.cambiarRol(1, Rol.SUPERVISOR) } returns Datos.usuario.copy(rol = Rol.SUPERVISOR)
        vm.cambiarRol(Datos.usuario, Rol.SUPERVISOR)
        coVerify { auth.cambiarRol(1, Rol.SUPERVISOR) }
        assertTrue(vm.estado.value.mensaje!!.contains("Supervisor"))
    }

    @Test fun cambiarAlMismoRolNoHaceNada() {
        vm.cambiarRol(Datos.usuario, Rol.VENDEDOR)
        coVerify(exactly = 0) { auth.cambiarRol(any(), any()) }
    }

    @Test fun errorAlCambiarRolMuestraMensaje() {
        coEvery { auth.cambiarRol(any(), any()) } throws NoAutorizadoException("No puedes cambiar tu propio rol")
        vm.cambiarRol(Datos.usuario, Rol.ADMIN)
        assertEquals("No puedes cambiar tu propio rol", vm.estado.value.mensaje)
    }

    @Test fun eliminarUsuario() {
        coEvery { auth.eliminarUsuario(1) } just Runs
        vm.eliminar(Datos.usuario)
        coVerify { auth.eliminarUsuario(1) }
        assertEquals("Usuario eliminado", vm.estado.value.mensaje)
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }

    @Test fun errorAlEliminarMuestraMensaje() {
        coEvery { auth.eliminarUsuario(any()) } throws NoAutorizadoException("No puedes eliminar tu propia cuenta")
        vm.eliminar(Datos.usuario)
        assertEquals("No puedes eliminar tu propia cuenta", vm.estado.value.mensaje)
    }
}

class PerfilViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var auth: AuthRepository
    private lateinit var vm: PerfilViewModel

    @Before fun preparar() {
        auth = mockk()
        vm = PerfilViewModel(auth)
    }

    @Test fun cargarDesdePrecargaElFormulario() {
        vm.cargarDesde(Datos.usuario.copy(nombre = "Mely", telefono = "+56911112222"))
        assertEquals("Mely", vm.estado.value.nombre)
        assertEquals("+56911112222", vm.estado.value.telefono)
    }

    @Test fun guardarConDatosInvalidosMuestraErrores() {
        vm.onNombreChange("A")
        vm.onTelefonoChange("abc")
        vm.guardar { }
        assertNotNull(vm.estado.value.errorNombre)
        assertNotNull(vm.estado.value.errorTelefono)
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any()) }
    }

    @Test fun guardarCorrectoActualizaElPerfil() {
        val actualizado = Datos.usuario.copy(nombre = "Mely", telefono = "+56911112222")
        coEvery { auth.actualizarPerfil("Mely", "+56911112222") } returns actualizado
        var recibido = false
        vm.onNombreChange("Mely")
        vm.onTelefonoChange("+56911112222")
        vm.guardar { recibido = (it == actualizado) }
        assertTrue(recibido)
        assertEquals("Perfil actualizado", vm.estado.value.mensaje)
        assertFalse(vm.estado.value.guardando)
    }

    @Test fun errorDelServidorMuestraMensaje() {
        coEvery { auth.actualizarPerfil(any(), any()) } throws NoAutorizadoException("Sesión expirada")
        vm.onNombreChange("Mely")
        vm.guardar { }
        assertEquals("Sesión expirada", vm.estado.value.mensaje)
    }

    @Test fun seleccionDeImagenYFotoCapturada() {
        val uri = mockk<Uri>()
        vm.onImagenSeleccionada(null)
        assertNull(vm.estado.value.imagenUri)
        vm.onImagenSeleccionada(uri)
        assertEquals(uri, vm.estado.value.imagenUri)
        vm.onFotoCapturada(false)
        assertEquals(uri, vm.estado.value.imagenUri)
    }

    @Test fun mensajesSeMuestranYConsumen() {
        vm.mostrarMensaje("hola")
        assertEquals("hola", vm.estado.value.mensaje)
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }
}
