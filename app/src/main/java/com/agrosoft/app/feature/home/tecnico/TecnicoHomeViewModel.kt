package com.agrosoft.app.feature.home.tecnico

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.agrosoft.app.core.di.AppContainer
import com.agrosoft.app.core.network.ConnectivityMonitor
import com.agrosoft.app.core.session.SessionManager
import com.agrosoft.app.core.session.SessionState
import com.agrosoft.app.data.inicio.InicioRepository
import java.time.LocalDate
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Inicio del técnico: saludo, fecha y las cuatro cifras. Las cifras salen de lo guardado en Room; con internet
 * se actualiza al abrir y al recuperar la conexión.
 */
class TecnicoHomeViewModel(
    sessionManager: SessionManager,
    private val repository: InicioRepository,
    private val connectivity: ConnectivityMonitor,
    today: () -> LocalDate = LocalDate::now,
) : ViewModel() {

    private val name = (sessionManager.state.value as? SessionState.LoggedIn)?.user?.nombre.orEmpty()
    private val date = formatHomeDate(today())
    private var refreshJob: Job? = null

    val uiState: StateFlow<TecnicoHomeUiState> = repository.observe()
        .map { TecnicoHomeUiState(name = name, date = date, summary = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), TecnicoHomeUiState(name = name, date = date))

    init {
        refresh()
        connectivity.online.drop(1).filter { it }.onEach { refresh() }.launchIn(viewModelScope)
    }

    private fun refresh() {
        if (refreshJob?.isActive == true) return
        // Sin conexión no se intenta la llamada: se muestra lo guardado.
        refreshJob = viewModelScope.launch { if (connectivity.isOnline()) repository.refresh() }
    }

    companion object {
        private const val STOP_TIMEOUT_MS = 5_000L

        fun factory(container: AppContainer) = viewModelFactory {
            initializer {
                TecnicoHomeViewModel(container.sessionManager, container.inicioRepository, container.connectivity)
            }
        }
    }
}
