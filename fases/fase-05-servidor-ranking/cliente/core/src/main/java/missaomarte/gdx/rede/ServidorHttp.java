package missaomarte.gdx.rede;

import java.util.List;
import java.util.function.Function;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;

import missaomarte.application.servidor.Callback;
import missaomarte.application.servidor.LinhaRankingGlobal;
import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.PartidaRegistrada;
import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.ServidorDoJogo;
import missaomarte.application.servidor.Sessao;
import missaomarte.application.servidor.UsuarioCriado;

/**
 * Adaptador HTTP da porta {@link ServidorDoJogo}, com {@code Gdx.net}.
 *
 * O {@code sendHttpRequest} não bloqueia: a resposta chega numa thread de rede.
 * Por isso o corpo é lido lá e <b>todo</b> resultado (sucesso, erro, falha de
 * conexão ou cancelamento) volta para a thread da interface com
 * {@code Gdx.app.postRunnable}. Nada aqui grava em log o token ou a senha.
 */
public class ServidorHttp implements ServidorDoJogo {

    /** Tempo limite de cada requisição. */
    public static final int TEMPO_LIMITE_MS = 10_000;

    private final String endereco;

    /** @param endereco por exemplo {@code http://localhost:8080} (barra final é ignorada) */
    public ServidorHttp(String endereco) {
        this.endereco = endereco.endsWith("/") ? endereco.substring(0, endereco.length() - 1) : endereco;
    }

    @Override
    public void cadastrar(String nome, String senha, Callback<UsuarioCriado> callback) {
        enviar(Net.HttpMethods.POST, "/api/usuarios", null, JsonServidor.credenciais(nome, senha),
                201, JsonServidor::usuario, false, callback);
    }

    @Override
    public void entrar(String nome, String senha, Callback<Sessao> callback) {
        enviar(Net.HttpMethods.POST, "/api/auth/login", null, JsonServidor.credenciais(nome, senha),
                200, corpo -> JsonServidor.sessao(corpo, nome), false, callback);
    }

    @Override
    public void enviarPartida(Sessao sessao, PartidaConcluida partida, Callback<PartidaRegistrada> callback) {
        enviar(Net.HttpMethods.POST, "/api/partidas", sessao, JsonServidor.partida(partida),
                201, JsonServidor::partidaRegistrada, true, callback);
    }

    @Override
    public void carregarRanking(Sessao sessao, Callback<List<LinhaRankingGlobal>> callback) {
        enviar(Net.HttpMethods.GET, "/api/ranking", sessao, null,
                200, JsonServidor::ranking, true, callback);
    }

    private <T> void enviar(String metodo, String rota, Sessao sessao, String corpo, int esperado,
                            Function<String, T> leitor, boolean protegida, Callback<T> callback) {
        HttpRequestBuilder construtor = new HttpRequestBuilder()
                .newRequest()
                .method(metodo)
                .url(endereco + rota)
                .timeout(TEMPO_LIMITE_MS)
                .header("Accept", "application/json");
        if (corpo != null) {
            construtor.header("Content-Type", "application/json").content(corpo);
        }
        if (sessao != null) {
            construtor.header("Authorization", "Bearer " + sessao.token());
        }
        Net.HttpRequest requisicao = construtor.build();

        Gdx.net.sendHttpRequest(requisicao, new Net.HttpResponseListener() {
            @Override
            public void handleHttpResponse(Net.HttpResponse resposta) {
                int status = resposta.getStatus().getStatusCode();
                String texto = resposta.getResultAsString(); // lido aqui, na thread de rede
                Resposta<T> traduzida = TradutorResposta.traduzir(status, texto, esperado, leitor, protegida);
                Gdx.app.postRunnable(() -> callback.aoTerminar(traduzida));
            }

            @Override
            public void failed(Throwable erro) {
                Resposta<T> traduzida = TradutorResposta.semResposta(erro);
                Gdx.app.postRunnable(() -> callback.aoTerminar(traduzida));
            }

            @Override
            public void cancelled() {
                Gdx.app.postRunnable(() -> callback.aoTerminar(Resposta.falha(MensagensErro.SEM_CONEXAO)));
            }
        });
    }

    @Override
    public String toString() {
        return "ServidorHttp[" + endereco + "]";
    }
}
