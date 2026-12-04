package com.agrosoft.app.feature.ventas.formulario

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.agrosoft.app.R
import com.agrosoft.app.core.di.LocalAppContainer
import com.agrosoft.app.core.ui.asString
import com.agrosoft.app.core.ui.components.AgrosoftButton
import com.agrosoft.app.core.ui.components.AgrosoftCard
import com.agrosoft.app.core.ui.components.AgrosoftContextCard
import com.agrosoft.app.core.ui.components.AgrosoftDropdownField
import com.agrosoft.app.core.ui.components.AgrosoftOutlinedButton
import com.agrosoft.app.core.ui.components.AgrosoftScreenHeader
import com.agrosoft.app.core.ui.components.AgrosoftTextField
import com.agrosoft.app.core.ui.components.ErrorMessage
import com.agrosoft.app.core.ui.theme.AgrosoftDimens
import com.agrosoft.app.core.ui.theme.AgrosoftTheme
import com.agrosoft.app.core.ui.theme.Slate200
import com.agrosoft.app.core.ui.theme.Slate600
import com.agrosoft.app.data.ventas.ClienteOpcion

/** Contenido de la ventana "Nueva venta" del cultivo [cultivoId]; la ruta de navegación es un diálogo, como en el diseño. */
@Composable
fun VentaFormularioScreen(
    cultivoId: Long,
    onCancel: () -> Unit,
    onSaved: () -> Unit,
    viewModel: VentaFormularioViewModel = viewModel(
        key = "venta-form-$cultivoId",
        factory = VentaFormularioViewModel.factory(LocalAppContainer.current, cultivoId),
    ),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(uiState.saved) { if (uiState.saved) onSaved() }

    VentaFormularioContent(
        uiState = uiState,
        onCancel = onCancel,
        onProducto = viewModel::onProductoChange,
        onCantidad = viewModel::onCantidadChange,
        onPrecio = viewModel::onPrecioChange,
        onCliente = viewModel::onClienteChange,
        onSave = viewModel::save,
    )
}

@Composable
private fun VentaFormularioContent(
    uiState: VentaFormularioUiState,
    onCancel: () -> Unit,
    onProducto: (ProductoOpcion) -> Unit,
    onCantidad: (String) -> Unit,
    onPrecio: (String) -> Unit,
    onCliente: (ClienteOpcion) -> Unit,
    onSave: () -> Unit,
) {
    Box(modifier = Modifier.fillMaxWidth().padding(AgrosoftDimens.SpaceScreen), contentAlignment = Alignment.Center) {
        AgrosoftCard(
            modifier = Modifier
                .widthIn(max = FORM_MAX_WIDTH)
                .heightIn(max = FORM_MAX_HEIGHT)
                .verticalScroll(rememberScrollState()),
        ) {
            AgrosoftScreenHeader(
                compact = true,
                title = stringResource(R.string.sales_new),
                subtitle = stringResource(R.string.sale_form_subtitle),
            )
            AgrosoftContextCard(
                title = stringResource(R.string.contingency_context_title),
                items = listOf(
                    stringResource(R.string.contingency_unit) to uiState.unidad,
                    stringResource(R.string.contingency_crop) to uiState.cultivo,
                    stringResource(R.string.contingency_lot) to uiState.lote,
                    stringResource(R.string.contingency_sublot) to uiState.sublote.ifBlank { stringResource(R.string.contingency_no_sublot) },
                ),
            )
            AgrosoftDropdownField(
                label = stringResource(R.string.sale_form_product),
                leadingIcon = null,
                options = uiState.productos,
                selectedOption = uiState.producto,
                optionLabel = { it.etiqueta },
                onOptionSelected = onProducto,
                placeholder = stringResource(R.string.sale_form_product_placeholder),
            )
            AgrosoftTextField(
                value = uiState.cantidad,
                onValueChange = onCantidad,
                label = stringResource(R.string.sale_form_quantity),
                leadingIcon = null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            AgrosoftTextField(
                value = uiState.precio,
                onValueChange = onPrecio,
                label = stringResource(R.string.sale_form_price),
                leadingIcon = null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            )
            AgrosoftDropdownField(
                label = stringResource(R.string.sale_form_client),
                leadingIcon = null,
                options = uiState.clientes,
                selectedOption = uiState.cliente,
                optionLabel = { it.nombre },
                onOptionSelected = onCliente,
                placeholder = stringResource(R.string.sale_form_client_placeholder),
            )
            // Como en la web: el estado es fijo y no se envía; el servidor calcula "Pendiente de pago".
            val pendingPayment = stringResource(R.string.sale_status_pending_payment)
            AgrosoftDropdownField(
                label = stringResource(R.string.sale_form_status),
                leadingIcon = null,
                options = listOf(pendingPayment),
                selectedOption = pendingPayment,
                optionLabel = { it },
                onOptionSelected = {},
                enabled = false,
            )
            uiState.error?.let { ErrorMessage(it.asString()) }
            // "Cancelar" y "Guardar venta" en una fila, con la proporción del diseño (1 a 1,2).
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AgrosoftDimens.SpaceSm)) {
                AgrosoftOutlinedButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onCancel,
                    contentColor = Slate600,
                    borderColor = Slate200,
                    modifier = Modifier.weight(1f),
                )
                AgrosoftButton(
                    text = stringResource(R.string.sale_form_save),
                    onClick = onSave,
                    isLoading = uiState.isSaving,
                    enabled = !uiState.isSaving,
                    modifier = Modifier.weight(1.2f),
                )
            }
        }
    }
}

private val FORM_MAX_WIDTH = 430.dp
private val FORM_MAX_HEIGHT = 640.dp

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun VentaFormularioContentPreview() {
    AgrosoftTheme {
        VentaFormularioContent(
            uiState = VentaFormularioUiState(unidad = "Pancoger", cultivo = "Fríjol", lote = "Lote 1", sublote = "Sublote 1A"),
            onCancel = {}, onProducto = {}, onCantidad = {}, onPrecio = {}, onCliente = {}, onSave = {},
        )
    }
}
