package missaomarte.application.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Dificuldade;
import missaomarte.application.ResultadoPartida;
import missaomarte.application.ResumoPartida;

class TiposServidorTest {

    @Test
    @DisplayName("o toString da sessão não mostra o token")
    void sessaoEscondeToken() {
        Sessao sessao = new Sessao("Ana", "segredo.jwt.token");

        assertFalse(sessao.toString().contains("segredo"));
        assertTrue(sessao.toString().contains("Ana"));
    }

    @Test
    @DisplayName("resposta de sucesso tem valor; de erro tem mensagem e não tem valor")
    void resposta() {
        Resposta<String> ok = Resposta.sucesso("x");
        Resposta<String> erro = Resposta.falha("falhou");
        Resposta<String> expirada = Resposta.naoAutorizada("expirou");

        assertTrue(ok.ok());
        assertEquals("x", ok.valor());
        assertFalse(erro.ok());
        assertEquals(Optional.of("falhou"), erro.erro());
        assertFalse(erro.naoAutorizado());
        assertTrue(expirada.naoAutorizado());
        assertThrows(IllegalStateException.class, erro::valor);
    }

    @Test
    @DisplayName("vitória e derrota viram partida concluída; abortar e em andamento não")
    void partidaConcluida() {
        ResumoPartida resumo = new ResumoPartida("Ana", Dificuldade.MEDIO, 25, 14, 3, 61, true);

        PartidaConcluida vitoria = PartidaConcluida.de(resumo, ResultadoPartida.VITORIA).orElseThrow();

        assertEquals(new PartidaConcluida(Dificuldade.MEDIO, true, 25, 61, 14), vitoria);
        assertEquals("VITORIA", vitoria.resultado());
        assertEquals("DERROTA", PartidaConcluida.de(resumo, ResultadoPartida.DERROTA).orElseThrow().resultado());
        assertEquals(Optional.empty(), PartidaConcluida.de(resumo, ResultadoPartida.ABORTADA));
        assertEquals(Optional.empty(), PartidaConcluida.de(resumo, ResultadoPartida.EM_ANDAMENTO));
    }
}
