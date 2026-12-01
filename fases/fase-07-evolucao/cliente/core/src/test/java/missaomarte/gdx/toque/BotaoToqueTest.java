package missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Acao;

class BotaoToqueTest {

    @Test
    @DisplayName("R4.2 as setas viram o movimento das teclas equivalentes")
    void r4_2_setasViramMovimento() {
        assertEquals(Acao.CIMA, BotaoToque.CIMA.acao());
        assertEquals(Acao.BAIXO, BotaoToque.BAIXO.acao());
        assertEquals(Acao.ESQUERDA, BotaoToque.ESQUERDA.acao());
        assertEquals(Acao.DIREITA, BotaoToque.DIREITA.acao());
    }

    @Test
    @DisplayName("R4.2 Embarcar vira EMBARCAR e Abortar vira SAIR")
    void r4_2_embarcarEAbortar() {
        assertEquals(Acao.EMBARCAR, BotaoToque.EMBARCAR.acao());
        assertEquals(Acao.SAIR, BotaoToque.ABORTAR.acao());
    }

    @Test
    @DisplayName("R4.1 são seis botões, cada um com rótulo")
    void r4_1_seisBotoesComRotulo() {
        assertEquals(6, BotaoToque.values().length);
        for (BotaoToque b : BotaoToque.values()) {
            assertFalse(b.rotulo().isEmpty());
        }
    }
}
