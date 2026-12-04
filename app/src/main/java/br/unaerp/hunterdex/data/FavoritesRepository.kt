package br.unaerp.hunterdex.data

import android.content.Context
import br.unaerp.hunterdex.data.model.FavoriteHunter
import br.unaerp.hunterdex.data.model.Hunter
import br.unaerp.hunterdex.data.model.toFavorite
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/**
 * Guarda os favoritos num arquivo JSON no armazenamento interno do app.
 *
 * - Leitura: `favorites.json` → texto → [Json.decodeFromString] → `List<FavoriteHunter>`
 * - Escrita: `List<FavoriteHunter>` → [Json.encodeToString] → texto → `favorites.json`
 *
 * O estado fica num [StateFlow], então todas as telas que observam os favoritos
 * são atualizadas sozinhas quando um favorito é adicionado ou removido.
 */
class FavoritesRepository(context: Context) {

    private val file = File(context.filesDir, FAVORITES_FILE)
    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    // Garante que duas coroutines não leiam/escrevam o arquivo ao mesmo tempo.
    private val mutex = Mutex()

    // null = o arquivo ainda não foi lido.
    private val _favorites = MutableStateFlow<List<FavoriteHunter>?>(null)
    val favorites: StateFlow<List<FavoriteHunter>?> = _favorites.asStateFlow()

    /** Lê o arquivo, se ainda não foi lido. Pode ser chamado várias vezes. */
    suspend fun load() = mutex.withLock {
        loadIfNeeded()
    }

    /** Adiciona ou remove o personagem dos favoritos. Retorna `true` se ele foi adicionado. */
    suspend fun toggle(hunter: Hunter): Boolean = mutex.withLock {
        val current = loadIfNeeded()
        val isFavorite = current.any { it.id == hunter.id }
        val updated = if (isFavorite) {
            current.filterNot { it.id == hunter.id }
        } else {
            current + hunter.toFavorite()
        }
        save(updated)
        !isFavorite
    }

    suspend fun remove(hunterId: Int) = mutex.withLock {
        save(loadIfNeeded().filterNot { it.id == hunterId })
    }

    private suspend fun loadIfNeeded(): List<FavoriteHunter> {
        _favorites.value?.let { return it }
        val loaded = withContext(Dispatchers.IO) {
            if (file.exists()) json.decodeFromString<List<FavoriteHunter>>(file.readText()) else emptyList()
        }
        _favorites.value = loaded
        return loaded
    }

    private suspend fun save(favorites: List<FavoriteHunter>) {
        withContext(Dispatchers.IO) {
            file.writeText(json.encodeToString(favorites))
        }
        // Só atualiza a tela depois que o arquivo foi gravado com sucesso.
        _favorites.value = favorites
    }

    private companion object {
        const val FAVORITES_FILE = "favorites.json"
    }
}
