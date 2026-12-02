package missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;
import missaomarte.application.Dubles.FabricaFixa;
import missaomarte.application.Dubles.RandomSequencia;
import missaomarte.application.Dubles.RelogioControlado;
import missaomarte.domain.Cacador;
import missaomarte.domain.Direcao;
import missaomarte.domain.Escudo;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Passageiro;
import missaomarte.domain.Patrulheiro;
import missaomarte.domain.Pirata;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameSessionInimigosTest {

    private static GameSession sessao(Missao missao, Random random) {
        GameSession sessao = new GameSession(new FabricaFixa(missao), random, new RelogioControlado(1_000));
        sessao.iniciar("Ana", Dificuldade.FACIL, 5);
        return sessao;
    }

    private static List<TipoEvento> tipos(ResultadoTurno turno) {
        return turno.eventos().stream().map(EventoJogo::tipo).collect(Collectors.toList());
    }

    private static Missao missaoBase() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(1, 0)));
        return missao;
    }

    @Test
    @DisplayName("Caçador alcança a nave parada no 6º turno e tira uma vida")
    void cacadorAlcancaANave() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarPerigo(new Cacador(new Posicao(3, 0)));
        GameSession sessao = sessao(missao, new Random(42));

        for (int turno = 1; turno <= 5; turno++) {
            assertFalse(tipos(sessao.jogar(Acao.EMBARCAR)).contains(TipoEvento.COLISAO), "turno " + turno);
        }
        ResultadoTurno alcance = sessao.jogar(Acao.EMBARCAR);

        assertEquals(List.of(TipoEvento.EMBARQUE_RECUSADO_SEM_PASSAGEIRO, TipoEvento.COLISAO), tipos(alcance));
        assertEquals(2, sessao.getVidas());
    }

    @Test
    @DisplayName("Patrulheiro passa pela nave e tira uma vida; o escudo absorve como qualquer colisão")
    void patrulheiroEEscudo() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarEscudo(new Escudo(new Posicao(0, 1)));
        missao.adicionarPerigo(new Patrulheiro(new Posicao(3, 1), Direcao.ESQUERDA));
        GameSession sessao = sessao(missao, new Random(42));

        sessao.jogar(Acao.BAIXO);                       // coleta o escudo em (0,1); patrulheiro em (2,1)
        sessao.jogar(Acao.EMBARCAR);                    // patrulheiro em (1,1)
        ResultadoTurno absorvida = sessao.jogar(Acao.EMBARCAR);   // patrulheiro chega em (0,1)

        assertEquals(TipoEvento.COLISAO_ABSORBIDA, tipos(absorvida).get(1));
        assertEquals(3, sessao.getVidas());

        sessao.jogar(Acao.EMBARCAR);                    // (-1,1)
        sessao.jogar(Acao.EMBARCAR);                    // (-2,1)
        for (int i = 0; i < 3; i++) {
            sessao.jogar(Acao.EMBARCAR);                // (-3,1), (-4,1), (-5,1)
        }
        sessao.jogar(Acao.EMBARCAR);                    // meia-volta: (-4,1)
        for (int i = 0; i < 3; i++) {
            sessao.jogar(Acao.EMBARCAR);                // (-3,1), (-2,1), (-1,1)
        }
        ResultadoTurno colisao = sessao.jogar(Acao.EMBARCAR);    // volta a (0,1), sem escudo

        assertEquals(TipoEvento.COLISAO, tipos(colisao).get(1));
        assertEquals(2, sessao.getVidas());
    }

    @Test
    @DisplayName("Pirata leva o passageiro embarcado de volta ao mapa, com os pontos do embarque, sem tirar vida")
    void pirataRoubaPassageiro() {
        Missao missao = missaoBase();
        Passageiro silva = missao.getPassageirosNoMapa().get(0);
        Pirata pirata = new Pirata(new Posicao(2, 1));
        missao.adicionarPerigo(pirata);
        // pirata: cima, esquerda; depois os sorteios das células livres (índice 0 e 0).
        GameSession sessao = sessao(missao, new RandomSequencia(3, 1, 0, 0));
        int pontosIniciais = sessao.getPontos();

        sessao.jogar(Acao.DIREITA);                     // nave (1,0); pirata (2,0)
        ResultadoTurno roubo = sessao.jogar(Acao.EMBARCAR);       // pirata pula na nave

        assertEquals(List.of(TipoEvento.EMBARQUE, TipoEvento.ROUBO), tipos(roubo));
        EventoJogo evento = roubo.eventos().get(1);
        assertEquals("Dr. Silva", evento.passageiro());
        assertEquals(silva.pontuacao(), evento.valor());
        assertEquals(pontosIniciais - 1, sessao.getPontos(), "fica só o custo do movimento");
        assertEquals(3, sessao.getVidas());
        assertEquals(0, missao.getABordo());
        assertEquals(1, missao.getRestantes());
        assertEquals(new Posicao(-5, -5), silva.posicao());
        assertEquals(new Posicao(-4, -5), pirata.posicao());
    }

    @Test
    @DisplayName("Com escudo, o pirata é repelido: o passageiro fica e a carga é gasta")
    void escudoRepelePirata() {
        Missao missao = missaoBase();
        missao.adicionarEscudo(new Escudo(new Posicao(0, 1)));
        Pirata pirata = new Pirata(new Posicao(2, -1));
        missao.adicionarPerigo(pirata);
        // pirata: baixo, cima, baixo, esquerda; depois a célula da fuga.
        GameSession sessao = sessao(missao, new RandomSequencia(2, 3, 2, 1, 0));

        sessao.jogar(Acao.BAIXO);                       // escudo
        sessao.jogar(Acao.CIMA);                        // base
        sessao.jogar(Acao.DIREITA);                     // (1,0)
        ResultadoTurno turno = sessao.jogar(Acao.EMBARCAR);

        assertEquals(List.of(TipoEvento.EMBARQUE, TipoEvento.ROUBO_REPELIDO), tipos(turno));
        assertEquals(1, missao.getABordo());
        assertFalse(sessao.isEscudoCarregado());
        assertNotEquals(new Posicao(1, 0), pirata.posicao());
    }

    @Test
    @DisplayName("Pirata com a nave vazia só passa: nada acontece")
    void pirataComNaveVazia() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarPerigo(new Pirata(new Posicao(2, 0)));
        GameSession sessao = sessao(missao, new RandomSequencia(1));

        ResultadoTurno turno = sessao.jogar(Acao.DIREITA);

        assertEquals(List.of(TipoEvento.MOVIMENTO), tipos(turno));
        assertEquals(3, sessao.getVidas());
    }
}
