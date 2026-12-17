package com.example.insertcode_grupojm.model

enum class Permiso {
    VER_PEDIDOS, CREAR_PEDIDO, EDITAR_PEDIDO, ELIMINAR_PEDIDO, CANCELAR_PEDIDO,
    AVANZAR_ESTADO, GESTIONAR_CATALOGO, GESTIONAR_USUARIOS, VER_RUTA, REGISTRAR_ENTREGA
}

// Clase base abstracta: cada rol HEREDA de ella y SOBRESCRIBE (polimorfismo) los permisos
// y la regla de cambio de estado. La UI solo habla con PerfilRol, nunca pregunta "if rol == X".
abstract class PerfilRol(val rol: Rol) {
    abstract val permisos: Set<Permiso>
    abstract val descripcion: String

    // Estado al que este rol puede mover un pedido (null si no puede avanzarlo).
    abstract fun siguienteEstado(actual: EstadoPedido): EstadoPedido?

    fun puede(permiso: Permiso): Boolean = permiso in permisos

    fun puedeCancelar(actual: EstadoPedido): Boolean =
        puede(Permiso.CANCELAR_PEDIDO) && !actual.cerrado

    companion object {
        fun de(rol: Rol): PerfilRol = when (rol) {
            Rol.ADMIN -> PerfilAdministrador()
            Rol.SUPERVISOR -> PerfilSupervisor()
            Rol.VENDEDOR -> PerfilVendedor()
            Rol.REPARTIDOR -> PerfilRepartidor()
        }
    }
}

private fun avanceCompleto(actual: EstadoPedido): EstadoPedido? = when (actual) {
    EstadoPedido.PENDIENTE -> EstadoPedido.EN_PROCESO
    EstadoPedido.EN_PROCESO -> EstadoPedido.DESPACHADO
    EstadoPedido.DESPACHADO -> EstadoPedido.ENTREGADO
    else -> null
}

class PerfilAdministrador : PerfilRol(Rol.ADMIN) {
    override val permisos = Permiso.entries.toSet()
    override val descripcion = "Control total: usuarios, catálogo, pedidos y rutas."
    override fun siguienteEstado(actual: EstadoPedido) = avanceCompleto(actual)
}

class PerfilSupervisor : PerfilRol(Rol.SUPERVISOR) {
    override val permisos = setOf(
        Permiso.VER_PEDIDOS, Permiso.CREAR_PEDIDO, Permiso.EDITAR_PEDIDO, Permiso.ELIMINAR_PEDIDO,
        Permiso.CANCELAR_PEDIDO, Permiso.AVANZAR_ESTADO, Permiso.VER_RUTA
    )
    override val descripcion = "Supervisa pedidos: los aprueba, despacha o cancela."
    override fun siguienteEstado(actual: EstadoPedido) = when (actual) {
        EstadoPedido.PENDIENTE -> EstadoPedido.EN_PROCESO
        EstadoPedido.EN_PROCESO -> EstadoPedido.DESPACHADO
        else -> null
    }
}

class PerfilVendedor : PerfilRol(Rol.VENDEDOR) {
    override val permisos = setOf(
        Permiso.VER_PEDIDOS, Permiso.CREAR_PEDIDO, Permiso.EDITAR_PEDIDO, Permiso.CANCELAR_PEDIDO, Permiso.VER_RUTA
    )
    override val descripcion = "Registra y edita sus pedidos. No cambia estados logísticos."
    override fun siguienteEstado(actual: EstadoPedido): EstadoPedido? = null
}

class PerfilRepartidor : PerfilRol(Rol.REPARTIDOR) {
    override val permisos = setOf(Permiso.VER_PEDIDOS, Permiso.VER_RUTA, Permiso.AVANZAR_ESTADO, Permiso.REGISTRAR_ENTREGA)
    override val descripcion = "Ve su ruta y marca las entregas realizadas."
    override fun siguienteEstado(actual: EstadoPedido) =
        if (actual == EstadoPedido.DESPACHADO) EstadoPedido.ENTREGADO else null
}
