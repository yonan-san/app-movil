package com.agrosoft.app.feature.territorio.cultivo

import com.agrosoft.app.core.permissions.Permiso
import com.agrosoft.app.core.permissions.UserPermissions

/**
 * Qué secciones muestra el cultivo y cómo se abren sus pantallas. Una sección sin enlace (nulo) no se muestra:
 * depende del permiso del usuario, no de su rol.
 */
data class CropSectionLinks(
    /** Actividades (`actividades.ver`). */
    val activities: SectionLink? = null,
    /** Contingencias (`fitosanitario.ver`). */
    val contingencies: SectionLink? = null,
    /** Ventas (`ventas.ver`); el módulo aún no existe y la sección muestra su estado vacío. */
    val showSales: Boolean = false,
    /** Registrar una venta del cultivo (`ventas.crear`); nulo oculta el botón "Nueva venta". */
    val onCreateSale: ((Long) -> Unit)? = null,
    /** Modo del Aprendiz: solo consulta. Se ocultan también "Reintentar" y "Descartar" de los registros rechazados. */
    val readOnly: Boolean = false,
) {
    companion object {
        /**
         * Las secciones que ofrece el cultivo según los permisos. Solo con permiso de crear aparecen "Nueva venta" y
         * "Registrar contingencia"; sin él (y siempre en solo lectura) las tarjetas de contingencia abren su detalle.
         */
        fun from(
            permissions: UserPermissions,
            onCreateSale: (Long) -> Unit,
            onOpenActivity: (Long) -> Unit,
            onOpenContingency: (Long) -> Unit,
            onCreateContingency: (Long) -> Unit,
        ): CropSectionLinks {
            val canRegisterContingency = permissions.can(Permiso.FITOSANITARIO_CREAR)
            return CropSectionLinks(
                readOnly = permissions.readOnly,
                showSales = permissions.can(Permiso.VENTAS_VER),
                onCreateSale = onCreateSale.takeIf { permissions.can(Permiso.VENTAS_CREAR) },
                activities = SectionLink(onOpen = onOpenActivity).takeIf { permissions.can(Permiso.ACTIVIDADES_VER) },
                contingencies = SectionLink(
                    // Quien registra (técnico) no abre detalle: en el diseño solo la consulta lo abre.
                    onOpen = onOpenContingency.takeUnless { canRegisterContingency },
                    onCreate = onCreateContingency.takeIf { canRegisterContingency },
                ).takeIf { permissions.can(Permiso.FITOSANITARIO_VER) },
            )
        }
    }
}

/** Acciones de una sección: abrir un registro (nulo si no se abre) y registrar uno nuevo (nulo si no puede). */
data class SectionLink(
    val onOpen: ((Long) -> Unit)? = null,
    val onCreate: ((Long) -> Unit)? = null,
)
