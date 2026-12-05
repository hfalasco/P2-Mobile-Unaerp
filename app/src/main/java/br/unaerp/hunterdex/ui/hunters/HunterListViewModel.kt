package br.unaerp.hunterdex.ui.hunters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.unaerp.hunterdex.HunterDexApplication
import br.unaerp.hunterdex.data.HunterRepository
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.data.model.NenType
import br.unaerp.hunterdex.ui.UiState
import java.text.Normalizer
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel da lista de hunters.
 *
 * Guarda a lista completa carregada do repositório, o texto da busca e o tipo de Nen
 * selecionado. O [uiState] combina os três com `combine`, então qualquer mudança
 * na busca ou no filtro gera a lista filtrada de novo automaticamente.
 */
class HunterListViewModel(
    private val repository: HunterRepository,
) : ViewModel() {

    /** Resultado do carregamento, sem nenhum filtro aplicado. */
    private val loadState = MutableStateFlow<UiState<List<Hunter>>>(UiState.Loading)

    // A busca fica num StateFlow próprio, atualizado na hora, para o TextField não "perder" letras.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    /** Tipo de Nen escolhido nos chips. `null` significa "Todos". */
    private val _selectedNen = MutableStateFlow<NenType?>(null)
    val selectedNen: StateFlow<NenType?> = _selectedNen.asStateFlow()

    /**
     * Estado exibido pela tela. Em [UiState.Success] a lista já vem filtrada e pode estar
     * vazia (nenhum resultado para a busca); [UiState.Empty] fica só para quando não há
     * nenhum hunter cadastrado.
     */
    val uiState: StateFlow<UiState<List<Hunter>>> =
        combine(loadState, _query, _selectedNen) { state, query, nen ->
            when (state) {
                is UiState.Success -> UiState.Success(state.data.filterBy(query, nen))
                else -> state
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading,
        )

    init {
        loadHunters()
    }

    fun loadHunters() {
        viewModelScope.launch {
            loadState.value = UiState.Loading
            loadState.value = try {
                val hunters = repository.getHunters()
                if (hunters.isEmpty()) UiState.Empty else UiState.Success(hunters)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                UiState.Error("Não foi possível carregar os hunters.")
            }
        }
    }

    fun onQueryChange(query: String) {
        _query.value = query
    }

    /** Seleciona o tipo de Nen; `null` volta para "Todos". */
    fun onNenSelected(nenType: NenType?) {
        _selectedNen.value = nenType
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

/**
 * Filtra pelo tipo de Nen e pelo texto digitado. A busca olha o nome e a afiliação,
 * sem diferenciar maiúsculas de minúsculas nem acentos ("netero" encontra "Netero").
 */
internal fun List<Hunter>.filterBy(query: String, nenType: NenType?): List<Hunter> {
    val term = query.trim().normalizedForSearch()
    return filter { hunter ->
        val matchesNen = nenType == null || hunter.nenType == nenType
        val matchesQuery = term.isEmpty() ||
            hunter.name.normalizedForSearch().contains(term) ||
            hunter.affiliation?.normalizedForSearch()?.contains(term) == true
        matchesNen && matchesQuery
    }
}

/** Remove acentos e deixa em minúsculas. */
private fun String.normalizedForSearch(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(Regex("\\p{Mn}+"), "")
        .lowercase()
