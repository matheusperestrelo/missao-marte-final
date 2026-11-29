package missaomarte.gdx;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import missaomarte.application.Acao;
import missaomarte.application.GameSession;
import missaomarte.application.ResultadoPartida;
import missaomarte.application.ResultadoTurno;
import missaomarte.application.ResumoPartida;
import missaomarte.application.ranking.RankingException;
import missaomarte.application.ranking.RankingService;
import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.gdx.visual.ReacaoTurno;

/**
 * Controle da tela da Partida, sem libGDX. A regra do jogo continua na
 * {@link GameSession}; aqui ficam as mensagens do último turno, o registro
 * único do resultado e o destino do Enter.
 *
 * No modo convidado a vitória vai para o ranking local ({@link RankingService}).
 * No modo logado, vitória e derrota vão para o servidor ({@link EnvioPartida});
 * abortar não é enviado. Enquanto o envio está em andamento o Enter é ignorado.
 */
public class ControlePartida {

    public static final String ERRO_AO_SALVAR = "Não foi possível salvar o ranking: ";

    private final GameSession sessao;
    private final RankingService ranking;
    private final EnvioPartida envio; // nulo no modo convidado

    private Optional<Acao> ultimaAcao = Optional.empty();
    private Optional<ResultadoTurno> ultimoResultado = Optional.empty();
    private List<String> mensagens = Collections.emptyList();
    private boolean registrou;
    private boolean entrou;
    private String erroRanking;
    private Optional<String> causa = Optional.empty();

    /** Modo convidado: vitória gravada no ranking local. */
    public ControlePartida(GameSession sessao, RankingService ranking) {
        this(sessao, ranking, null);
    }

    /** Modo logado: vitória e derrota enviadas pelo {@code envio}. */
    public ControlePartida(GameSession sessao, RankingService ranking, EnvioPartida envio) {
        this.sessao = sessao;
        this.ranking = ranking;
        this.envio = envio;
    }

    /**
     * Executa um turno para a ação. Ação vazia (tecla desconhecida) e partida já
     * encerrada não fazem nada: nenhum turno é gasto e nada é registrado.
     */
    public void tecla(Optional<Acao> acao) {
        ultimaAcao = acao;
        ultimoResultado = Optional.empty();
        if (!acao.isPresent() || terminada() || abandonada()) {
            return;
        }
        ResultadoTurno turno = sessao.jogar(acao.get());
        ultimoResultado = Optional.of(turno);
        ReacaoTurno.de(turno, sessao.getMissao().getNave().posicao()).causa().ifPresent(c -> causa = Optional.of(c));
        if (abandonada()) {
            return;
        }
        mensagens = MensagensPainel.traduzir(turno);
        if (terminada() && !registrou) {
            registrarResultado();
        }
    }

    /**
     * Enter depois do fim: vitória vai ao Ranking, derrota ao Menu. Antes do fim,
     * ou enquanto a partida está sendo enviada ao servidor, não faz nada.
     */
    public DestinoFim enter() {
        if (envio != null && envio.enviando()) {
            return DestinoFim.NENHUM;
        }
        switch (sessao.getResultado()) {
            case VITORIA:
                return DestinoFim.RANKING;
            case DERROTA:
                return DestinoFim.MENU;
            default:
                return DestinoFim.NENHUM;
        }
    }

    /** Tecla R no fim da partida: tenta enviar de novo depois de uma falha (só no modo logado). */
    public void tentarEnviarDeNovo() {
        if (envio != null && terminada()) {
            envio.tentarDeNovo();
        }
    }

    /** Verdadeiro se a partida é do modo logado (resultado enviado ao servidor). */
    public boolean online() {
        return envio != null;
    }

    /** Linhas do envio para a caixa final; vazia no modo convidado. */
    public List<String> linhasEnvio() {
        return envio == null ? Collections.emptyList() : envio.linhas();
    }

    /** Verdadeiro enquanto a partida está sendo enviada (Enter bloqueado). */
    public boolean enviando() {
        return envio != null && envio.enviando();
    }

    /** Última ação recebida por {@link #tecla}, vazia se a tecla foi ignorada; o desenho a usa para girar a nave. */
    public Optional<Acao> ultimaAcao() {
        return ultimaAcao;
    }

    /** Resultado do último turno executado; vazio se a última tecla foi ignorada (nenhum turno rodou). */
    public Optional<ResultadoTurno> ultimoResultado() {
        return ultimoResultado;
    }

    /** Causa da derrota ("Nave destruída" ou "Pontuação zerada"); vazia antes do fim e na vitória. */
    public Optional<String> causa() {
        return causa;
    }

    public boolean abandonada() {
        return sessao.getResultado() == ResultadoPartida.ABORTADA;
    }

    /** Vitória ou derrota (o abandono sai direto da tela e não conta como fim). */
    public boolean terminada() {
        ResultadoPartida resultado = sessao.getResultado();
        return resultado == ResultadoPartida.VITORIA || resultado == ResultadoPartida.DERROTA;
    }

    /** Mensagens do último turno, mais o erro de gravação do ranking local, se houve. */
    public List<String> mensagens() {
        List<String> todas = new ArrayList<>(mensagens);
        if (erroRanking != null) {
            todas.add(erroRanking);
        }
        return todas;
    }

    public Optional<String> alerta() {
        return MensagensPainel.alerta(sessao.getMissao(), sessao.isEncerrada());
    }

    /** Se a vitória entrou no Top 10: local (convidado) ou global, pela posição devolvida pelo servidor (logado). */
    public boolean entrouNoRanking() {
        return envio == null ? entrou : envio.posicao().isPresent();
    }

    /** Posição no Top 10 global (só modo logado, depois do envio). */
    public Optional<Integer> posicaoGlobal() {
        return envio == null ? Optional.empty() : envio.posicao();
    }

    public ResumoPartida resumo() {
        return sessao.resumo();
    }

    public GameSession sessao() {
        return sessao;
    }

    private void registrarResultado() {
        registrou = true;
        if (envio != null) {
            PartidaConcluida.de(sessao.resumo(), sessao.getResultado()).ifPresent(envio::enviar);
            return;
        }
        if (sessao.getResultado() != ResultadoPartida.VITORIA) {
            return; // convidado: derrota não vai para o ranking local
        }
        try {
            entrou = ranking.registrar(sessao.resumo());
        } catch (RankingException e) {
            entrou = false;
            erroRanking = ERRO_AO_SALVAR + e.getMessage();
        }
    }
}
