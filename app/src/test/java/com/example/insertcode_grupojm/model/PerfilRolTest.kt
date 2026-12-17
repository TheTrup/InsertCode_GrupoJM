package com.example.insertcode_grupojm.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfilRolTest {
    @Test fun fabricaDevuelveLaSubclaseCorrecta() {
        assertTrue(PerfilRol.de(Rol.ADMIN) is PerfilAdministrador)
        assertTrue(PerfilRol.de(Rol.SUPERVISOR) is PerfilSupervisor)
        assertTrue(PerfilRol.de(Rol.VENDEDOR) is PerfilVendedor)
        assertTrue(PerfilRol.de(Rol.REPARTIDOR) is PerfilRepartidor)
    }

    @Test fun cadaPerfilGuardaSuRol() {
        Rol.entries.forEach { assertEquals(it, PerfilRol.de(it).rol) }
    }

    @Test fun adminTieneTodosLosPermisos() {
        assertEquals(Permiso.entries.toSet(), PerfilRol.de(Rol.ADMIN).permisos)
    }

    @Test fun soloAdminGestionaUsuariosYCatalogo() {
        Rol.entries.forEach { rol ->
            val esAdmin = rol == Rol.ADMIN
            assertEquals(esAdmin, PerfilRol.de(rol).puede(Permiso.GESTIONAR_USUARIOS))
            assertEquals(esAdmin, PerfilRol.de(rol).puede(Permiso.GESTIONAR_CATALOGO))
        }
    }

    // Polimorfismo: la misma llamada produce resultados distintos según el rol
    @Test fun siguienteEstadoDependeDelRol() {
        val pendiente = EstadoPedido.PENDIENTE
        assertEquals(EstadoPedido.EN_PROCESO, PerfilRol.de(Rol.ADMIN).siguienteEstado(pendiente))
        assertEquals(EstadoPedido.EN_PROCESO, PerfilRol.de(Rol.SUPERVISOR).siguienteEstado(pendiente))
        assertNull(PerfilRol.de(Rol.VENDEDOR).siguienteEstado(pendiente))
        assertNull(PerfilRol.de(Rol.REPARTIDOR).siguienteEstado(pendiente))
    }

    @Test fun repartidorSoloEntregaPedidosDespachados() {
        val r = PerfilRol.de(Rol.REPARTIDOR)
        assertEquals(EstadoPedido.ENTREGADO, r.siguienteEstado(EstadoPedido.DESPACHADO))
        assertNull(r.siguienteEstado(EstadoPedido.EN_PROCESO))
    }

    @Test fun supervisorNoEntregaPedidos() {
        assertNull(PerfilRol.de(Rol.SUPERVISOR).siguienteEstado(EstadoPedido.DESPACHADO))
    }

    @Test fun adminRecorreTodoElFlujo() {
        val a = PerfilRol.de(Rol.ADMIN)
        assertEquals(EstadoPedido.DESPACHADO, a.siguienteEstado(EstadoPedido.EN_PROCESO))
        assertEquals(EstadoPedido.ENTREGADO, a.siguienteEstado(EstadoPedido.DESPACHADO))
        assertNull(a.siguienteEstado(EstadoPedido.ENTREGADO))
        assertNull(a.siguienteEstado(EstadoPedido.CANCELADO))
    }

    @Test fun cancelarSoloSiElRolPuedeYElPedidoEstaAbierto() {
        assertTrue(PerfilRol.de(Rol.VENDEDOR).puedeCancelar(EstadoPedido.PENDIENTE))
        assertFalse(PerfilRol.de(Rol.VENDEDOR).puedeCancelar(EstadoPedido.ENTREGADO))
        assertFalse(PerfilRol.de(Rol.REPARTIDOR).puedeCancelar(EstadoPedido.PENDIENTE))
    }

    @Test fun cadaPerfilTieneDescripcion() {
        Rol.entries.forEach { assertTrue(PerfilRol.de(it).descripcion.isNotBlank()) }
    }

    @Test fun estadosYPrioridadesSeConvierten() {
        assertEquals(EstadoPedido.ENTREGADO, EstadoPedido.desde("ENTREGADO"))
        assertEquals(EstadoPedido.PENDIENTE, EstadoPedido.desde("raro"))
        assertEquals(PrioridadPedido.ALTA, PrioridadPedido.desde("ALTA"))
        assertEquals(PrioridadPedido.NORMAL, PrioridadPedido.desde("raro"))
        assertEquals(EstadoEntrega.EN_RUTA, EstadoEntrega.desde("EN_RUTA"))
        assertEquals(EstadoEntrega.PENDIENTE, EstadoEntrega.desde("raro"))
        assertTrue(EstadoPedido.CANCELADO.cerrado)
        assertFalse(EstadoPedido.EN_PROCESO.cerrado)
    }

    @Test fun precioUnitarioSeCalculaDelTotal() {
        val p = com.example.insertcode_grupojm.Datos.pedido()
        assertEquals(12500.0, p.precioUnitario, 0.001)
        assertEquals(0.0, p.copy(cantidad = 0).precioUnitario, 0.0)
    }
}
