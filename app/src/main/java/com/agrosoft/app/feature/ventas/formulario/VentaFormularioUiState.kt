package com.agrosoft.app.feature.ventas.formulario

import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.ventas.ClienteOpcion
import com.agrosoft.app.data.ventas.CosechaOpcion

/** Una cosecha elegible con el texto que se muestra en "Producto": "Fríjol · Excelente". */
data class ProductoOpcion(val cosecha: CosechaOpcion, val etiqueta: String)

data class VentaFormularioUiState(
    // Contexto del cultivo (solo lectura), como en el diseño.
    val unidad: String = "",
    val cultivo: String = "",
    val lote: String = "",
    val sublote: String = "",
    val productos: List<ProductoOpcion> = emptyList(),
    val producto: ProductoOpcion? = null,
    val cantidad: String = "",
    val precio: String = "",
    val clientes: List<ClienteOpcion> = emptyList(),
    val cliente: ClienteOpcion? = null,
    val error: UiText? = null,
    val isSaving: Boolean = false,
    val saved: Boolean = false,
)
