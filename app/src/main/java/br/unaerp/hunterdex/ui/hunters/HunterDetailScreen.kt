package br.unaerp.hunterdex.ui.hunters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
import br.unaerp.hunterdex.ui.components.NenHexagon
import br.unaerp.hunterdex.ui.theme.FavoriteYellow
import br.unaerp.hunterdex.ui.theme.HunterDexTheme
import br.unaerp.hunterdex.ui.theme.color

@Composable
fun HunterDetailScreen(
    viewModel: HunterDetailViewModel,
    onBack: () -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isFavorite by viewModel.isFavorite.collectAsStateWithLifecycle()
    val message by viewModel.message.collectAsStateWithLifecycle()

    HunterDetailContent(
        uiState = uiState,
        isFavorite = isFavorite,
        message = message,
        onBack = onBack,
        onRetry = viewModel::loadHunter,
        onToggleFavorite = viewModel::toggleFavorite,
        onMessageShown = viewModel::onMessageShown,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HunterDetailContent(
    uiState: UiState<Hunter>,
    isFavorite: Boolean,
    message: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    onMessageShown: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }

    // Mostra a mensagem do ViewModel uma única vez e avisa que ela já foi exibida.
    LaunchedEffect(message) {
        if (message != null) {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
            onMessageShown()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text((uiState as? UiState.Success)?.data?.name ?: "Detalhes") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_back), contentDescription = "Voltar")
                    }
                },
                actions = {
                    // Só dá para favoritar depois que o personagem carregou.
                    if (uiState is UiState.Success) {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                painter = painterResource(
                                    if (isFavorite) R.drawable.ic_star else R.drawable.ic_star_border
                                ),
                                contentDescription = if (isFavorite) "Remover dos favoritos" else "Adicionar aos favoritos",
                                tint = if (isFavorite) FavoriteYellow else MaterialTheme.colorScheme.onSurface,
                            )
                        }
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
                is UiState.Loading -> LoadingMessage("Carregando hunter...")
                is UiState.Empty -> CenteredMessage("Nenhuma informação disponível.")
                is UiState.Error -> ErrorMessage(uiState.message, onRetry)
                is UiState.Success -> HunterDetails(uiState.data)
            }
        }
    }
}

@Composable
private fun HunterDetails(hunter: Hunter) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
    ) {
        DetailHeader(hunter)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                InfoTile(
                    label = "Idade",
                    value = hunter.age?.let { "$it anos" } ?: "Desconhecida",
                    modifier = Modifier.weight(1f),
                )
                InfoTile(
                    label = "Afiliação",
                    value = hunter.affiliation ?: "Desconhecida",
                    modifier = Modifier.weight(1f),
                )
            }

            Section(title = "Sobre", text = hunter.description)

            Section(
                title = hunter.nenType?.let { "Nen: ${it.label}" } ?: "Nen",
                text = hunter.nenType?.summary
                    ?: "O tipo de Nen deste personagem ainda não foi revelado na história.",
            )

            hunter.nenType?.let { NenHexagonSection(it) }
        }
    }
}

/** Cabeçalho com degradê na cor do tipo de Nen do personagem. */
@Composable
private fun DetailHeader(hunter: Hunter) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(hunter.nenType.color.copy(alpha = 0.35f), Color.Transparent)
                )
            )
            .padding(vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        HunterAvatar(
            name = hunter.name,
            nenType = hunter.nenType,
            size = 96.dp,
            textStyle = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = hunter.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        NenBadge(hunter.nenType)
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun Section(title: String, text: String) {
    Column {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(6.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Card com o hexágono do Nen e uma explicação curta de como lê-lo. */
@Composable
private fun NenHexagonSection(nenType: NenType) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(16.dp)) {
            Text("Hexágono do Nen", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Quanto da própria força o personagem aproveita em cada tipo. " +
                    "Quanto mais longe do seu tipo no hexágono, menor o aproveitamento.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(8.dp))
            NenHexagon(nenType)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HunterDetailPreview() {
    HunterDexTheme {
        HunterDetailContent(
            uiState = UiState.Success(
                Hunter(2, "Killua Zoldyck", 12, NenType.TRANSFORMACAO, "Família Zoldyck", "Herdeiro de uma família de assassinos.")
            ),
            isFavorite = true,
            message = null,
            onBack = {},
            onRetry = {},
            onToggleFavorite = {},
            onMessageShown = {},
        )
    }
}
