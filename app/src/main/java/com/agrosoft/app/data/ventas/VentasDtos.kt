package com.agrosoft.app.data.ventas

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

// Solo se leen los campos que usa la pantalla. Los números pueden llegar como número o como texto
// (columnas decimales), por eso son JsonPrimitive.

@Serializable
data class VentaDetalleDto(
    val loteProduccionId: Long? = null,
    val cultivoId: Long? = null,
    val producto: String? = null,
    val cantidadKg: JsonPrimitive? = null,
    val precioUnitarioKg: JsonPrimitive? = null,
    val precioTotal: JsonPrimitive? = null,
)

@Serializable
data class VentaDto(
    val id: Long,
    /** Fecha y hora ISO de la venta. */
    val fecha: String? = null,
    val clienteId: Long? = null,
    val cliente: String? = null,
    val total: JsonPrimitive? = null,
    /** `pendiente_pago`, `pago_parcial`, `pagada` o `anulada`. */
    val estado: String? = null,
    val detalles: List<VentaDetalleDto> = emptyList(),
)

@Serializable
data class ClienteDto(
    val id: Long,
    val nombre: String,
)

@Serializable
data class CosechaDto(
    val id: Long,
    val cultivoId: Long,
    val calidad: String? = null,
    val fechaCosecha: String? = null,
    val stockDisponibleKg: JsonPrimitive? = null,
    val precioSugeridoKg: JsonPrimitive? = null,
)

@Serializable
data class LineaVentaBody(
    val loteProduccionId: Long,
    val cantidadKg: Double,
    val precioUnitarioKg: Double,
)

/**
 * Cuerpo de `POST /ventas`. El estado, los totales y la factura los calcula el servidor: la venta siempre
 * nace "pendiente de pago". Los campos nulos se omiten (el backend rechaza `null`).
 */
@Serializable
data class CrearVentaBody(
    /** Fecha y hora ISO. */
    val fecha: String,
    val clienteId: Long,
    val detalles: List<LineaVentaBody>,
)
