package br.unaerp.hunterdex

import android.app.Application
import br.unaerp.hunterdex.data.FavoritesRepository
import br.unaerp.hunterdex.data.HunterRepository

/**
 * Application do app. Funciona como um "container" simples de dependências:
 * cria os repositórios uma única vez e os ViewModels os recebem pela factory.
 */
class HunterDexApplication : Application() {
    val hunterRepository: HunterRepository by lazy { HunterRepository(this) }
    val favoritesRepository: FavoritesRepository by lazy { FavoritesRepository(this) }
}
