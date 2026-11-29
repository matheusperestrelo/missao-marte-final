package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Dificuldade;
import missaomarte.domain.Asteroide;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;
import missaomarte.gdx.Dubles.RankingEmMemoria;
import missaomarte.gdx.toque.BotaoToque;
import missaomarte.gdx.toque.LayoutBotoes;
import missaomarte.gdx.toque.Retangulo;

/** Os botões de toque passam pelo mesmo {@code ControlePartida.tecla} das teclas. */
class ControlePartidaToqueTest {

    private final RankingEmMemoria repo = new RankingEmMemoria();

    private ControlePartida controle(Missao missao) {
        return new ControlePartida(Dubles.sessao(missao, Dificuldade.FACIL), Dubles.servico(repo));
    }

    private static Missao vitoria() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(1, 0)));
        return missao;
    }

    private static Missao derrota() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(3, 3)));
        missao.adicionarAsteroide(new Asteroide(new Posicao(1, 0)));
        return missao;
    }

    private static void toque(ControlePartida c, BotaoToque b) {
        c.tecla(Optional.of(b.acao()));
    }

    @Test
    @DisplayName("R4.4 um toque em cada seta joga exatamente um turno")
    void r4_4_umToqueUmTurnoNasSetas() {
        ControlePartida c = controle(vitoria());
        // Direita, baixo, cima, esquerda: o caminho fica dentro do mapa.
        BotaoToque[] caminho = {BotaoToque.DIREITA, BotaoToque.BAIXO, BotaoToque.CIMA, BotaoToque.ESQUERDA};
        int esperado = c.sessao().getMovimentos();
        for (BotaoToque b : caminho) {
            toque(c, b);
            esperado++;
            assertEquals(esperado, c.sessao().getMovimentos(), "um toque em " + b + " = um turno");
        }
    }

    @Test
    @DisplayName("R4.4 um toque em Embarcar gera um único resultado de turno")
    void r4_4_umToqueUmTurnoNoEmbarcar() {
        ControlePartida c = controle(vitoria());
        toque(c, BotaoToque.DIREITA);
        int movimentos = c.sessao().getMovimentos();

        toque(c, BotaoToque.EMBARCAR);

        assertTrue(c.ultimoResultado().isPresent());
        assertEquals(movimentos, c.sessao().getMovimentos(), "embarcar não anda");
    }

    @Test
    @DisplayName("R4.4 um ponto da tela cai em no máximo um botão, então um toque não vira dois turnos")
    void r4_4_umPontoNoMaximoUmBotao() {
        for (float largura : new float[] {800f, 1066f, 1200f, 1300f}) {
            LayoutBotoes layout = LayoutBotoes.calcular(largura, 600f);
            for (float x = -300f; x <= largura; x += 3f) {
                for (float y = 0f; y <= 600f; y += 3f) {
                    long botoes = 0;
                    for (Retangulo r : layout.retangulos().values()) {
                        if (r.contem(x, y)) {
                            botoes++;
                        }
                    }
                    assertTrue(botoes <= 1, "ponto (" + x + "," + y + ") em " + botoes + " botões");
                    assertEquals(botoes == 1, layout.botaoEm(x, y).isPresent());
                }
            }
        }
    }

    private void confereBotoesIgnorados(ControlePartida c) {
        assertTrue(c.terminada());
        int pontos = c.sessao().getPontos();
        int movimentos = c.sessao().getMovimentos();
        List<String> mensagens = c.mensagens();
        int salvamentos = repo.salvamentos;

        for (BotaoToque b : BotaoToque.values()) {
            toque(c, b);
            assertEquals(pontos, c.sessao().getPontos(), b + " não muda os pontos");
            assertEquals(movimentos, c.sessao().getMovimentos(), b + " não joga turno");
            assertEquals(mensagens, c.mensagens(), b + " não muda as mensagens");
            assertTrue(c.ultimoResultado().isEmpty(), b + " não deixa resultado de turno");
            assertEquals(salvamentos, repo.salvamentos, b + " não registra nada");
        }
        assertFalse(c.mensagens().isEmpty());
    }

    @Test
    @DisplayName("R4.5 depois da vitória nenhum dos seis botões joga turno nem abandona")
    void r4_5_aposAVitoriaBotoesIgnorados() {
        ControlePartida c = controle(vitoria());
        toque(c, BotaoToque.DIREITA);
        toque(c, BotaoToque.EMBARCAR);
        toque(c, BotaoToque.ESQUERDA);

        confereBotoesIgnorados(c);
    }

    @Test
    @DisplayName("R4.5 depois da derrota nenhum dos seis botões joga turno nem abandona")
    void r4_5_aposADerrotaBotoesIgnorados() {
        ControlePartida c = controle(derrota());
        toque(c, BotaoToque.DIREITA);
        toque(c, BotaoToque.EMBARCAR);
        toque(c, BotaoToque.EMBARCAR);

        confereBotoesIgnorados(c);
    }
}
