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
 * ViewModel da tela de detalhe. Recebe o id do personagem pela factory,
 * que por sua vez recebe o id da rota [br.unaerp.hunterdex.ui.navigation.HunterDetailRoute].
 */
class HunterDetailViewModel(
    private val hunterId: Int,
    private val repository: HunterRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Hunter>>(UiState.Loading)
    val uiState: StateFlow<UiState<Hunter>> = _uiState.asStateFlow()

    init {
        loadHunter()
    }

    fun loadHunter() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                // getHunter devolve Hunter? — tratamos o null como "não encontrado".
                val hunter = repository.getHunter(hunterId)
                if (hunter != null) UiState.Success(hunter) else UiState.Error("Hunter não encontrado.")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UiState.Error("Não foi possível carregar os dados deste hunter.")
            }
        }
    }

    companion object {
        fun factory(hunterId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HunterDexApplication
                HunterDetailViewModel(hunterId, app.hunterRepository)
            }
        }
    }
}
