package br.unaerp.hunterdex.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Personagem salvo como favorito. É gravado no arquivo `favorites.json`
 * (serialização) e lido de volta quando o app abre (desserialização).
 */
@Serializable
data class FavoriteHunter(
    val id: Int,
    val name: String,
    @SerialName("nen_type")
    val nenType: NenType? = null,
    @SerialName("saved_at")
    val savedAt: Long,
)

fun Hunter.toFavorite(savedAt: Long = System.currentTimeMillis()) = FavoriteHunter(
    id = id,
    name = name,
    nenType = nenType,
    savedAt = savedAt,
)
