package br.unaerp.hunterdex.ui.hunters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.unaerp.hunterdex.HunterDexApplication
import br.unaerp.hunterdex.data.FavoritesRepository
import br.unaerp.hunterdex.data.HunterRepository
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.ui.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel da tela de detalhe. Recebe o id do personagem pela factory,
 * que por sua vez recebe o id da rota [br.unaerp.hunterdex.ui.navigation.HunterDetailRoute].
 */
class HunterDetailViewModel(
    private val hunterId: Int,
    private val hunterRepository: HunterRepository,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState<Hunter>>(UiState.Loading)
    val uiState: StateFlow<UiState<Hunter>> = _uiState.asStateFlow()

    /** Se o personagem está nos favoritos. Atualiza sozinho quando o arquivo de favoritos muda. */
    val isFavorite: StateFlow<Boolean> = favoritesRepository.favorites
        .map { favorites -> favorites.orEmpty().any { it.id == hunterId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    /** Mensagem curta exibida num Snackbar (ex.: "Adicionado aos favoritos"). */
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadHunter()
        viewModelScope.launch {
            try {
                favoritesRepository.load()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _message.value = "Não foi possível ler os favoritos."
            }
        }
    }

    fun loadHunter() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = try {
                // getHunter devolve Hunter? — tratamos o null como "não encontrado".
                val hunter = hunterRepository.getHunter(hunterId)
                if (hunter != null) UiState.Success(hunter) else UiState.Error("Hunter não encontrado.")
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UiState.Error("Não foi possível carregar os dados deste hunter.")
            }
        }
    }

    fun toggleFavorite() {
        val hunter = (_uiState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _message.value = try {
                val added = favoritesRepository.toggle(hunter)
                if (added) "${hunter.name} foi adicionado aos favoritos" else "${hunter.name} foi removido dos favoritos"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Não foi possível salvar o favorito."
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    companion object {
        fun factory(hunterId: Int): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HunterDexApplication
                HunterDetailViewModel(hunterId, app.hunterRepository, app.favoritesRepository)
            }
        }
    }
}
