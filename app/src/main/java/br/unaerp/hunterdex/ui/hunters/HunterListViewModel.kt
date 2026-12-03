package br.unaerp.hunterdex.ui.hunters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.unaerp.hunterdex.HunterDexApplication
import br.unaerp.hunterdex.data.HunterRepository
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.ui.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel da lista de hunters.
 *
 * Expõe o estado da tela como [StateFlow] e carrega os dados numa coroutine
 * presa ao [viewModelScope], que é cancelada automaticamente quando a tela sai da pilha.
 */
class HunterListViewModel(
    private val repository: HunterRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<List<Hunter>>>(UiState.Loading)
    val uiState: StateFlow<UiState<List<Hunter>>> = _uiState.asStateFlow()

    init {
        loadHunters()
    }

    fun loadHunters() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                val hunters = repository.getHunters()
                if (hunters.isEmpty()) UiState.Empty else UiState.Success(hunters)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UiState.Error("Não foi possível carregar os hunters.")
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HunterDexApplication
                HunterListViewModel(app.hunterRepository)
            }
        }
    }
}
