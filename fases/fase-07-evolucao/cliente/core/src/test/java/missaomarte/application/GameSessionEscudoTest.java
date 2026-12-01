package missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Dubles.FabricaFixa;
import missaomarte.application.Dubles.RelogioControlado;
import missaomarte.domain.Asteroide;
import missaomarte.domain.Escudo;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;

class GameSessionEscudoTest {

    private static GameSession sessao(Missao missao) {
        GameSession sessao = new GameSession(
                new FabricaFixa(missao), new Random(42), new RelogioControlado(1_000));
        sessao.iniciar("Ana", Dificuldade.FACIL, 5);
        return sessao;
    }

    private static List<TipoEvento> tipos(ResultadoTurno turno) {
        return turno.eventos().stream().map(EventoJogo::tipo).collect(Collectors.toList());
    }

    @Test
    @DisplayName("Coletar o escudo absorve a próxima colisão, preserva vida e é uso único")
    void escudoAbsorveSomenteUmaColisao() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarEscudo(new Escudo(new Posicao(1, 0)));
        missao.adicionarAsteroide(new Asteroide(new Posicao(2, 0)));
        GameSession sessao = sessao(missao);

        ResultadoTurno coleta = sessao.jogar(Acao.DIREITA);
        assertEquals(List.of(TipoEvento.MOVIMENTO, TipoEvento.ESCUDO_COLETADO), tipos(coleta));
        assertTrue(sessao.isEscudoCarregado());

        int pontosAntesDaColisao = sessao.getPontos();
        ResultadoTurno absorvida = sessao.jogar(Acao.DIREITA);

        assertEquals(List.of(TipoEvento.MOVIMENTO, TipoEvento.COLISAO_ABSORBIDA), tipos(absorvida));
        assertEquals(3, sessao.getVidas());
        assertEquals(pontosAntesDaColisao - 1, sessao.getPontos(),
                "só é cobrado o ponto normal do movimento; a colisão não tira pontos extras");
        assertFalse(sessao.isEscudoCarregado());

        sessao.jogar(Acao.ESQUERDA);
        ResultadoTurno semProtecao = sessao.jogar(Acao.DIREITA);

        assertEquals(List.of(TipoEvento.MOVIMENTO, TipoEvento.COLISAO), tipos(semProtecao));
        assertEquals(2, sessao.getVidas());
    }

    @Test
    @DisplayName("Colisão sem escudo continua retirando uma vida")
    void colisaoSemEscudoMantemRegraAnterior() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarAsteroide(new Asteroide(new Posicao(1, 0)));
        GameSession sessao = sessao(missao);

        ResultadoTurno turno = sessao.jogar(Acao.DIREITA);

        assertEquals(List.of(TipoEvento.MOVIMENTO, TipoEvento.COLISAO), tipos(turno));
        assertEquals(2, sessao.getVidas());
    }
}
