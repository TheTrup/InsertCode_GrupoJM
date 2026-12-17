package com.example.insertcode_grupojm.viewmodel

import com.example.insertcode_grupojm.Datos
import com.example.insertcode_grupojm.MainDispatcherRule
import com.example.insertcode_grupojm.model.EstadoPedido
import com.example.insertcode_grupojm.model.PerfilRol
import com.example.insertcode_grupojm.model.PrioridadPedido
import com.example.insertcode_grupojm.model.ResultadoPedidos
import com.example.insertcode_grupojm.model.Rol
import com.example.insertcode_grupojm.model.NoAutorizadoException
import com.example.insertcode_grupojm.model.SinConexionException
import com.example.insertcode_grupojm.repository.CatalogoRepository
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

class VentasViewModelTest {
    @get:Rule val mainRule = MainDispatcherRule()
    private lateinit var pedidos: PedidosRepository
    private lateinit var catalogo: CatalogoRepository
    private lateinit var vm: VentasViewModel

    @Before fun preparar() {
        pedidos = mockk()
        catalogo = mockk()
        coEvery { pedidos.pedidos() } returns ResultadoPedidos(listOf(Datos.pedido()), false)
        coEvery { catalogo.productos() } returns listOf(Datos.producto)
        coEvery { catalogo.clientes() } returns listOf(Datos.cliente)
        vm = VentasViewModel(pedidos, catalogo)
    }

    @Test fun cargarTraePedidosProductosYClientes() {
        vm.cargar()
        val e = vm.estado.value
        assertEquals(1, e.pedidos.size)
        assertEquals(1, e.productos.size)
        assertEquals(1, e.clientes.size)
        assertFalse(e.sinConexion)
        assertFalse(e.cargando)
    }

    @Test fun cargarSinConexionMarcaElModoOffline() {
        coEvery { pedidos.pedidos() } returns ResultadoPedidos(listOf(Datos.pedido()), true)
        coEvery { catalogo.productos() } throws SinConexionException()
        vm.cargar()
        assertTrue(vm.estado.value.sinConexion)
        assertEquals(1, vm.estado.value.pedidos.size)
        assertTrue(vm.estado.value.productos.isEmpty())
    }

    @Test fun cargarConErrorMuestraElMensaje() {
        coEvery { pedidos.pedidos() } throws NoAutorizadoException("Sesión expirada")
        vm.cargar()
        assertEquals("Sesión expirada", vm.estado.value.mensaje)
        assertFalse(vm.estado.value.cargando)
    }

    @Test fun abrirFormularioNuevoYCerrar() {
        vm.abrirFormulario()
        assertNotNull(vm.estado.value.formulario)
        assertNull(vm.estado.value.formulario?.editandoId)
        vm.cerrarFormulario()
        assertNull(vm.estado.value.formulario)
    }

    @Test fun abrirFormularioParaEditarPrecargaLosDatos() {
        vm.abrirFormulario(Datos.pedido())
        val f = vm.estado.value.formulario!!
        assertEquals("PED-101", f.editandoId)
        assertEquals("10", f.cantidad)
        assertEquals("12500", f.precio)
        assertEquals(PrioridadPedido.ALTA, f.prioridad)
    }

    @Test fun elegirProductoCompletaElPrecio() {
        vm.abrirFormulario()
        vm.onProducto(Datos.producto)
        assertEquals("Bebidas", vm.estado.value.formulario?.producto)
        assertEquals("12500", vm.estado.value.formulario?.precio)
    }

    @Test fun cantidadYPrecioFiltranCaracteresInvalidos() {
        vm.abrirFormulario()
        vm.onCantidad("1a2")
        vm.onPrecio("1x5.5")
        assertEquals("12", vm.estado.value.formulario?.cantidad)
        assertEquals("15.5", vm.estado.value.formulario?.precio)
    }

    @Test fun guardarFormularioVacioMuestraErroresYNoLlamaAlServidor() {
        vm.abrirFormulario()
        vm.guardar()
        val f = vm.estado.value.formulario!!
        assertNotNull(f.errorCliente)
        assertNotNull(f.errorProducto)
        assertNotNull(f.errorCantidad)
        assertNotNull(f.errorPrecio)
        coVerify(exactly = 0) { pedidos.crear(any(), any(), any(), any(), any()) }
    }

    @Test fun guardarPedidoNuevoLoCreaYRecarga() {
        coEvery { pedidos.crear("Minimarket", "Bebidas", 3, 12500.0, PrioridadPedido.NORMAL) } returns Datos.pedido("PED-104")
        vm.abrirFormulario()
        vm.onCliente("Minimarket")
        vm.onProducto(Datos.producto)
        vm.onCantidad("3")
        vm.guardar()
        assertNull(vm.estado.value.formulario)
        assertEquals("Pedido creado", vm.estado.value.mensaje)
        coVerify { pedidos.crear("Minimarket", "Bebidas", 3, 12500.0, PrioridadPedido.NORMAL) }
        coVerify(atLeast = 1) { pedidos.pedidos() }
    }

    @Test fun guardarEdicionLlamaAEditar() {
        coEvery { pedidos.editar("PED-101", 5, 12500.0, PrioridadPedido.ALTA) } returns Datos.pedido()
        vm.abrirFormulario(Datos.pedido())
        vm.onCantidad("5")
        vm.guardar()
        assertEquals("Pedido actualizado", vm.estado.value.mensaje)
        coVerify { pedidos.editar("PED-101", 5, 12500.0, PrioridadPedido.ALTA) }
    }

    @Test fun errorAlGuardarMuestraMensaje() {
        coEvery { pedidos.crear(any(), any(), any(), any(), any()) } throws NoAutorizadoException("Tu rol no tiene permiso")
        vm.abrirFormulario()
        vm.onCliente("Minimarket")
        vm.onProducto(Datos.producto)
        vm.onCantidad("3")
        vm.guardar()
        assertEquals("Tu rol no tiene permiso", vm.estado.value.mensaje)
    }

    @Test fun supervisorAvanzaUnPedidoPendiente() {
        coEvery { pedidos.cambiarEstado("PED-101", EstadoPedido.EN_PROCESO) } returns Datos.pedido(estado = EstadoPedido.EN_PROCESO)
        vm.avanzar(Datos.pedido(), PerfilRol.de(Rol.SUPERVISOR))
        coVerify { pedidos.cambiarEstado("PED-101", EstadoPedido.EN_PROCESO) }
    }

    @Test fun vendedorNoPuedeAvanzarEstados() {
        vm.avanzar(Datos.pedido(), PerfilRol.de(Rol.VENDEDOR))
        coVerify(exactly = 0) { pedidos.cambiarEstado(any(), any()) }
    }

    @Test fun cancelarRespetaLosPermisosDelRol() {
        coEvery { pedidos.cambiarEstado("PED-101", EstadoPedido.CANCELADO) } returns Datos.pedido(estado = EstadoPedido.CANCELADO)
        vm.cancelar(Datos.pedido(), PerfilRol.de(Rol.REPARTIDOR))
        coVerify(exactly = 0) { pedidos.cambiarEstado(any(), any()) }
        vm.cancelar(Datos.pedido(), PerfilRol.de(Rol.VENDEDOR))
        coVerify(exactly = 1) { pedidos.cambiarEstado("PED-101", EstadoPedido.CANCELADO) }
    }

    @Test fun eliminarLlamaAlRepositorio() {
        coEvery { pedidos.eliminar("PED-101") } just Runs
        vm.eliminar(Datos.pedido())
        coVerify { pedidos.eliminar("PED-101") }
        assertEquals("Pedido PED-101 eliminado", vm.estado.value.mensaje)
    }

    @Test fun consumirMensajeLoBorra() {
        coEvery { pedidos.pedidos() } throws NoAutorizadoException("x")
        vm.cargar()
        vm.consumirMensaje()
        assertNull(vm.estado.value.mensaje)
    }
}
