package br.unaerp.hunterdex.data

import android.content.Context
import br.unaerp.hunterdex.data.model.Hunter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Fonte de dados dos personagens.
 *
 * Por enquanto os dados vêm de `assets/hunters.json`. A leitura do arquivo e a
 * desserialização rodam em [Dispatchers.IO] para não travar a thread principal.
 */
class HunterRepository(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getHunters(): List<Hunter> = withContext(Dispatchers.IO) {
        val jsonText = context.assets.open(HUNTERS_FILE).bufferedReader().use { it.readText() }
        json.decodeFromString<List<Hunter>>(jsonText)
    }

    private companion object {
        const val HUNTERS_FILE = "hunters.json"
    }
}
