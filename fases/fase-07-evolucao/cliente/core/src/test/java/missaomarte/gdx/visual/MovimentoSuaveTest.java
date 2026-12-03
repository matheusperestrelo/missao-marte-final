package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.domain.ElementoMapa;
import missaomarte.domain.Posicao;
import missaomarte.domain.Teletransportavel;
import missaomarte.domain.TipoElemento;

class MovimentoSuaveTest {

    private static final float DELTA = 0.0001f;

    private static final class Movel implements ElementoMapa {
        private Posicao posicao;

        Movel(int x, int y) {
            this.posicao = new Posicao(x, y);
        }

        void irPara(int x, int y) {
            this.posicao = new Posicao(x, y);
        }

        @Override
        public Posicao posicao() {
            return posicao;
        }

        @Override
        public TipoElemento tipo() {
            return TipoElemento.NAVE;
        }
    }

    @Test
    @DisplayName("R2.1 elemento conhecido que mudou de posição desliza a 12 células por segundo")
    void r2_1_elementoDesliza() {
        Movel nave = new Movel(0, 0);
        MovimentoSuave movimento = new MovimentoSuave();
        movimento.sincronizar(List.of(nave));

        nave.irPara(1, 0);
        movimento.sincronizar(List.of(nave));
        movimento.avancar(1f / 24f);

        assertEquals(0.5f, movimento.posicao(nave).x(), DELTA);
        assertFalse(movimento.todosChegaram());
    }

    @Test
    @DisplayName("R2.1 elemento novo nasce já na posição lógica")
    void r2_1_elementoNovoNasceNoLugar() {
        Movel inimigo = new Movel(3, -2);
        MovimentoSuave movimento = new MovimentoSuave();

        movimento.sincronizar(List.of(inimigo));

        assertEquals(3f, movimento.posicao(inimigo).x());
        assertEquals(-2f, movimento.posicao(inimigo).y());
        assertTrue(movimento.todosChegaram());
    }

    @Test
    @DisplayName("R2.2 passo de tempo maior que o necessário prende no alvo")
    void r2_2_deltaGrandePrendeNoAlvo() {
        Movel nave = new Movel(0, 0);
        MovimentoSuave movimento = new MovimentoSuave();
        movimento.sincronizar(List.of(nave));
        nave.irPara(2, 1);
        movimento.sincronizar(List.of(nave));

        movimento.avancar(5f);

        assertEquals(2f, movimento.posicao(nave).x());
        assertEquals(1f, movimento.posicao(nave).y());
        assertTrue(movimento.todosChegaram());
    }

    @Test
    @DisplayName("R2.3 novo alvo antes de terminar segue do ponto onde está")
    void r2_3_novoAlvoSegueDoPontoAtual() {
        Movel nave = new Movel(0, 0);
        MovimentoSuave movimento = new MovimentoSuave();
        movimento.sincronizar(List.of(nave));
        nave.irPara(1, 0);
        movimento.sincronizar(List.of(nave));
        movimento.avancar(1f / 24f);

        nave.irPara(2, 0);
        movimento.sincronizar(List.of(nave));

        assertEquals(0.5f, movimento.posicao(nave).x(), DELTA);
        movimento.avancar(1f / 12f);
        assertEquals(1.5f, movimento.posicao(nave).x(), DELTA);
    }

    @Test
    @DisplayName("R2.1 elemento que saiu do mapa deixa de ser acompanhado")
    void r2_1_elementoRemovidoSai() {
        Movel passageiro = new Movel(1, 1);
        Movel nave = new Movel(0, 0);
        MovimentoSuave movimento = new MovimentoSuave();
        movimento.sincronizar(List.of(nave, passageiro));
        passageiro.irPara(5, 5);

        movimento.sincronizar(List.of(nave));

        // O removido nem entra mais na conta de "todos chegaram".
        passageiro.irPara(-5, -5);
        assertTrue(movimento.todosChegaram());
        assertEquals(null, movimento.posicao(passageiro));
    }

    /** Elemento que conta teletransportes, como o pirata. */
    private static final class Fujao implements ElementoMapa, Teletransportavel {
        private Posicao posicao;
        private int saltos;

        Fujao(int x, int y) {
            this.posicao = new Posicao(x, y);
        }

        void fugirPara(int x, int y) {
            this.posicao = new Posicao(x, y);
            saltos++;
        }

        void andarPara(int x, int y) {
            this.posicao = new Posicao(x, y);
        }

        @Override
        public Posicao posicao() {
            return posicao;
        }

        @Override
        public TipoElemento tipo() {
            return TipoElemento.PIRATA;
        }

        @Override
        public int teletransportes() {
            return saltos;
        }
    }

    @Test
    @DisplayName("Teletransporte (fuga do pirata) reaparece no destino, sem deslizar")
    void teletransporteReaparece() {
        Fujao pirata = new Fujao(1, 0);
        MovimentoSuave movimento = new MovimentoSuave();
        movimento.sincronizar(List.of(pirata));

        pirata.fugirPara(-4, 3);
        movimento.sincronizar(List.of(pirata));

        assertEquals(-4f, movimento.posicao(pirata).x(), DELTA);
        assertEquals(3f, movimento.posicao(pirata).y(), DELTA);
        assertTrue(movimento.todosChegaram());

        pirata.andarPara(-3, 3);
        movimento.sincronizar(List.of(pirata));
        assertFalse(movimento.todosChegaram(), "depois da fuga, o passo comum volta a deslizar");
    }

    @Test
    @DisplayName("Andar duas casas de uma vez (gelo) desliza, não teletransporta")
    void deslizeNoGeloNaoTeletransporta() {
        Movel nave = new Movel(0, 0);
        MovimentoSuave movimento = new MovimentoSuave();
        movimento.sincronizar(List.of(nave));

        nave.irPara(2, 0);
        movimento.sincronizar(List.of(nave));
        movimento.avancar(0.1f);

        assertEquals(1.2f, movimento.posicao(nave).x(), DELTA);
        assertFalse(movimento.todosChegaram());
    }
}
