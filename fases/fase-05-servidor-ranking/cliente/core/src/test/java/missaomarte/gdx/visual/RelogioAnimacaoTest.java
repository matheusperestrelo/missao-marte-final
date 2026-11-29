package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RelogioAnimacaoTest {

    @Test
    @DisplayName("R1.2 quadro 0 antes de 0,2 s, 1 até 0,4 s e volta a 0")
    void r1_2_quadroEmLacoTrocaACada200ms() {
        RelogioAnimacao relogio = new RelogioAnimacao();
        assertEquals(0, relogio.quadroEmLaco(2, RelogioAnimacao.LACO));

        relogio.avancar(0.19f);
        assertEquals(0, relogio.quadroEmLaco(2, RelogioAnimacao.LACO));

        relogio.avancar(0.02f);
        assertEquals(1, relogio.quadroEmLaco(2, RelogioAnimacao.LACO));

        relogio.avancar(0.2f);
        assertEquals(0, relogio.quadroEmLaco(2, RelogioAnimacao.LACO));
    }

    @Test
    @DisplayName("R1.2 constantes: laço 0,2 s e explosão 0,08 s")
    void r1_2_constantes() {
        assertEquals(0.2f, RelogioAnimacao.LACO);
        assertEquals(0.08f, RelogioAnimacao.EXPLOSAO);
    }
}
