package br.unaerp.hunterdex.ui.quiz

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.unaerp.hunterdex.R
import br.unaerp.hunterdex.data.NenQuiz
import br.unaerp.hunterdex.data.QuizQuestion
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.data.model.NenType
import br.unaerp.hunterdex.ui.components.HunterAvatar
import br.unaerp.hunterdex.ui.components.NenHexagon
import br.unaerp.hunterdex.ui.theme.HunterDexTheme
import br.unaerp.hunterdex.ui.theme.color

@Composable
fun NenQuizScreen(
    viewModel: NenQuizViewModel,
    onBack: () -> Unit,
    onHunterClick: (Int) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sameTypeHunters by viewModel.sameTypeHunters.collectAsStateWithLifecycle()

    NenQuizContent(
        uiState = uiState,
        sameTypeHunters = sameTypeHunters,
        onBack = onBack,
        onAnswer = viewModel::answer,
        onPrevious = viewModel::previousQuestion,
        onRestart = viewModel::restart,
        onHunterClick = onHunterClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NenQuizContent(
    uiState: NenQuizUiState,
    sameTypeHunters: List<Hunter>,
    onBack: () -> Unit,
    onAnswer: (questionIndex: Int, NenType) -> Unit,
    onPrevious: () -> Unit,
    onRestart: () -> Unit,
    onHunterClick: (Int) -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Teste de Nen") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Voltar")
                    }
                },
            )
        },
    ) { innerPadding ->
        val result = uiState.result
        val question = uiState.currentQuestion
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            if (result != null) {
                QuizResult(
                    result = result,
                    sameTypeHunters = sameTypeHunters,
                    onRestart = onRestart,
                    onBack = onBack,
                    onHunterClick = onHunterClick,
                )
            } else if (question != null) {
                QuizQuestionStep(
                    index = uiState.currentIndex,
                    total = uiState.questions.size,
                    question = question,
                    onAnswer = onAnswer,
                    onPrevious = onPrevious,
                )
            }
        }
    }
}

@Composable
private fun QuizQuestionStep(
    index: Int,
    total: Int,
    question: QuizQuestion,
    onAnswer: (questionIndex: Int, NenType) -> Unit,
    onPrevious: () -> Unit,
) {
    LinearProgressIndicator(
        progress = { (index + 1).toFloat() / total },
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = "Pergunta ${index + 1} de $total",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(Modifier.height(16.dp))

    // A pergunta desliza para a esquerda ao avançar e para a direita ao voltar.
    // Durante a transição as duas perguntas aparecem juntas, por isso o estado leva o índice e a pergunta.
    AnimatedContent(
        targetState = index to question,
        contentKey = { (shownIndex, _) -> shownIndex },
        transitionSpec = {
            val forward = targetState.first > initialState.first
            (slideInHorizontally { width -> if (forward) width else -width } + fadeIn()) togetherWith
                (slideOutHorizontally { width -> if (forward) -width else width } + fadeOut())
        },
        label = "pergunta",
    ) { (shownIndex, shownQuestion) ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = shownQuestion.text,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(4.dp))
            shownQuestion.options.forEach { option ->
                OutlinedCard(
                    // O índice vai junto para o ViewModel ignorar um toque duplo na pergunta que está saindo.
                    onClick = { onAnswer(shownIndex, option.nenType) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = option.text,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        }
    }

    if (index > 0) {
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onPrevious) { Text("Pergunta anterior") }
    }
}

@Composable
private fun QuizResult(
    result: NenType,
    sameTypeHunters: List<Hunter>,
    onRestart: () -> Unit,
    onBack: () -> Unit,
    onHunterClick: (Int) -> Unit,
) {
    // Guarda se a animação já terminou, para não repetir ao girar a tela.
    // No Preview do Android Studio a animação não roda, então o resultado já aparece.
    val inPreview = LocalInspectionMode.current
    var revealed by rememberSaveable(result) { mutableStateOf(inPreview) }

    Text(
        text = "Adivinhação da Água",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
    )
    Text(
        text = "Você coloca as mãos em volta do copo e libera sua aura...",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center,
    )

    WaterDivination(
        nenType = result,
        animate = !revealed,
        onFinished = { revealed = true },
    )

    AnimatedVisibility(
        visible = revealed,
        enter = fadeIn() + slideInVertically { it / 4 },
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    text = result.waterReaction,
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(12.dp))
                Text("Seu tipo de Nen é", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = result.label,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = result.color,
                )
                Spacer(Modifier.height(8.dp))
                Text(result.summary, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
            }

            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Seu hexágono", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    NenHexagon(result)
                }
            }

            if (sameTypeHunters.isNotEmpty()) {
                Text(
                    text = "Hunters com o mesmo tipo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                sameTypeHunters.forEach { hunter ->
                    SameTypeHunterRow(hunter, onClick = { onHunterClick(hunter.id) })
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = onRestart, modifier = Modifier.weight(1f)) { Text("Refazer teste") }
                Button(onClick = onBack, modifier = Modifier.weight(1f)) { Text("Ver hunters") }
            }
        }
    }
}

@Composable
private fun SameTypeHunterRow(hunter: Hunter, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HunterAvatar(name = hunter.name, nenType = hunter.nenType, size = 40.dp)
            Column {
                Text(hunter.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = hunter.affiliation ?: "Sem afiliação conhecida",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun QuizQuestionPreview() {
    HunterDexTheme {
        NenQuizContent(
            uiState = NenQuizUiState(NenQuiz.questions),
            sameTypeHunters = emptyList(),
            onBack = {},
            onAnswer = { _, _ -> },
            onPrevious = {},
            onRestart = {},
            onHunterClick = {},
        )
    }
}

@Preview(showBackground = true, heightDp = 1400)
@Composable
private fun QuizResultPreview() {
    HunterDexTheme {
        NenQuizContent(
            uiState = NenQuizUiState(NenQuiz.questions, answers = List(NenQuiz.questions.size) { NenType.EMISSAO }),
            sameTypeHunters = listOf(
                Hunter(4, "Leorio Paradinight", 19, NenType.EMISSAO, "Hunter Profissional", ""),
            ),
            onBack = {},
            onAnswer = { _, _ -> },
            onPrevious = {},
            onRestart = {},
            onHunterClick = {},
        )
    }
}
