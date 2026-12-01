package missaomarte.gdx;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.PartidaRegistrada;
import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.ServidorDoJogo;

/**
 * Envio da partida terminada ao servidor (modo logado), sem libGDX.
 * Enquanto envia, o Enter do fim de partida fica bloqueado; se falhar, mostra o
 * motivo e {@code R} tenta de novo. Um 401 descarta a sessão (volta a convidado).
 */
public class EnvioPartida {

    public static final String ENVIANDO = "Enviando a partida ao servidor...";
    public static final String ENVIADA = "Partida enviada ao ranking global.";
    public static final String TENTAR_DE_NOVO = "R tenta de novo · Enter continua sem enviar";
    public static final String SESSAO_EXPIRADA = "Sessão expirada: você voltou ao modo convidado.";

    public enum Estado { NAO_ENVIADA, ENVIANDO, ENVIADA, FALHOU, SESSAO_EXPIRADA }

    private final ServidorDoJogo servidor;
    private final ContaAtual conta;

    private Estado estado = Estado.NAO_ENVIADA;
    private PartidaConcluida partida;
    private Optional<Integer> posicao = Optional.empty();
    private String motivo;

    public EnvioPartida(ServidorDoJogo servidor, ContaAtual conta) {
        this.servidor = servidor;
        this.conta = conta;
    }

    /** Envia uma única vez; chamadas seguintes são ignoradas. */
    public void enviar(PartidaConcluida concluida) {
        if (estado != Estado.NAO_ENVIADA) {
            return;
        }
        this.partida = concluida;
        disparar();
    }

    /** Tecla R: só tem efeito depois de uma falha. */
    public void tentarDeNovo() {
        if (estado == Estado.FALHOU) {
            disparar();
        }
    }

    private void disparar() {
        if (!conta.sessao().isPresent()) {
            estado = Estado.SESSAO_EXPIRADA;
            return;
        }
        estado = Estado.ENVIANDO;
        motivo = null;
        servidor.enviarPartida(conta.sessao().get(), partida, this::aoResponder);
    }

    private void aoResponder(Resposta<PartidaRegistrada> resposta) {
        if (resposta.ok()) {
            estado = Estado.ENVIADA;
            posicao = resposta.valor().posicaoRanking();
        } else if (resposta.naoAutorizado()) {
            conta.sair();
            estado = Estado.SESSAO_EXPIRADA;
        } else {
            estado = Estado.FALHOU;
            motivo = resposta.erro().orElse("");
        }
    }

    public Estado estado() {
        return estado;
    }

    public boolean enviando() {
        return estado == Estado.ENVIANDO;
    }

    /** Posição no Top 10 global depois do envio, se entrou. */
    public Optional<Integer> posicao() {
        return posicao;
    }

    /** Linhas para a caixa de fim de partida. */
    public List<String> linhas() {
        List<String> linhas = new ArrayList<>();
        switch (estado) {
            case ENVIANDO:
                linhas.add(ENVIANDO);
                break;
            case ENVIADA:
                linhas.add(ENVIADA);
                if (partida != null && partida.vitoria()) {
                    linhas.add(posicao.map(p -> "Posição no Top 10 global: " + p + "º")
                            .orElse("Não entrou no Top 10 global."));
                }
                break;
            case FALHOU:
                linhas.add("Falha ao enviar: " + motivo);
                linhas.add(TENTAR_DE_NOVO);
                break;
            case SESSAO_EXPIRADA:
                linhas.add(SESSAO_EXPIRADA);
                break;
            case NAO_ENVIADA:
            default:
                break;
        }
        return linhas;
    }
}
