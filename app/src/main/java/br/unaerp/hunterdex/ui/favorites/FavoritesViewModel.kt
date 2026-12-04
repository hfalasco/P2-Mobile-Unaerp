package br.unaerp.hunterdex.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.unaerp.hunterdex.HunterDexApplication
import br.unaerp.hunterdex.data.FavoritesRepository
import br.unaerp.hunterdex.data.model.FavoriteHunter
import br.unaerp.hunterdex.ui.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel da tela de favoritos.
 *
 * Junta (combine) a lista vinda do arquivo com um possível erro de leitura
 * e transforma tudo num único [UiState] para a tela.
 */
class FavoritesViewModel(
    private val repository: FavoritesRepository,
) : ViewModel() {

    private val loadError = MutableStateFlow<String?>(null)

    val uiState: StateFlow<UiState<List<FavoriteHunter>>> =
        combine(repository.favorites, loadError) { favorites, error ->
            when {
                error != null -> UiState.Error(error)
                favorites == null -> UiState.Loading
                favorites.isEmpty() -> UiState.Empty
                else -> UiState.Success(favorites.sortedByDescending { it.savedAt })
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UiState.Loading)

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            loadError.value = null
            try {
                repository.load()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                loadError.value = "Não foi possível ler os seus favoritos."
            }
        }
    }

    fun removeFavorite(favorite: FavoriteHunter) {
        viewModelScope.launch {
            _message.value = try {
                repository.remove(favorite.id)
                "${favorite.name} foi removido dos favoritos"
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                "Não foi possível remover o favorito."
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HunterDexApplication
                FavoritesViewModel(app.favoritesRepository)
            }
        }
    }
}
