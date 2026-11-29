package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ControleMenuVoltarTest {

    private final ControleMenu menu = new ControleMenu(Dubles.servico(new Dubles.RankingEmMemoria()));

    @Test
    @DisplayName("R6.8 o Voltar fora da confirmação pede para sair do jogo")
    void r6_8_voltarForaDaConfirmacaoSai() {
        assertEquals(ComandoMenu.SAIR, menu.voltar());
    }

    @Test
    @DisplayName("R6.8 o Voltar na confirmação cancela, como o Esc, e não sai")
    void r6_8_voltarNaConfirmacaoCancela() {
        menu.caractere('3');
        assertTrue(menu.confirmando());
        assertEquals(ComandoMenu.NADA, menu.voltar());
        assertFalse(menu.confirmando());
        assertEquals(ControleMenu.CANCELADO, menu.mensagem().orElseThrow());
    }

    @Test
    @DisplayName("R6.8 o Esc do teclado continua sem fechar o Menu")
    void r6_8_escNaoMudou() {
        assertEquals(ComandoMenu.NADA, menu.esc());
    }
}
