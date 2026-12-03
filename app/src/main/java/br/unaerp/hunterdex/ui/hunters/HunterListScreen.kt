package br.unaerp.hunterdex.ui.hunters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.data.model.NenType
import br.unaerp.hunterdex.ui.UiState
import br.unaerp.hunterdex.ui.theme.HunterDexTheme
import br.unaerp.hunterdex.ui.theme.color

/** Versão "com estado": pega o estado do ViewModel e repassa para a versão sem estado. */
@Composable
fun HunterListScreen(viewModel: HunterListViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HunterListContent(uiState = uiState, onRetry = viewModel::loadHunters)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HunterListContent(
    uiState: UiState<List<Hunter>>,
    onRetry: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = { TopAppBar(title = { Text("HunterDex") }) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState) {
                is UiState.Loading -> LoadingMessage()
                is UiState.Empty -> CenteredMessage("Nenhum hunter encontrado.")
                is UiState.Error -> ErrorMessage(uiState.message, onRetry)
                is UiState.Success -> HunterList(uiState.data)
            }
        }
    }
}

@Composable
private fun HunterList(hunters: List<Hunter>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(hunters, key = { it.id }) { hunter ->
            HunterCard(hunter)
        }
    }
}

@Composable
private fun HunterCard(hunter: Hunter) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            HunterAvatar(name = hunter.name, nenType = hunter.nenType)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hunter.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                // Valores opcionais: usamos o operador Elvis (?:) para ter um texto padrão.
                Text(
                    text = hunter.affiliation ?: "Sem afiliação conhecida",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NenBadge(hunter.nenType)
                    Text(
                        text = hunter.age?.let { "$it anos" } ?: "Idade desconhecida",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = hunter.description,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Círculo com as iniciais do personagem, na cor do seu tipo de Nen. */
@Composable
private fun HunterAvatar(name: String, nenType: NenType?) {
    val initials = name.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }

    Box(
        modifier = Modifier
            .size(48.dp)
            .background(nenType.color, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun NenBadge(nenType: NenType?) {
    Surface(
        shape = RoundedCornerShape(50),
        color = nenType.color.copy(alpha = 0.15f),
        contentColor = nenType.color,
    ) {
        Text(
            text = nenType?.label ?: "Nen desconhecido",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun LoadingMessage() {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Spacer(Modifier.height(16.dp))
        Text("Carregando hunters...")
    }
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Button(onClick = onRetry) { Text("Tentar novamente") }
    }
}

@Composable
private fun CenteredMessage(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(message, textAlign = TextAlign.Center)
    }
}

@Preview(showBackground = true)
@Composable
private fun HunterListPreview() {
    HunterDexTheme {
        HunterListContent(
            uiState = UiState.Success(
                listOf(
                    Hunter(1, "Gon Freecss", 12, NenType.INTENSIFICACAO, "Hunter Profissional", "Garoto da Ilha Baleia."),
                    Hunter(2, "Meruem", null, null, "Formigas Quimera", "Rei das Formigas Quimera."),
                )
            ),
            onRetry = {},
        )
    }
}
