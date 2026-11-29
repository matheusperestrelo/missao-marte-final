package missaomarte.application.servidor;

import java.util.List;

/**
 * Porta para o servidor do ranking global. Todas as operações são assíncronas:
 * voltam na hora e entregam o resultado depois, pelo {@link Callback}. Quem
 * implementa garante que o callback roda na thread da interface.
 *
 * As telas e os controles conhecem só esta interface; o HTTP fica no adaptador.
 */
public interface ServidorDoJogo {

    /** Cria a conta. Não entra: o login é uma chamada separada. */
    void cadastrar(String nome, String senha, Callback<UsuarioCriado> callback);

    /** Faz o login e devolve a sessão (nome como cadastrado e token). */
    void entrar(String nome, String senha, Callback<Sessao> callback);

    /** Envia uma partida terminada (vitória ou derrota) para a conta da sessão. */
    void enviarPartida(Sessao sessao, PartidaConcluida partida, Callback<PartidaRegistrada> callback);

    /** Carrega o Top 10 global. */
    void carregarRanking(Sessao sessao, Callback<List<LinhaRankingGlobal>> callback);
}
