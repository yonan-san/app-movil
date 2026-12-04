package com.agrosoft.app

import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.feature.main.MainTab
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** El Aprendiz solo consulta: el modo de solo lectura gana a los permisos que tenga en el servidor. */
class AprendizTest {

    /** Todos los permisos de escritura que el administrador podría haberle dado en la web. */
    private val everything = setOf(
        Permiso.TERRITORIO_VER, Permiso.TERRITORIO_CREAR, Permiso.TERRITORIO_EDITAR,
        Permiso.ACTIVIDADES_VER, Permiso.ACTIVIDADES_CREAR, Permiso.ACTIVIDADES_EDITAR,
        Permiso.FITOSANITARIO_VER, Permiso.FITOSANITARIO_CREAR,
        Permiso.VENTAS_VER, Permiso.VENTAS_CREAR,
        "inventario.ver", "inventario.crear", "inventario.editar", "inventario.eliminar",
    )

    private val writes = everything.filter { !it.endsWith(".ver") }

    @Test
    fun `solo el Aprendiz queda en modo de solo lectura`() {
        assertTrue(AppRole.APRENDIZ.readOnly)
        assertFalse(AppRole.TECNICO.readOnly)
    }

    @Test
    fun `en solo lectura ningun permiso de crear editar o eliminar cuenta aunque el servidor lo de`() {
        val permissions = UserPermissions(everything, readOnly = true)
        writes.forEach { assertFalse("$it no debe concederse al Aprendiz", permissions.can(it)) }
    }

    @Test
    fun `en solo lectura se conservan los permisos de ver de Territorio Actividades y Contingencias`() {
        val permissions = UserPermissions(everything, readOnly = true)
        assertTrue(permissions.can(Permiso.TERRITORIO_VER))
        assertTrue(permissions.can(Permiso.ACTIVIDADES_VER))
        assertTrue(permissions.can(Permiso.FITOSANITARIO_VER))
    }

    @Test
    fun `Ventas no existe en el diseno del Aprendiz y no se muestra aunque tenga ventas ver`() {
        assertFalse(UserPermissions(everything, readOnly = true).can(Permiso.VENTAS_VER))
        assertTrue(UserPermissions(everything).can(Permiso.VENTAS_VER))
    }

    @Test
    fun `el tecnico conserva todos sus permisos`() {
        val permissions = UserPermissions(everything)
        everything.forEach { assertTrue(permissions.can(it)) }
    }

    @Test
    fun `sin permisos cargados no se concede ninguno tambien en solo lectura`() {
        assertFalse(UserPermissions(readOnly = true).can(Permiso.TERRITORIO_VER))
    }

    @Test
    fun `el Aprendiz tiene las mismas tres pestañas del diseno`() {
        val tabs = MainTab.visibleFor(UserPermissions(everything, readOnly = true))
        assertEquals(listOf(MainTab.HOME, MainTab.TERRITORY, MainTab.NOTIFICATIONS), tabs)
    }

    @Test
    fun `sin territorio ver la pestaña Territorio no se ofrece`() {
        val tabs = MainTab.visibleFor(UserPermissions(setOf(Permiso.ACTIVIDADES_VER), readOnly = true))
        assertEquals(listOf(MainTab.HOME, MainTab.NOTIFICATIONS), tabs)
    }
}
