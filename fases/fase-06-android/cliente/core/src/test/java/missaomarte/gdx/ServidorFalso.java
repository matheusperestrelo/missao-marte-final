package missaomarte.gdx;

import java.util.ArrayList;
import java.util.List;

import missaomarte.application.servidor.Callback;
import missaomarte.application.servidor.LinhaRankingGlobal;
import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.PartidaRegistrada;
import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.ServidorDoJogo;
import missaomarte.application.servidor.Sessao;
import missaomarte.application.servidor.UsuarioCriado;

/**
 * Dublê da porta: guarda cada pedido e o callback, sem rede. O teste decide
 * quando e com o quê responder, como acontece de verdade (resposta depois).
 */
final class ServidorFalso implements ServidorDoJogo {

    final List<String> chamadas = new ArrayList<>();
    final List<PartidaConcluida> partidasEnviadas = new ArrayList<>();
    final List<Sessao> sessoesUsadas = new ArrayList<>();

    private Callback<UsuarioCriado> cadastro;
    private Callback<Sessao> login;
    private Callback<PartidaRegistrada> envio;
    private Callback<List<LinhaRankingGlobal>> ranking;

    @Override
    public void cadastrar(String nome, String senha, Callback<UsuarioCriado> callback) {
        chamadas.add("cadastrar " + nome + " " + senha);
        cadastro = callback;
    }

    @Override
    public void entrar(String nome, String senha, Callback<Sessao> callback) {
        chamadas.add("entrar " + nome + " " + senha);
        login = callback;
    }

    @Override
    public void enviarPartida(Sessao sessao, PartidaConcluida partida, Callback<PartidaRegistrada> callback) {
        chamadas.add("enviar");
        sessoesUsadas.add(sessao);
        partidasEnviadas.add(partida);
        envio = callback;
    }

    @Override
    public void carregarRanking(Sessao sessao, Callback<List<LinhaRankingGlobal>> callback) {
        chamadas.add("ranking");
        sessoesUsadas.add(sessao);
        ranking = callback;
    }

    void responderCadastro(Resposta<UsuarioCriado> r) {
        cadastro.aoTerminar(r);
    }

    void responderLogin(Resposta<Sessao> r) {
        login.aoTerminar(r);
    }

    void responderEnvio(Resposta<PartidaRegistrada> r) {
        envio.aoTerminar(r);
    }

    void responderRanking(Resposta<List<LinhaRankingGlobal>> r) {
        ranking.aoTerminar(r);
    }
}
