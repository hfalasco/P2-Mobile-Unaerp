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
enum class NenType(val label: String, val summary: String) {
    @SerialName("intensificacao")
    INTENSIFICACAO(
        "Intensificação",
        "Fortalece o próprio corpo e objetos. É o tipo mais equilibrado para ataque e defesa.",
    ),

    @SerialName("transformacao")
    TRANSFORMACAO(
        "Transformação",
        "Muda as propriedades da aura, imitando coisas como eletricidade ou borracha.",
    ),

    @SerialName("emissao")
    EMISSAO(
        "Emissão",
        "Separa a aura do corpo e a lança à distância sem que ela perca a força.",
    ),

    @SerialName("materializacao")
    MATERIALIZACAO(
        "Materialização",
        "Cria objetos físicos a partir da aura, geralmente com regras e condições próprias.",
    ),

    @SerialName("manipulacao")
    MANIPULACAO(
        "Manipulação",
        "Controla seres vivos ou objetos por meio da aura.",
    ),

    @SerialName("especializacao")
    ESPECIALIZACAO(
        "Especialização",
        "Habilidades únicas que não se encaixam em nenhum outro tipo.",
    ),
    ;

    /**
     * Quanto (em %) um usuário deste tipo aproveita da sua força ao usar o tipo [other].
     *
     * Segue a regra do hexágono do Nen: 100% no próprio tipo, 80% nos vizinhos,
     * 60% nos que estão a duas casas e 40% no tipo oposto.
     */
    fun affinityWith(other: NenType): Int {
        val diff = Math.floorMod(hexagonOrder.indexOf(other) - hexagonOrder.indexOf(this), hexagonOrder.size)
        val distance = minOf(diff, hexagonOrder.size - diff)
        return 100 - distance * 20
    }

    companion object {
        /** Ordem dos tipos no hexágono, em sentido horário a partir do topo. */
        val hexagonOrder = listOf(
            INTENSIFICACAO,
            TRANSFORMACAO,
            MATERIALIZACAO,
            ESPECIALIZACAO,
            MANIPULACAO,
            EMISSAO,
        )
    }
}
