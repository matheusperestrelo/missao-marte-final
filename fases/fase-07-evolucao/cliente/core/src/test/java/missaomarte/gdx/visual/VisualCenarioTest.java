package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import missaomarte.domain.Cenario;
import missaomarte.gdx.catalogo.Imagem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VisualCenarioTest {

    @Test
    @DisplayName("Marte mantém o fundo e o terreno de sempre")
    void marteClassico() {
        assertEquals(Imagem.FUNDO, VisualCenario.fundo(Cenario.MARTE));
        assertEquals(Imagem.TERRENO, VisualCenario.terreno(Cenario.MARTE));
    }

    @Test
    @DisplayName("Cada cenário novo tem fundo e terreno próprios")
    void cenariosNovos() {
        assertEquals(Imagem.FUNDO_DESERTO, VisualCenario.fundo(Cenario.DESERTO));
        assertEquals(Imagem.TERRENO_DESERTO, VisualCenario.terreno(Cenario.DESERTO));
        assertEquals(Imagem.FUNDO_GELO, VisualCenario.fundo(Cenario.GELO));
        assertEquals(Imagem.TERRENO_GELO, VisualCenario.terreno(Cenario.GELO));
        assertEquals(Imagem.FUNDO_FORTALEZA, VisualCenario.fundo(Cenario.FORTALEZA));
        assertEquals(Imagem.TERRENO_FORTALEZA, VisualCenario.terreno(Cenario.FORTALEZA));
        for (Cenario cenario : Cenario.values()) {
            assertNotEquals(VisualCenario.fundo(cenario), VisualCenario.terreno(cenario));
        }
    }
}
