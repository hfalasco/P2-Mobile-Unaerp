package br.unaerp.hunterdex.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Personagem de Hunter x Hunter, desserializado do JSON com kotlinx.serialization.
 *
 * Campos que nem todo personagem possui (idade, tipo de Nen, afiliação) são opcionais:
 * aceitam `null` no JSON e também têm valor padrão caso a chave não exista.
 */
@Serializable
data class Hunter(
    val id: Int,
    val name: String,
    val age: Int? = null,
    @SerialName("nen_type")
    val nenType: NenType? = null,
    val affiliation: String? = null,
    val description: String,
)

/** Os seis tipos de Nen. O valor no JSON é mapeado pelo [SerialName]. */
@Serializable
enum class NenType(val label: String) {
    @SerialName("intensificacao")
    INTENSIFICACAO("Intensificação"),

    @SerialName("transformacao")
    TRANSFORMACAO("Transformação"),

    @SerialName("emissao")
    EMISSAO("Emissão"),

    @SerialName("materializacao")
    MATERIALIZACAO("Materialização"),

    @SerialName("manipulacao")
    MANIPULACAO("Manipulação"),

    @SerialName("especializacao")
    ESPECIALIZACAO("Especialização"),
}
