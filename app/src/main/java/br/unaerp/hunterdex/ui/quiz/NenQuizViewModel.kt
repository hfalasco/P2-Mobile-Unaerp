package br.unaerp.hunterdex.ui.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import br.unaerp.hunterdex.HunterDexApplication
import br.unaerp.hunterdex.data.HunterRepository
import br.unaerp.hunterdex.data.NenQuiz
import br.unaerp.hunterdex.data.QuizQuestion
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.data.model.NenType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado do teste: as perguntas (com alternativas embaralhadas) e as respostas dadas até agora. */
data class NenQuizUiState(
    val questions: List<QuizQuestion>,
    val answers: List<NenType> = emptyList(),
) {
    /** Índice da pergunta atual; é igual ao número de respostas já dadas. */
    val currentIndex: Int get() = answers.size
    val currentQuestion: QuizQuestion? get() = questions.getOrNull(currentIndex)

    /** Só existe resultado quando todas as perguntas foram respondidas. */
    val result: NenType? get() = if (answers.size == questions.size) NenQuiz.result(answers) else null
}

class NenQuizViewModel(private val hunterRepository: HunterRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NenQuizUiState(shuffledQuestions()))
    val uiState: StateFlow<NenQuizUiState> = _uiState.asStateFlow()

    private val hunters = MutableStateFlow<List<Hunter>>(emptyList())

    /** Personagens com o mesmo tipo de Nen do resultado. Vazio enquanto o teste não termina. */
    val sameTypeHunters: StateFlow<List<Hunter>> = combine(_uiState, hunters) { state, all ->
        val result = state.result ?: return@combine emptyList()
        all.filter { it.nenType == result }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            hunters.value = try {
                hunterRepository.getHunters()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // A lista de personagens é só um extra no resultado: sem ela o teste continua funcionando.
                emptyList()
            }
        }
    }

    /** Responde a pergunta [questionIndex]. Toques numa pergunta que já foi respondida são ignorados. */
    fun answer(questionIndex: Int, nenType: NenType) {
        _uiState.update { state ->
            if (questionIndex != state.currentIndex || state.currentQuestion == null) {
                state
            } else {
                state.copy(answers = state.answers + nenType)
            }
        }
    }

    /** Volta para a pergunta anterior, desfazendo a última resposta. */
    fun previousQuestion() {
        _uiState.update { it.copy(answers = it.answers.dropLast(1)) }
    }

    fun restart() {
        _uiState.value = NenQuizUiState(shuffledQuestions())
    }

    private fun shuffledQuestions() = NenQuiz.questions.map { it.copy(options = it.options.shuffled()) }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]
                    as HunterDexApplication
                NenQuizViewModel(app.hunterRepository)
            }
        }
    }
}
