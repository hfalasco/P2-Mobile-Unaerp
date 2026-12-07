package br.unaerp.hunterdex.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import br.unaerp.hunterdex.ui.favorites.FavoritesScreen
import br.unaerp.hunterdex.ui.favorites.FavoritesViewModel
import br.unaerp.hunterdex.ui.hunters.HunterDetailScreen
import br.unaerp.hunterdex.ui.hunters.HunterDetailViewModel
import br.unaerp.hunterdex.ui.hunters.HunterListScreen
import br.unaerp.hunterdex.ui.hunters.HunterListViewModel
import br.unaerp.hunterdex.ui.quiz.NenQuizScreen
import br.unaerp.hunterdex.ui.quiz.NenQuizViewModel

/**
 * Grafo de navegação do app com Navigation 3.
 *
 * A pilha (back stack) é uma lista de [androidx.navigation3.runtime.NavKey]:
 * navegar = adicionar uma rota, voltar = remover a última.
 */
@Composable
fun AppNavigation() {
    val backStack = rememberNavBackStack(HunterListRoute)

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            // Cada tela da pilha ganha seu próprio ViewModelStore.
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<HunterListRoute> {
                HunterListScreen(
                    viewModel = viewModel(factory = HunterListViewModel.Factory),
                    onHunterClick = { hunterId -> backStack.add(HunterDetailRoute(hunterId)) },
                    onFavoritesClick = { backStack.add(FavoritesRoute) },
                    onQuizClick = { backStack.add(NenQuizRoute) },
                )
            }
            entry<NenQuizRoute> {
                NenQuizScreen(
                    viewModel = viewModel(factory = NenQuizViewModel.Factory),
                    onBack = { backStack.removeLastOrNull() },
                    onHunterClick = { hunterId -> backStack.add(HunterDetailRoute(hunterId)) },
                )
            }
            entry<FavoritesRoute> {
                FavoritesScreen(
                    viewModel = viewModel(factory = FavoritesViewModel.Factory),
                    onBack = { backStack.removeLastOrNull() },
                    onHunterClick = { hunterId -> backStack.add(HunterDetailRoute(hunterId)) },
                )
            }
            entry<HunterDetailRoute> { route ->
                HunterDetailScreen(
                    viewModel = viewModel(factory = HunterDetailViewModel.factory(route.hunterId)),
                    onBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
