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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import br.unaerp.hunterdex.ui.theme.color

/** Versão "com estado": pega o estado do ViewModel e repassa para a versão sem estado. */
@Composable
fun HunterListScreen(
    viewModel: HunterListViewModel,
    onHunterClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onQuizClick: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query by viewModel.query.collectAsStateWithLifecycle()
    val selectedNen by viewModel.selectedNen.collectAsStateWithLifecycle()
    HunterListContent(
        uiState = uiState,
        query = query,
        selectedNen = selectedNen,
        onQueryChange = viewModel::onQueryChange,
        onNenSelected = viewModel::onNenSelected,
        onRetry = viewModel::loadHunters,
        onHunterClick = onHunterClick,
        onFavoritesClick = onFavoritesClick,
        onQuizClick = onQuizClick,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HunterListContent(
    uiState: UiState<List<Hunter>>,
    query: String,
    selectedNen: NenType?,
    onQueryChange: (String) -> Unit,
    onNenSelected: (NenType?) -> Unit,
    onRetry: () -> Unit,
    onHunterClick: (Int) -> Unit,
    onFavoritesClick: () -> Unit,
    onQuizClick: () -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onQuizClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                text = { Text("Teste de Nen") },
                icon = {
                    Icon(painter = painterResource(R.drawable.ic_nen_hexagon), contentDescription = null)
                },
            )
        },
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
                is UiState.Success -> Column(modifier = Modifier.fillMaxSize()) {
                    SearchField(query = query, onQueryChange = onQueryChange)
                    NenFilterRow(selected = selectedNen, onSelected = onNenSelected)
                    if (uiState.data.isEmpty()) {
                        CenteredMessage("Nenhum hunter corresponde à busca.")
                    } else {
                        HunterList(uiState.data, onHunterClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        placeholder = { Text("Buscar por nome ou afiliação") },
        leadingIcon = {
            Icon(painter = painterResource(R.drawable.ic_search), contentDescription = null)
        },
        trailingIcon = {
            // O botão de limpar só aparece quando há algo digitado.
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = "Limpar busca",
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // A lista já filtra enquanto digita; o botão "Buscar" do teclado só fecha o teclado.
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )
}

/**
 * Chips de filtro em uma [LazyRow] que rola na horizontal: "Todos" e um chip para cada
 * tipo de Nen. Tocar no chip já selecionado volta para "Todos".
 */
@Composable
private fun NenFilterRow(selected: NenType?, onSelected: (NenType?) -> Unit) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item(key = "todos") {
            NenFilterChip(
                label = "Todos",
                selected = selected == null,
                accent = MaterialTheme.colorScheme.primary,
                onClick = { onSelected(null) },
            )
        }
        items(NenType.entries, key = { it.name }) { nenType ->
            NenFilterChip(
                label = nenType.label,
                selected = selected == nenType,
                accent = nenType.color,
                onClick = { onSelected(if (selected == nenType) null else nenType) },
            )
        }
    }
}

@Composable
private fun NenFilterChip(label: String, selected: Boolean, accent: Color, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = accent.copy(alpha = 0.18f),
            selectedLabelColor = accent,
        ),
    )
}

@Composable
private fun HunterList(hunters: List<Hunter>, onHunterClick: (Int) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        // Espaço extra embaixo para o último card não ficar escondido atrás do botão "Teste de Nen".
        contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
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
            query = "",
            selectedNen = null,
            onQueryChange = {},
            onNenSelected = {},
            onRetry = {},
            onHunterClick = {},
            onFavoritesClick = {},
            onQuizClick = {},
        )
    }
}
