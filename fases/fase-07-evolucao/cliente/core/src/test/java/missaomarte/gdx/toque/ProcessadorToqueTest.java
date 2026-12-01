package missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

class ProcessadorToqueTest {

    private final List<Integer> teclas = new ArrayList<>();
    private final InputAdapter tela = new InputAdapter() {
        @Override
        public boolean keyDown(int keycode) {
            teclas.add(keycode);
            return true;
        }
    };

    @Test
    @DisplayName("R6.8 o Voltar numa tela sem tratamento próprio vira Esc")
    void r6_8_voltarViraEsc() {
        ProcessadorToque p = new ProcessadorToque(tela, null);
        assertTrue(p.keyDown(Keys.BACK));
        assertEquals(List.of(Keys.ESCAPE), teclas);
    }

    @Test
    @DisplayName("R6.8 o Voltar numa tela ReageAoVoltar chama aoVoltar e não entrega Esc")
    void r6_8_voltarChamaAoVoltar() {
        int[] chamadas = {0};
        ProcessadorToque p = new ProcessadorToque(tela, () -> chamadas[0]++);
        assertTrue(p.keyDown(Keys.BACK));
        assertEquals(1, chamadas[0]);
        assertTrue(teclas.isEmpty());
    }

    @Test
    @DisplayName("R6.8 as outras teclas seguem direto para a tela")
    void r6_8_outrasTeclasPassam() {
        ProcessadorToque p = new ProcessadorToque(tela, () -> { });
        assertTrue(p.keyDown(Keys.ENTER));
        assertEquals(List.of(Keys.ENTER), teclas);
        assertFalse(p.keyUp(Keys.ENTER));
    }
}
