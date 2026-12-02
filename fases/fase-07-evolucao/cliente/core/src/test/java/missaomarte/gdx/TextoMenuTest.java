package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TextoMenuTest {

    @Test
    @DisplayName("Separa a tecla de atalho e o nome em maiúsculas")
    void separaAtalhoERotulo() {
        assertEquals("1", TextoMenu.atalho("1 - Jogar"));
        assertEquals("JOGAR", TextoMenu.rotulo("1 - Jogar"));
        assertEquals("ENTRAR / CRIAR CONTA", TextoMenu.rotulo("4 - Entrar / criar conta"));
    }

    @Test
    @DisplayName("Opção sem atalho fica só com o nome")
    void semAtalho() {
        assertEquals("", TextoMenu.atalho("Sair"));
        assertEquals("SAIR", TextoMenu.rotulo("Sair"));
    }

    @Test
    @DisplayName("Todas as opções reais do menu têm atalho e nome")
    void opcoesReais() {
        for (String opcao : ControleMenu.OPCOES_CONVIDADO) {
            assertEquals(1, TextoMenu.atalho(opcao).length(), opcao);
        }
        for (String opcao : ControleMenu.OPCOES_LOGADO) {
            assertEquals(1, TextoMenu.atalho(opcao).length(), opcao);
        }
    }
}
