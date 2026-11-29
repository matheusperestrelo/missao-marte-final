package missaomarte.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import missaomarte.application.servidor.LinhaRankingGlobal;
import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.ServidorDoJogo;

/**
 * Ranking global, sem libGDX: o pedido é assíncrono, então a tela mostra um
 * dos estados carregando, pronto ou erro (nunca fica em branco). Um 401 descarta
 * a sessão e o jogador volta ao modo convidado.
 */
public class ControleRankingGlobal {

    public static final String CARREGANDO = "Carregando o ranking global...";
    public static final String SESSAO_EXPIRADA = "Sessão expirada: você voltou ao modo convidado.";

    public enum Estado { CARREGANDO, PRONTO, ERRO, SESSAO_EXPIRADA }

    private final ServidorDoJogo servidor;
    private final ContaAtual conta;

    private Estado estado = Estado.CARREGANDO;
    private List<LinhaRankingGlobal> linhas = Collections.emptyList();
    private String erro;

    public ControleRankingGlobal(ServidorDoJogo servidor, ContaAtual conta) {
        this.servidor = servidor;
        this.conta = conta;
    }

    /** Pede o ranking ao servidor. Sem sessão, vai direto para "sessão expirada". */
    public void carregar() {
        if (!conta.sessao().isPresent()) {
            estado = Estado.SESSAO_EXPIRADA;
            return;
        }
        estado = Estado.CARREGANDO;
        erro = null;
        servidor.carregarRanking(conta.sessao().get(), this::aoResponder);
    }

    /** Tecla R: recarrega depois de um erro. */
    public void tentarDeNovo() {
        if (estado == Estado.ERRO) {
            carregar();
        }
    }

    private void aoResponder(Resposta<List<LinhaRankingGlobal>> resposta) {
        if (resposta.ok()) {
            linhas = Collections.unmodifiableList(new ArrayList<>(resposta.valor()));
            estado = Estado.PRONTO;
        } else if (resposta.naoAutorizado()) {
            conta.sair();
            estado = Estado.SESSAO_EXPIRADA;
        } else {
            erro = resposta.erro().orElse("");
            estado = Estado.ERRO;
        }
    }

    public Estado estado() {
        return estado;
    }

    public List<LinhaRankingGlobal> linhas() {
        return linhas;
    }

    public Optional<String> erro() {
        return Optional.ofNullable(erro);
    }
}
