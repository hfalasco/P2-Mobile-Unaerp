package br.unaerp.hunterdex.ui.hunters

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import br.unaerp.hunterdex.R
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.data.model.NenType
import br.unaerp.hunterdex.ui.UiState
import br.unaerp.hunterdex.ui.components.CenteredMessage
import br.unaerp.hunterdex.ui.components.ErrorMessage
import br.unaerp.hunterdex.ui.components.HunterAvatar
import br.unaerp.hunterdex.ui.components.LoadingMessage
import br.unaerp.hunterdex.ui.components.NenBadge
import br.unaerp.hunterdex.ui.theme.FavoriteYellow
import br.unaerp.hunterdex.ui.theme.HunterDexTheme

/** Versão "com estado": pega o estado do ViewModel e repassa para a versão sem estado. */
@Composable
fun HunterListScreen(
    viewModel: HunterListViewModel,
    onHunterClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HunterListContent(
        uiState = uiState,
        onRetry = viewModel::loadHunters,
        onHunterClick = onHunterClick,
        onFavoritesClick = onFavoritesClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HunterListContent(
    uiState: UiState<List<Hunter>>,
    onRetry: () -> Unit,
    onHunterClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("HunterDex") },
                actions = {
                    IconButton(onClick = onFavoritesClick) {
                        Icon(
                            painter = painterResource(R.drawable.ic_star),
                            contentDescription = "Ver favoritos",
                            tint = FavoriteYellow,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            when (uiState) {
                is UiState.Loading -> LoadingMessage("Carregando hunters...")
                is UiState.Empty -> CenteredMessage("Nenhum hunter encontrado.")
                is UiState.Error -> ErrorMessage(uiState.message, onRetry)
                is UiState.Success -> HunterList(uiState.data, onHunterClick)
            }
        }
    }
}

@Composable
private fun HunterList(hunters: List<Hunter>, onHunterClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(hunters, key = { it.id }) { hunter ->
            HunterCard(hunter, onClick = { onHunterClick(hunter.id) })
        }
    }
}

@Composable
private fun HunterCard(hunter: Hunter, onClick: () -> Unit) {
    Card(
        onClick = onClick,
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
            onHunterClick = {},
            onFavoritesClick = {},
        )
    }
}
