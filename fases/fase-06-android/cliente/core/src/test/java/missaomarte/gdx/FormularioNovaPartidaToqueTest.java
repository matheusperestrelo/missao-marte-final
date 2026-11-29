package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Dificuldade;
import missaomarte.gdx.FormularioNovaPartida.Etapa;

class FormularioNovaPartidaToqueTest {

    private final FormularioNovaPartida form = new FormularioNovaPartida();

    @Test
    @DisplayName("R6.4 definirNome aplica o texto da caixa nativa")
    void r6_4_definirNomeAplicaTexto() {
        form.definirNome("Ana Lima");
        assertEquals("Ana Lima", form.nome());
    }

    @Test
    @DisplayName("R6.4 definirNome substitui o nome anterior")
    void r6_4_definirNomeSubstitui() {
        form.caractere('x');
        form.definirNome("Bia");
        assertEquals("Bia", form.nome());
    }

    @Test
    @DisplayName("R6.4 definirNome corta em 20 caracteres")
    void r6_4_definirNomeCortaEm20() {
        form.definirNome("abcdefghijklmnopqrstuvwxyz");
        assertEquals("abcdefghijklmnopqrst", form.nome());
    }

    @Test
    @DisplayName("R6.4 definirNome remove caracteres de controle")
    void r6_4_definirNomeRemoveControle() {
        form.definirNome("A\nn\ta\u0007");
        assertEquals("Ana", form.nome());
    }

    @Test
    @DisplayName("R6.4 definirNome conta os 20 depois de remover o controle")
    void r6_4_definirNomeCortaDepoisDeRemoverControle() {
        form.definirNome("\n\nabcdefghijklmnopqrstuvw");
        assertEquals("abcdefghijklmnopqrst", form.nome());
    }

    @Test
    @DisplayName("R6.4 definirNome com texto nulo deixa o nome vazio")
    void r6_4_definirNomeNulo() {
        form.definirNome("Ana");
        form.definirNome(null);
        assertEquals("", form.nome());
    }

    @Test
    @DisplayName("R6.4 definirNome não muda o nome da conta")
    void r6_4_definirNomeNaoMudaNomeDaConta() {
        FormularioNovaPartida logado = new FormularioNovaPartida(Optional.of("Conta"));
        logado.definirNome("Outro");
        assertEquals("Conta", logado.nome());
    }

    @Test
    @DisplayName("R6.5 proximaDificuldade avança em ciclo")
    void r6_5_proximaDificuldadeEmCiclo() {
        assertEquals(Dificuldade.FACIL, form.selecionada());
        form.proximaDificuldade();
        assertEquals(Dificuldade.MEDIO, form.selecionada());
        form.proximaDificuldade();
        assertEquals(Dificuldade.DIFICIL, form.selecionada());
        form.proximaDificuldade();
        assertEquals(Dificuldade.FACIL, form.selecionada());
    }

    @Test
    @DisplayName("R6.6 comecar inicia na etapa do nome, com nome vazio")
    void r6_6_comecarNaEtapaDoNome() {
        assertEquals(Etapa.NOME, form.etapa());
        assertEquals(ResultadoFormulario.INICIAR, form.comecar());
        assertEquals("", form.nome());
    }

    @Test
    @DisplayName("R6.6 comecar inicia na etapa da dificuldade")
    void r6_6_comecarNaEtapaDaDificuldade() {
        form.enter();
        assertEquals(Etapa.DIFICULDADE, form.etapa());
        assertEquals(ResultadoFormulario.INICIAR, form.comecar());
    }
}
