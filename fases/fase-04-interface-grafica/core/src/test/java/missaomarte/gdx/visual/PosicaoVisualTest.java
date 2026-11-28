package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PosicaoVisualTest {

    private static final float DELTA = 0.0001f;

    @Test
    @DisplayName("R2.1 anda 12 células por segundo em direção ao alvo")
    void r2_1_andaDozeCelulasPorSegundo() {
        PosicaoVisual p = new PosicaoVisual(0, 0);
        p.mirar(1, 0);

        p.avancar(1f / 24f);

        assertEquals(0.5f, p.x(), DELTA);
        assertEquals(0f, p.y(), DELTA);
        assertFalse(p.chegou());

        p.avancar(1f / 24f);
        assertEquals(1f, p.x(), DELTA);
        assertTrue(p.chegou());
    }

    @Test
    @DisplayName("R2.1 anda também para valores menores de x e y")
    void r2_1_andaParaTrasEParaCima() {
        PosicaoVisual p = new PosicaoVisual(2, 2);
        p.mirar(1, 3);

        p.avancar(1f / 24f);

        assertEquals(1.5f, p.x(), DELTA);
        assertEquals(2.5f, p.y(), DELTA);
    }

    @Test
    @DisplayName("R2.2 passo de tempo grande prende exatamente no alvo")
    void r2_2_deltaGrandePrendeNoAlvo() {
        PosicaoVisual p = new PosicaoVisual(0, 0);
        p.mirar(-3, 2);

        p.avancar(10f);

        assertEquals(-3f, p.x());
        assertEquals(2f, p.y());
        assertTrue(p.chegou());
    }

    @Test
    @DisplayName("R2.3 novo alvo no meio do caminho segue do ponto atual")
    void r2_3_novoAlvoSegueDoPontoAtual() {
        PosicaoVisual p = new PosicaoVisual(0, 0);
        p.mirar(1, 0);
        p.avancar(1f / 24f);

        p.mirar(1, 1);

        assertEquals(0.5f, p.x(), DELTA);
        assertEquals(0f, p.y(), DELTA);
        assertFalse(p.chegou());
        p.avancar(1f / 24f);
        assertEquals(1f, p.x(), DELTA);
        assertEquals(0.5f, p.y(), DELTA);
    }
}
