package missaomarte.gdx.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import missaomarte.application.servidor.Resposta;

class TradutorRespostaTest {

    private static final String PROBLEMA_401 = "{\"status\":401,\"detail\":\"Nome ou senha inválidos.\"}";

    @Test
    @DisplayName("código esperado devolve o valor lido")
    void sucesso() {
        Resposta<Integer> r = TradutorResposta.traduzir(200, "42", 200, Integer::parseInt, true);

        assertTrue(r.ok());
        assertEquals(42, r.valor());
    }

    @Test
    @DisplayName("corpo de sucesso ilegível vira erro amigável")
    void sucessoIlegivel() {
        Resposta<Integer> r = TradutorResposta.traduzir(200, "x", 200, Integer::parseInt, true);

        assertEquals(Optional.of(MensagensErro.RESPOSTA_INVALIDA), r.erro());
    }

    @Test
    @DisplayName("401 no login é senha errada: mostra o detail e não marca sessão expirada")
    void loginErrado() {
        Resposta<String> r = TradutorResposta.traduzir(401, PROBLEMA_401, 200, c -> c, false);

        assertEquals(Optional.of("Nome ou senha inválidos."), r.erro());
        assertFalse(r.naoAutorizado());
    }

    @Test
    @DisplayName("401 em rota protegida marca não autorizado (sessão expirada)")
    void sessaoExpirada() {
        Resposta<String> r = TradutorResposta.traduzir(401, "{\"detail\":\"Autenticação necessária.\"}", 200,
                c -> c, true);

        assertTrue(r.naoAutorizado());
        assertEquals(Optional.of(MensagensErro.SESSAO_EXPIRADA), r.erro());
    }

    @Test
    @DisplayName("409 do cadastro usa o detail do servidor")
    void nomeRepetido() {
        Resposta<String> r = TradutorResposta.traduzir(409, "{\"detail\":\"Nome já está em uso.\"}", 201,
                c -> c, false);

        assertEquals(Optional.of("Nome já está em uso."), r.erro());
    }

    @ParameterizedTest(name = "HTTP {0} sem ProblemDetail -> \"{1}\"")
    @CsvSource(delimiter = '|', value = {
            "400|Dados inválidos.",
            "401|Sessão expirada. Entre novamente.",
            "409|Esse nome já está em uso.",
            "500|O servidor encontrou um erro. Tente mais tarde.",
            "503|O servidor encontrou um erro. Tente mais tarde.",
            "418|Erro inesperado do servidor (HTTP 418)."
    })
    @DisplayName("sem ProblemDetail usa o texto padrão do código")
    void textoPadrao(int status, String esperado) {
        Resposta<String> r = TradutorResposta.traduzir(status, "<html>erro</html>", 200, c -> c, false);

        assertEquals(Optional.of(esperado), r.erro());
        assertFalse(r.erro().get().contains("html"), "nunca mostra o corpo bruto");
    }

    @Test
    @DisplayName("servidor desligado: \"não foi possível conectar\"; tempo esgotado tem texto próprio")
    void semResposta() {
        assertEquals(Optional.of(MensagensErro.SEM_CONEXAO),
                TradutorResposta.semResposta(new ConnectException("Connection refused")).erro());
        assertEquals(Optional.of(MensagensErro.TEMPO_ESGOTADO),
                TradutorResposta.semResposta(new SocketTimeoutException("Read timed out")).erro());
        assertEquals(Optional.of(MensagensErro.SEM_CONEXAO), TradutorResposta.semResposta(null).erro());
    }
}
