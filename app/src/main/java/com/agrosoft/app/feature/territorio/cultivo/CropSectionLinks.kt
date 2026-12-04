package com.agrosoft.app.feature.territorio.cultivo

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
)

/** Acciones de una sección: abrir un registro (nulo si no se abre) y registrar uno nuevo (nulo si no puede). */
data class SectionLink(
    val onOpen: ((Long) -> Unit)? = null,
    val onCreate: ((Long) -> Unit)? = null,
)
