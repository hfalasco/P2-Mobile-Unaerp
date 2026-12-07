package br.unaerp.hunterdex.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * Destinos do app. Cada rota é uma [NavKey] serializável, o que permite ao
 * Navigation 3 salvar e restaurar a pilha de navegação (ex.: ao girar a tela).
 */
@Serializable
data object HunterListRoute : NavKey

/** Detalhe de um personagem. O argumento da tela vai dentro da própria rota. */
@Serializable
data class HunterDetailRoute(val hunterId: Int) : NavKey

/** Lista de personagens favoritos, salvos em arquivo JSON. */
@Serializable
data object FavoritesRoute : NavKey

/** Teste de personalidade que descobre o tipo de Nen do usuário. */
@Serializable
data object NenQuizRoute : NavKey
