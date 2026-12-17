package com.example.insertcode_grupojm.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresTest {
    @Test fun correoValidoNoTieneError() = assertNull(Validadores.correo("mely@duocuc.cl"))
    @Test fun correoVacioTieneError() = assertEquals("Ingresa tu correo", Validadores.correo(" "))
    @Test fun correoSinArrobaTieneError() = assertEquals("Correo no válido", Validadores.correo("mely.duocuc.cl"))

    @Test fun claveCortaTieneError() = assertEquals("Mínimo 6 caracteres", Validadores.clave("123"))
    @Test fun claveVaciaTieneError() = assertNotNull(Validadores.clave(""))
    @Test fun claveValidaNoTieneError() = assertNull(Validadores.clave("123456"))

    @Test fun confirmacionIgualEsValida() = assertNull(Validadores.confirmarClave("123456", "123456"))
    @Test fun confirmacionDistintaTieneError() = assertEquals("Las contraseñas no coinciden", Validadores.confirmarClave("123456", "654321"))
    @Test fun confirmacionVaciaTieneError() = assertEquals("Repite la contraseña", Validadores.confirmarClave("123456", ""))

    @Test fun nombreCortoTieneError() = assertNotNull(Validadores.nombre("A"))
    @Test fun nombreValidoNoTieneError() = assertNull(Validadores.nombre("Ana"))

    @Test fun telefonoVacioEsValido() = assertNull(Validadores.telefono(""))
    @Test fun telefonoValidoEsValido() = assertNull(Validadores.telefono("+56911112222"))
    @Test fun telefonoConLetrasTieneError() = assertNotNull(Validadores.telefono("abc12345"))

    @Test fun codigoDeSeisDigitosEsValido() = assertNull(Validadores.codigo("123456"))
    @Test fun codigoCortoTieneError() = assertNotNull(Validadores.codigo("123"))

    @Test fun cantidadValida() = assertNull(Validadores.cantidad("5"))
    @Test fun cantidadCeroTieneError() = assertEquals("La cantidad debe ser mayor que 0", Validadores.cantidad("0"))
    @Test fun cantidadTextoTieneError() = assertEquals("Ingresa una cantidad válida", Validadores.cantidad("x"))

    @Test fun precioValido() = assertNull(Validadores.precio("1500.5"))
    @Test fun precioConComaEsValido() = assertNull(Validadores.precio("1500,5"))
    @Test fun precioNegativoTieneError() = assertNotNull(Validadores.precio("-3"))
    @Test fun precioTextoTieneError() = assertNotNull(Validadores.precio("abc"))

    @Test fun stockCeroEsValido() = assertNull(Validadores.stock("0"))
    @Test fun stockNegativoTieneError() = assertNotNull(Validadores.stock("-1"))
    @Test fun stockTextoTieneError() = assertNotNull(Validadores.stock("x"))

    @Test fun skuValido() = assertNull(Validadores.sku("BEB-001"))
    @Test fun skuInvalido() = assertNotNull(Validadores.sku("a b"))

    @Test fun obligatorioVacioTieneError() = assertEquals("Selecciona un cliente", Validadores.obligatorio("", "un cliente"))
    @Test fun obligatorioConValorEsValido() = assertNull(Validadores.obligatorio("Ana", "un cliente"))

    @Test fun hostValido() = assertNull(Validadores.host("192.168.1.20"))
    @Test fun hostConPuertoTieneError() = assertNotNull(Validadores.host("192.168.1.20:8081"))
    @Test fun hostVacioTieneError() = assertNotNull(Validadores.host(""))
}
