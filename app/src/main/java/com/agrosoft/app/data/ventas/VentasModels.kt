package com.agrosoft.app.data.ventas

import com.agrosoft.app.data.actividades.SyncState

/** Venta del cultivo tal como la muestra la tarjeta del diseño. */
data class VentaResumen(
    val id: Long,
    val cliente: String,
    /** Fecha y hora ISO. */
    val fecha: String,
    val producto: String,
    val cantidadKg: Double,
    val total: Double,
    val estado: String,
    val syncState: SyncState,
    val syncError: String?,
) {
    /** Registrada en el teléfono: el servidor aún no la tiene. */
    val isLocal: Boolean get() = id < 0
}

/** Una cosecha elegible en "Producto". */
data class CosechaOpcion(
    val id: Long,
    val calidad: String,
    val fechaCosecha: String?,
    val precioSugeridoKg: Double?,
)

data class ClienteOpcion(val id: Long, val nombre: String)

/** Datos que escribe el técnico al registrar una venta. */
data class VentaInput(
    val cultivoId: Long,
    val cosechaId: Long,
    /** Texto con el que se muestra el producto en la lista mientras la venta está pendiente. */
    val producto: String,
    val clienteId: Long,
    val cliente: String,
    val cantidadKg: Double,
    val precioKg: Double,
)

/** Estado con el que nace toda venta: lo calcula el servidor. */
const val ESTADO_VENTA_NUEVA = "pendiente_pago"

internal fun VentaEntity.toResumen() = VentaResumen(
    id = id,
    cliente = cliente,
    fecha = fecha,
    producto = producto,
    cantidadKg = cantidadKg,
    total = total,
    estado = estado,
    syncState = SyncState.valueOf(syncState),
    syncError = syncError,
)
