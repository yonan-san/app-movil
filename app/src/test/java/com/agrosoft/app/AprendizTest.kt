package com.agrosoft.app

import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions
import com.agrosoft.app.core.navigation.AppRoutes
import com.agrosoft.app.core.session.AppRole
import com.agrosoft.app.core.ui.components.SyncBarTone
import com.agrosoft.app.core.ui.theme.Amber300
import com.agrosoft.app.core.ui.theme.Amber50
import com.agrosoft.app.core.ui.theme.Amber800
import com.agrosoft.app.core.ui.theme.Orange200
import com.agrosoft.app.core.ui.theme.Orange50
import com.agrosoft.app.core.ui.theme.Orange800
import com.agrosoft.app.feature.main.MainTab
import com.agrosoft.app.feature.territorio.cultivo.CropSectionLinks
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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

    private fun links(permissions: UserPermissions) = CropSectionLinks.from(
        permissions = permissions,
        onCreateSale = {},
        onOpenActivity = {},
        onOpenContingency = {},
        onCreateContingency = {},
    )

    @Test
    fun `el cultivo del Aprendiz no ofrece ninguna accion de crear aunque tenga todos los permisos`() {
        val aprendiz = links(UserPermissions(everything, readOnly = true))
        assertTrue(aprendiz.readOnly)
        assertFalse("Ventas no existe para el Aprendiz", aprendiz.showSales)
        assertNull("sin Nueva venta", aprendiz.onCreateSale)
        assertNull("sin Registrar contingencia", aprendiz.contingencies?.onCreate)
        assertNull("las actividades no se registran", aprendiz.activities?.onCreate)
    }

    @Test
    fun `el cultivo del Aprendiz ofrece Actividades y Contingencias y sus tarjetas se abren`() {
        val aprendiz = links(UserPermissions(everything, readOnly = true))
        assertNotNull(aprendiz.activities?.onOpen)
        assertNotNull("la tarjeta de contingencia abre su detalle", aprendiz.contingencies?.onOpen)
    }

    @Test
    fun `el cultivo del tecnico si conserva Nueva venta y Registrar contingencia`() {
        val tecnico = links(UserPermissions(everything))
        assertFalse(tecnico.readOnly)
        assertTrue(tecnico.showSales)
        assertNotNull(tecnico.onCreateSale)
        assertNotNull(tecnico.contingencies?.onCreate)
        assertNull("el tecnico no abre detalle de contingencia", tecnico.contingencies?.onOpen)
    }

    @Test
    fun `el aviso de sincronizacion del Aprendiz es naranja y el del tecnico ambar, como el diseño`() {
        assertEquals(Orange50, SyncBarTone.Orange.background)
        assertEquals(Orange200, SyncBarTone.Orange.border)
        assertEquals(Orange800, SyncBarTone.Orange.content)
        assertEquals(Amber50, SyncBarTone.Amber.background)
        assertEquals(Amber300, SyncBarTone.Amber.border)
        assertEquals(Amber800, SyncBarTone.Amber.content)
    }

    @Test
    fun `el rol APRENDIZ del backend se reconoce y lleva a la pantalla principal del Aprendiz`() {
        // El backend (`RolNombre.APRENDIZ`) devuelve exactamente "APRENDIZ" en el login y en /permisos/mios.
        assertEquals(AppRole.APRENDIZ, AppRole.fromApi("APRENDIZ"))
        assertEquals(AppRoutes.HOME_APRENDIZ, AppRoutes.home(AppRole.APRENDIZ))
        assertEquals(AppRoutes.HOME_TECNICO, AppRoutes.home(AppRole.TECNICO))
    }

    @Test
    fun `el Administrador y los roles desconocidos no entran a la movil`() {
        assertNull(AppRole.fromApi("ADMINISTRADOR"))
        assertNull(AppRole.fromApi(null))
    }
}
