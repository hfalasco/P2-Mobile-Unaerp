package br.unaerp.hunterdex.data

import android.content.Context
import br.unaerp.hunterdex.data.model.Hunter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Fonte de dados dos personagens.
 *
 * Por enquanto os dados vêm de `assets/hunters.json`. A leitura do arquivo e a
 * desserialização rodam em [Dispatchers.IO] para não travar a thread principal.
 * Depois da primeira leitura a lista fica em memória, então abrir o detalhe não relê o arquivo.
 */
class HunterRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val mutex = Mutex()
    private var cache: List<Hunter>? = null

    suspend fun getHunters(): List<Hunter> = mutex.withLock {
        cache ?: loadFromAssets().also { cache = it }
    }

    /** Retorna o personagem com o [id] informado, ou `null` se ele não existir. */
    suspend fun getHunter(id: Int): Hunter? = getHunters().find { it.id == id }

    private suspend fun loadFromAssets(): List<Hunter> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open(HUNTERS_FILE).bufferedReader().use { it.readText() }
        json.decodeFromString<List<Hunter>>(jsonText)
    }

    private companion object {
        const val HUNTERS_FILE = "hunters.json"
    }
}
