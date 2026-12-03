package br.unaerp.hunterdex

import android.app.Application
import br.unaerp.hunterdex.data.HunterRepository

/**
 * Application do app. Funciona como um "container" simples de dependências:
 * cria o repositório uma única vez e os ViewModels o recebem pela factory.
 */
class HunterDexApplication : Application() {
    val hunterRepository: HunterRepository by lazy { HunterRepository(this) }
}
