package br.unaerp.hunterdex.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class NenAffinityTest {

    @Test
    fun proprioTipoTemCemPorCento() {
        NenType.entries.forEach { assertEquals(100, it.affinityWith(it)) }
    }

    @Test
    fun intensificacaoSegueOHexagono() {
        val gon = NenType.INTENSIFICACAO
        assertEquals(80, gon.affinityWith(NenType.TRANSFORMACAO))
        assertEquals(80, gon.affinityWith(NenType.EMISSAO))
        assertEquals(60, gon.affinityWith(NenType.MATERIALIZACAO))
        assertEquals(60, gon.affinityWith(NenType.MANIPULACAO))
        assertEquals(40, gon.affinityWith(NenType.ESPECIALIZACAO))
    }

    @Test
    fun afinidadeESimetrica() {
        NenType.entries.forEach { a ->
            NenType.entries.forEach { b -> assertEquals(a.affinityWith(b), b.affinityWith(a)) }
        }
    }

    @Test
    fun hexagonoTemOsSeisTipos() {
        assertEquals(NenType.entries.toSet(), NenType.hexagonOrder.toSet())
    }
}
