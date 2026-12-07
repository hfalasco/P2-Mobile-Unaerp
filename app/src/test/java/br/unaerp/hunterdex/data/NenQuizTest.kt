package br.unaerp.hunterdex.data

import br.unaerp.hunterdex.data.model.NenType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NenQuizTest {

    @Test
    fun semRespostasNaoTemResultado() {
        assertNull(NenQuiz.result(emptyList()))
    }

    @Test
    fun venceOTipoMaisEscolhido() {
        val answers = listOf(
            NenType.EMISSAO,
            NenType.MANIPULACAO,
            NenType.EMISSAO,
            NenType.INTENSIFICACAO,
        )
        assertEquals(NenType.EMISSAO, NenQuiz.result(answers))
    }

    @Test
    fun empateDecididoPelaRespostaMaisRecente() {
        val answers = listOf(
            NenType.EMISSAO,
            NenType.MANIPULACAO,
            NenType.MANIPULACAO,
            NenType.EMISSAO,
            NenType.ESPECIALIZACAO,
        )
        assertEquals(NenType.EMISSAO, NenQuiz.result(answers))
    }

    @Test
    fun cadaPerguntaTemUmaAlternativaPorTipo() {
        NenQuiz.questions.forEach { question ->
            assertEquals(NenType.entries.toSet(), question.options.map { it.nenType }.toSet())
            assertEquals(NenType.entries.size, question.options.size)
        }
    }
}
