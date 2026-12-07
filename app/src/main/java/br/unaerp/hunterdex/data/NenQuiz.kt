package br.unaerp.hunterdex.data

import br.unaerp.hunterdex.data.model.NenType

/** Uma alternativa do teste de Nen. Escolher a alternativa soma um ponto para [nenType]. */
data class QuizOption(val text: String, val nenType: NenType)

data class QuizQuestion(val text: String, val options: List<QuizOption>)

/**
 * Teste de personalidade que sugere um tipo de Nen.
 *
 * As alternativas seguem a "análise de personalidade" que o Hisoka faz na história:
 * Intensificação é simples e determinado, Transformação é imprevisível, Emissão é impaciente,
 * Materialização é atento aos detalhes, Manipulação é lógico e Especialização é independente.
 */
object NenQuiz {

    val questions: List<QuizQuestion> = listOf(
        question(
            "Um amigo pede ajuda de última hora. Você...",
            "Topa na hora, sem pensar duas vezes.",
            "Ajuda, mas do seu jeito e quando der vontade.",
            "Resolve rapidinho, meio irritado, mas resolve.",
            "Pergunta todos os detalhes antes de decidir.",
            "Avalia se faz sentido e propõe um plano.",
            "Ajuda se achar que só você consegue resolver.",
        ),
        question(
            "Num jogo de cartas, sua estratégia é...",
            "Jogar direto, sem enrolação.",
            "Blefar o tempo todo.",
            "Atacar logo e ver no que dá.",
            "Contar as cartas e prestar atenção em tudo.",
            "Ler os outros jogadores e conduzir a partida.",
            "Inventar uma jogada que ninguém conhece.",
        ),
        question(
            "Qual destas frases tem mais a sua cara?",
            "Se eu decidir, vou até o fim.",
            "A verdade depende do ponto de vista.",
            "Já explodi, já passou.",
            "Gosto de ter tudo sob controle.",
            "Toda discussão se ganha com bons argumentos.",
            "Ninguém é exatamente como eu.",
        ),
        question(
            "Num trabalho em grupo, você...",
            "Puxa o grupo com energia.",
            "Some e volta com uma ideia genial na última hora.",
            "Se irrita com a demora, mas anima a turma.",
            "Fica com a parte que exige mais cuidado.",
            "Divide as tarefas e organiza quem faz o quê.",
            "Prefere fazer a sua parte sozinho.",
        ),
        question(
            "Se você pudesse ter um poder, seria...",
            "Força sobre-humana.",
            "Mudar a forma das coisas.",
            "Disparar energia de longe.",
            "Criar qualquer objeto do nada.",
            "Controlar pessoas ou máquinas.",
            "Um poder que ainda não existe.",
        ),
        question(
            "Seus amigos diriam que você é...",
            "Sincero e teimoso.",
            "Imprevisível e brincalhão.",
            "Impulsivo e animado.",
            "Observador e um pouco nervoso.",
            "Racional e persuasivo.",
            "Misterioso e carismático.",
        ),
        question(
            "Diante de um inimigo mais forte, você...",
            "Encara de frente e confia na própria força.",
            "Engana ele até achar uma brecha.",
            "Ataca de longe sem dar tempo de reação.",
            "Monta uma armadilha com regras bem pensadas.",
            "Faz ele agir do jeito que você quer.",
            "Usa uma carta na manga que ninguém esperava.",
        ),
    )

    /**
     * Tipo de Nen com mais respostas. Em caso de empate, vence o tipo que foi escolhido
     * por último entre os empatados (a resposta mais recente desempata).
     * Retorna `null` se não houver respostas.
     */
    fun result(answers: List<NenType>): NenType? {
        if (answers.isEmpty()) return null
        val counts = answers.groupingBy { it }.eachCount()
        val best = counts.values.max()
        return answers.last { counts[it] == best }
    }

    /** As alternativas vêm sempre na mesma ordem dos tipos; a tela embaralha na hora de mostrar. */
    private fun question(
        text: String,
        intensificacao: String,
        transformacao: String,
        emissao: String,
        materializacao: String,
        manipulacao: String,
        especializacao: String,
    ) = QuizQuestion(
        text = text,
        options = listOf(
            QuizOption(intensificacao, NenType.INTENSIFICACAO),
            QuizOption(transformacao, NenType.TRANSFORMACAO),
            QuizOption(emissao, NenType.EMISSAO),
            QuizOption(materializacao, NenType.MATERIALIZACAO),
            QuizOption(manipulacao, NenType.MANIPULACAO),
            QuizOption(especializacao, NenType.ESPECIALIZACAO),
        ),
    )
}
