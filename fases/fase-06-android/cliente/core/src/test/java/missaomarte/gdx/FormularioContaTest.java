package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.gdx.FormularioConta.Campo;
import missaomarte.gdx.FormularioConta.Modo;

class FormularioContaTest {

    private final FormularioConta f = new FormularioConta();

    private void digitar(String texto) {
        for (char c : texto.toCharArray()) {
            f.caractere(c);
        }
    }

    @Test
    @DisplayName("começa no nome, no modo Entrar")
    void inicio() {
        assertEquals(Campo.NOME, f.campo());
        assertEquals(Modo.ENTRAR, f.modo());
        assertEquals("", f.nome());
    }

    @Test
    @DisplayName("digita no campo ativo; Tab troca entre nome e senha")
    void trocaDeCampo() {
        digitar("ana");
        f.trocarCampo();
        digitar("segredo1");
        f.trocarCampo();
        digitar("_2");

        assertEquals("ana_2", f.nome());
        assertEquals("segredo1", f.senha());
        assertEquals(Campo.NOME, f.campo());
    }

    @Test
    @DisplayName("a senha aparece mascarada, um asterisco por caractere")
    void senhaMascarada() {
        f.trocarCampo();
        digitar("a\"b\\c");

        assertEquals("*****", f.senhaMascarada());
        assertEquals("a\"b\\c", f.senha());
        assertFalse(f.toString().contains("a\"b"), "o toString não mostra a senha");
    }

    @Test
    @DisplayName("F2 alterna entre entrar e criar conta sem apagar o que foi digitado")
    void alternarModo() {
        digitar("ana");
        f.alternarModo();
        assertEquals(Modo.CRIAR_CONTA, f.modo());
        f.alternarModo();
        assertEquals(Modo.ENTRAR, f.modo());
        assertEquals("ana", f.nome());
    }

    @Test
    @DisplayName("Backspace apaga no campo ativo; teclas de controle são ignoradas")
    void apagarEControle() {
        digitar("anx");
        f.apagar();
        digitar("a\t\n\r\b");

        assertEquals("ana", f.nome());
        f.trocarCampo();
        f.apagar(); // senha vazia: nada acontece
        assertEquals("", f.senha());
    }

    @Test
    @DisplayName("o nome tem no máximo 20 caracteres")
    void limiteDoNome() {
        digitar("a".repeat(30));
        assertEquals(FormularioConta.MAX_NOME, f.nome().length());
    }

    @Test
    @DisplayName("sem nome ou sem senha há um problema; com os dois pode enviar")
    void problema() {
        assertEquals(Optional.of("Digite o nome."), f.problema());
        digitar("ana");
        assertEquals(Optional.of("Digite a senha."), f.problema());
        f.trocarCampo();
        digitar("x");
        assertTrue(f.problema().isEmpty());
    }

    @Test
    @DisplayName("limpar a senha mantém o nome")
    void limparSenha() {
        digitar("ana");
        f.trocarCampo();
        digitar("senha123");
        f.limparSenha();

        assertEquals("ana", f.nome());
        assertEquals("", f.senha());
    }
}
