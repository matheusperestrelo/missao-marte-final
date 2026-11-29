package missaomarte.gdx.rede;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

import missaomarte.application.Dificuldade;
import missaomarte.application.servidor.LinhaRankingGlobal;
import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.PartidaRegistrada;
import missaomarte.application.servidor.Sessao;
import missaomarte.application.servidor.UsuarioCriado;

/** Sem rede e sem janela: o JsonWriter e o JsonReader do libGDX são Java puro. */
class JsonServidorTest {

    private static JsonValue ler(String json) {
        return new JsonReader().parse(json);
    }

    @Test
    @DisplayName("senha com aspas e barra (a\"b\\c) é escapada e volta igual")
    void credenciaisEscapamAspasEBarra() {
        String json = JsonServidor.credenciais("ana_1", "a\"b\\c");

        JsonValue lido = ler(json);

        assertEquals("ana_1", lido.getString("nome"));
        assertEquals("a\"b\\c", lido.getString("senha"));
        assertTrue(json.contains("\\\""), "a aspa foi escapada: " + json);
        assertTrue(json.contains("\\\\"), "a barra foi escapada: " + json);
    }

    @Test
    @DisplayName("acentos, chaves e quebra de linha não quebram o JSON")
    void credenciaisComCaracteresEspeciais() {
        String senha = "çãé {}[],: \n fim";
        assertEquals(senha, ler(JsonServidor.credenciais("x", senha)).getString("senha"));
    }

    @Test
    @DisplayName("partida com pontuação negativa vira número negativo e enums em maiúsculas")
    void partidaComNegativos() {
        PartidaConcluida partida = new PartidaConcluida(Dificuldade.DIFICIL, false, -7, 42, 30);

        JsonValue lido = ler(JsonServidor.partida(partida));

        assertEquals("DIFICIL", lido.getString("dificuldade"));
        assertEquals("DERROTA", lido.getString("resultado"));
        assertEquals(-7, lido.getInt("pontuacao"));
        assertEquals(42, lido.getInt("duracaoSegundos"));
        assertEquals(30, lido.getInt("movimentos"));
        assertTrue(lido.get("pontuacao").isNumber());
    }

    @Test
    @DisplayName("lê o token do login e guarda o nome digitado")
    void lerToken() {
        String corpo = "{\"token\":\"eyJ.abc.def\",\"tipo\":\"Bearer\",\"expiraEmSegundos\":7200}";

        Sessao sessao = JsonServidor.sessao(corpo, "Ana");

        assertEquals("eyJ.abc.def", sessao.token());
        assertEquals("Ana", sessao.nome());
    }

    @Test
    @DisplayName("resposta de login sem token é recusada")
    void loginSemToken() {
        assertThrows(IllegalArgumentException.class, () -> JsonServidor.sessao("{\"tipo\":\"Bearer\"}", "Ana"));
        assertThrows(IllegalArgumentException.class, () -> JsonServidor.sessao("isto não é json", "Ana"));
    }

    @Test
    @DisplayName("lê o usuário criado")
    void lerUsuario() {
        assertEquals(new UsuarioCriado(5, "Ana_1"), JsonServidor.usuario("{\"id\":5,\"nome\":\"Ana_1\"}"));
    }

    @Test
    @DisplayName("lê a partida registrada com posição e com posição nula")
    void lerPartidaRegistrada() {
        String comPosicao = "{\"id\":9,\"dificuldade\":\"FACIL\",\"resultado\":\"VITORIA\",\"pontuacao\":40,"
                + "\"duracaoSegundos\":10,\"movimentos\":12,\"dataHora\":\"2026-11-29T17:00:00Z\",\"posicaoRanking\":3}";
        String semPosicao = comPosicao.replace("\"posicaoRanking\":3", "\"posicaoRanking\":null");

        assertEquals(new PartidaRegistrada(9, Optional.of(3)), JsonServidor.partidaRegistrada(comPosicao));
        PartidaRegistrada nula = JsonServidor.partidaRegistrada(semPosicao);
        assertEquals(Optional.empty(), nula.posicaoRanking());
        assertFalse(nula.entrouNoTop10());
    }

    @Test
    @DisplayName("lê as linhas do ranking na ordem recebida")
    void lerRanking() {
        String corpo = "[{\"posicao\":1,\"nome\":\"Bia\",\"pontuacao\":80,\"dificuldade\":\"MEDIO\","
                + "\"duracaoSegundos\":30,\"movimentos\":25,\"dataHora\":\"2026-11-29T17:03:12.5Z\"},"
                + "{\"posicao\":2,\"nome\":\"Ana\",\"pontuacao\":-1,\"dificuldade\":\"FACIL\","
                + "\"duracaoSegundos\":0,\"movimentos\":0,\"dataHora\":\"2026-11-28T09:00:00Z\"}]";

        List<LinhaRankingGlobal> linhas = JsonServidor.ranking(corpo);

        assertEquals(2, linhas.size());
        assertEquals(new LinhaRankingGlobal(1, "Bia", 80, "MEDIO", 30, 25, "2026-11-29T17:03:12.5Z"), linhas.get(0));
        assertEquals(-1, linhas.get(1).pontuacao());
    }

    @Test
    @DisplayName("ranking vazio vira lista vazia")
    void rankingVazio() {
        assertTrue(JsonServidor.ranking("[]").isEmpty());
    }

    @Test
    @DisplayName("ranking que não é lista é recusado")
    void rankingQueNaoELista() {
        assertThrows(IllegalArgumentException.class, () -> JsonServidor.ranking("{\"posicao\":1}"));
    }

    @Test
    @DisplayName("mensagem do ProblemDetail: detail e itens de erros")
    void mensagemDoProblemDetail() {
        assertEquals(Optional.of("Nome ou senha inválidos."),
                JsonServidor.mensagemDeErro("{\"type\":\"about:blank\",\"title\":\"Unauthorized\",\"status\":401,"
                        + "\"detail\":\"Nome ou senha inválidos.\"}"));
        assertEquals(Optional.of("Dados inválidos. (nome: tamanho deve ser entre 3 e 20)"),
                JsonServidor.mensagemDeErro("{\"status\":400,\"detail\":\"Dados inválidos.\","
                        + "\"erros\":[{\"campo\":\"nome\",\"mensagem\":\"tamanho deve ser entre 3 e 20\"}]}"));
    }

    @Test
    @DisplayName("corpo que não é ProblemDetail não vira mensagem (nunca o corpo bruto)")
    void corpoSemProblemDetail() {
        assertEquals(Optional.empty(), JsonServidor.mensagemDeErro("<html>502 Bad Gateway</html>"));
        assertEquals(Optional.empty(), JsonServidor.mensagemDeErro(""));
        assertEquals(Optional.empty(), JsonServidor.mensagemDeErro(null));
        assertEquals(Optional.empty(), JsonServidor.mensagemDeErro("[1,2]"));
        assertEquals(Optional.empty(), JsonServidor.mensagemDeErro("{\"status\":500}"));
    }
}
