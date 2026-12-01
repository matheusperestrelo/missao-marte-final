package missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class LayoutBotoesTest {

    private static final Retangulo JOGO = new Retangulo(0, 0, 800, 600);

    private static float largura(float razao) {
        return 600 * razao;
    }

    private static void semSobreposicao(Map<BotaoToque, Retangulo> r) {
        for (BotaoToque a : BotaoToque.values()) {
            for (BotaoToque b : BotaoToque.values()) {
                if (a.ordinal() < b.ordinal()) {
                    assertFalse(r.get(a).intersecta(r.get(b)), a + " x " + b);
                }
            }
        }
    }

    private static void faixasLaterais(float larguraMundo) {
        Map<BotaoToque, Retangulo> r = LayoutBotoes.calcular(larguraMundo, 600).retangulos();
        assertEquals(6, r.size());
        semSobreposicao(r);
        for (Retangulo b : r.values()) {
            assertFalse(b.intersecta(JOGO), "fora da área do jogo");
            assertTrue(b.largura() > 0 && b.altura() > 0);
        }
        float faixa = (larguraMundo - 800) / 2f;
        for (BotaoToque b : new BotaoToque[] {BotaoToque.CIMA, BotaoToque.BAIXO,
                BotaoToque.ESQUERDA, BotaoToque.DIREITA}) {
            Retangulo ret = r.get(b);
            assertTrue(ret.x() + ret.largura() <= 0 && ret.x() >= -faixa, b + " na faixa da esquerda");
        }
        for (BotaoToque b : new BotaoToque[] {BotaoToque.EMBARCAR, BotaoToque.ABORTAR}) {
            Retangulo ret = r.get(b);
            assertTrue(ret.x() >= 800 && ret.x() + ret.largura() <= 800 + faixa, b + " na faixa da direita");
        }
        // setas em cruz
        Retangulo c = r.get(BotaoToque.CIMA);
        Retangulo bx = r.get(BotaoToque.BAIXO);
        Retangulo e = r.get(BotaoToque.ESQUERDA);
        Retangulo d = r.get(BotaoToque.DIREITA);
        assertTrue(c.y() > bx.y());
        assertEquals(c.x(), bx.x(), 0.001f);
        assertTrue(e.x() < d.x());
        assertEquals(e.y(), d.y(), 0.001f);
        // Abortar menor e acima de Embarcar
        Retangulo emb = r.get(BotaoToque.EMBARCAR);
        Retangulo abo = r.get(BotaoToque.ABORTAR);
        assertTrue(abo.y() > emb.y());
        assertTrue(abo.largura() * abo.altura() < emb.largura() * emb.altura());
    }

    @Test
    @DisplayName("R5.3 em 16:9 nenhum botão se sobrepõe a outro")
    void r5_3_16por9SemSobreposicao() {
        semSobreposicao(LayoutBotoes.calcular(largura(16f / 9f), 600).retangulos());
    }

    @Test
    @DisplayName("R5.2 e R5.3 em 18:9 as setas ficam em cruz na esquerda e Embarcar/Abortar na direita")
    void r5_2_18por9() {
        faixasLaterais(largura(2f));
    }

    @Test
    @DisplayName("R5.2 e R5.3 em 19,5:9 as setas ficam em cruz na esquerda e Embarcar/Abortar na direita")
    void r5_2_19e5por9() {
        faixasLaterais(largura(19.5f / 9f));
    }

    @Test
    @DisplayName("R5.2 no limite exato da faixa (150 por lado) ainda usa as faixas")
    void r5_2_limiteExato() {
        faixasLaterais(800 + 2 * 150);
    }

    @Test
    @DisplayName("R5.4 abaixo do limite os botões vão para os cantos de baixo sobre o jogo, sem se sobrepor")
    void r5_4_abaixoDoLimite() {
        for (float w : new float[] {800f, largura(16f / 9f), 800 + 2 * 149.9f}) {
            Map<BotaoToque, Retangulo> r = LayoutBotoes.calcular(w, 600).retangulos();
            semSobreposicao(r);
            for (Map.Entry<BotaoToque, Retangulo> en : r.entrySet()) {
                Retangulo b = en.getValue();
                assertTrue(b.x() >= 0 && b.x() + b.largura() <= 800, en.getKey() + " dentro do jogo");
                assertTrue(b.y() >= 0 && b.y() + b.altura() <= 300, en.getKey() + " na metade de baixo");
            }
            assertTrue(r.get(BotaoToque.DIREITA).x() + r.get(BotaoToque.DIREITA).largura() <= 400);
            assertTrue(r.get(BotaoToque.EMBARCAR).x() >= 400);
            assertTrue(r.get(BotaoToque.ABORTAR).x() >= 400);
        }
    }

    @Test
    @DisplayName("R5.5 tamanhos diferentes de tela dão layouts diferentes")
    void r5_5_recalculaPorTamanho() {
        Map<BotaoToque, Retangulo> estreito = LayoutBotoes.calcular(800, 600).retangulos();
        Map<BotaoToque, Retangulo> largo = LayoutBotoes.calcular(1300, 600).retangulos();
        assertNotEquals(estreito, largo);
        assertNotEquals(largo, LayoutBotoes.calcular(1100, 600).retangulos());
    }

    @Test
    @DisplayName("R4.2 o toque no centro de cada botão devolve o próprio botão")
    void r4_2_botaoEmCentro() {
        for (float w : new float[] {800f, 1300f}) {
            LayoutBotoes layout = LayoutBotoes.calcular(w, 600);
            for (Map.Entry<BotaoToque, Retangulo> en : layout.retangulos().entrySet()) {
                Retangulo b = en.getValue();
                assertEquals(Optional.of(en.getKey()),
                        layout.botaoEm(b.x() + b.largura() / 2, b.y() + b.altura() / 2));
            }
        }
    }

    @Test
    @DisplayName("R4.3 o toque fora de todos os botões não devolve botão")
    void r4_3_foraDeTodos() {
        LayoutBotoes layout = LayoutBotoes.calcular(1300, 600);
        assertEquals(Optional.empty(), layout.botaoEm(400, 300));
        assertEquals(Optional.empty(), layout.botaoEm(-5000, -5000));
        assertEquals(Optional.empty(), LayoutBotoes.calcular(800, 600).botaoEm(400, 500));
    }
}
