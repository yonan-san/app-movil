package com.agrosoft.app.feature.ventas.formulario

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.R
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.ui.UiText
import com.agrosoft.app.data.territorio.TerritorioRepository
import com.agrosoft.app.data.territorio.cultivoDetalle
import com.agrosoft.app.data.ventas.ClienteOpcion
import com.agrosoft.app.data.ventas.CosechaOpcion
import com.agrosoft.app.data.ventas.VentaInput
import com.agrosoft.app.data.ventas.VentasRepository
import com.agrosoft.app.feature.territorio.formatDate
import com.agrosoft.app.feature.ventas.parseDecimal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Registrar una venta del cultivo [cultivoId]. Guarda siempre en el teléfono y deja el envío en la cola:
 * funciona igual con y sin internet. Producto y Cliente salen de lo guardado (cosechas del cultivo y clientes),
 * así que los selectores también funcionan sin conexión. La venta nace "pendiente de pago": el estado lo
 * calcula el servidor.
 */
class VentaFormularioViewModel(
    private val repository: VentasRepository,
    private val territorio: TerritorioRepository,
    private val cultivoId: Long,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VentaFormularioUiState())
    val uiState: StateFlow<VentaFormularioUiState> = _uiState.asStateFlow()

    private var cultivoNombre = ""
    private var cosechas: List<CosechaOpcion> = emptyList()

    init {
        viewModelScope.launch { loadContext() }
        repository.observeClientes().onEach { list ->
            _uiState.update { it.copy(clientes = list, cliente = list.firstOrNull { c -> c.id == it.cliente?.id }) }
        }.launchIn(viewModelScope)
        repository.observeCosechas(cultivoId).onEach { list ->
            cosechas = list
            rebuildProductos()
        }.launchIn(viewModelScope)
    }

    /** Arma las opciones de "Producto" con las cosechas guardadas y el nombre del cultivo, llegue lo que llegue primero. */
    private fun rebuildProductos() {
        _uiState.update { state ->
            val options = cosechas.toOptions(cultivoNombre)
            state.copy(productos = options, producto = options.firstOrNull { o -> o.cosecha.id == state.producto?.cosecha?.id })
        }
    }

    private suspend fun loadContext() {
        val crop = territorio.snapshot.first().cultivoDetalle(cultivoId) ?: return
        cultivoNombre = crop.nombre
        _uiState.update {
            it.copy(
                unidad = crop.unidad,
                cultivo = crop.nombre,
                lote = crop.lote,
                sublote = crop.sublote.orEmpty(),
            )
        }
        rebuildProductos()
    }

    fun onProductoChange(value: ProductoOpcion) = change { copy(producto = value) }
    fun onCantidadChange(value: String) = change { copy(cantidad = value) }
    fun onPrecioChange(value: String) = change { copy(precio = value) }
    fun onClienteChange(value: ClienteOpcion) = change { copy(cliente = value) }

    private fun change(block: VentaFormularioUiState.() -> VentaFormularioUiState) {
        _uiState.update { it.block().copy(error = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return
        val error = validate(state)
        if (error != null) {
            _uiState.update { it.copy(error = UiText.Resource(error)) }
            return
        }
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            val producto = requireNotNull(state.producto)
            val cliente = requireNotNull(state.cliente)
            val id = repository.create(
                VentaInput(
                    cultivoId = cultivoId,
                    cosechaId = producto.cosecha.id,
                    producto = producto.etiqueta,
                    clienteId = cliente.id,
                    cliente = cliente.nombre,
                    cantidadKg = requireNotNull(parseDecimal(state.cantidad)),
                    precioKg = requireNotNull(parseDecimal(state.precio)),
                ),
            )
            _uiState.update {
                if (id != null) it.copy(isSaving = false, saved = true)
                else it.copy(isSaving = false, error = UiText.Resource(R.string.sale_form_save_failed))
            }
        }
    }

    private fun validate(state: VentaFormularioUiState): Int? = when {
        state.producto == null -> R.string.sale_form_error_product
        (parseDecimal(state.cantidad) ?: 0.0) < MIN_KG -> R.string.sale_form_error_quantity
        (parseDecimal(state.precio) ?: 0.0) <= 0.0 -> R.string.sale_form_error_price
        state.cliente == null -> R.string.sale_form_error_client
        else -> null
    }

    companion object {
        /** Cantidad mínima del diseño (0,1 kg). */
        private const val MIN_KG = 0.1

        /** "Fríjol · Excelente"; si dos cosechas se verían igual se agrega la fecha para distinguirlas. */
        internal fun List<CosechaOpcion>.toOptions(cultivo: String): List<ProductoOpcion> {
            val base = map { c ->
                val quality = c.calidad.replaceFirstChar { it.uppercase() }
                c to listOf(cultivo, quality).filter { it.isNotBlank() }.joinToString(" · ")
            }
            return base.map { (c, label) ->
                val repeated = base.count { it.second == label } > 1
                val date = formatDate(c.fechaCosecha)
                ProductoOpcion(c, if (repeated && date != null) "$label · $date" else label)
            }
        }

        fun factory(container: AppContainer, cultivoId: Long) = viewModelFactory {
            initializer { VentaFormularioViewModel(container.ventasRepository, container.territorioRepository, cultivoId) }
        }
    }
}
