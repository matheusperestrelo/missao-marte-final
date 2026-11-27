package missaomarte.gdx;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import missaomarte.application.Acao;
import missaomarte.application.GameSession;
import missaomarte.application.ResultadoPartida;
import missaomarte.application.ResultadoTurno;
import missaomarte.application.ResumoPartida;
import missaomarte.application.ranking.RankingException;
import missaomarte.application.ranking.RankingService;
import missaomarte.gdx.visual.ReacaoTurno;
import missaomarte.gdx.visual.TextoCaixaFinal;

/**
 * Controle da tela da Partida, sem libGDX. A regra do jogo continua na
 * {@link GameSession} e a do ranking no {@link RankingService}; aqui ficam só
 * as mensagens do último turno, o registro único da vitória e o destino do Enter.
 */
public class ControlePartida {

    public static final String CONTINUAR = TextoCaixaFinal.CONTINUAR;
    public static final String ERRO_AO_SALVAR = "Não foi possível salvar o ranking: ";

    private final GameSession sessao;
    private final RankingService ranking;

    private Optional<Acao> ultimaAcao = Optional.empty();
    private Optional<ResultadoTurno> ultimoResultado = Optional.empty();
    private List<String> mensagens = List.of();
    private boolean registrou;
    private boolean entrou;
    private String erroRanking;
    private Optional<String> causa = Optional.empty();

    public ControlePartida(GameSession sessao, RankingService ranking) {
        this.sessao = sessao;
        this.ranking = ranking;
    }

    /**
     * Executa um turno para a ação. Ação vazia (tecla desconhecida) e partida já
     * encerrada não fazem nada: nenhum turno é gasto e nada é registrado.
     */
    public void tecla(Optional<Acao> acao) {
        ultimaAcao = acao;
        ultimoResultado = Optional.empty();
        if (acao.isEmpty() || terminada() || abandonada()) {
            return;
        }
        ResultadoTurno turno = sessao.jogar(acao.get());
        ultimoResultado = Optional.of(turno);
        ReacaoTurno.de(turno, sessao.getMissao().getNave().posicao()).causa().ifPresent(c -> causa = Optional.of(c));
        if (abandonada()) {
            return;
        }
        mensagens = MensagensPainel.traduzir(turno);
        if (sessao.getResultado() == ResultadoPartida.VITORIA && !registrou) {
            registrarVitoria();
        }
    }

    /** Enter: depois da vitória vai ao Ranking, depois da derrota ao Menu; antes do fim não faz nada. */
    public DestinoFim enter() {
        switch (sessao.getResultado()) {
            case VITORIA:
                return DestinoFim.RANKING;
            case DERROTA:
                return DestinoFim.MENU;
            default:
                return DestinoFim.NENHUM;
        }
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

    /** Linhas de estado do painel (piloto, vidas, pontos...). */
    public List<String> estado() {
        return TextoPainel.estado(sessao);
    }

    /** Mensagens do último turno, mais o erro de gravação do ranking, se houve. */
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

    public Optional<String> linhaFim() {
        return terminada() ? Optional.of(CONTINUAR) : Optional.empty();
    }

    public boolean entrouNoRanking() {
        return entrou;
    }

    public ResumoPartida resumo() {
        return sessao.resumo();
    }

    public GameSession sessao() {
        return sessao;
    }

    private void registrarVitoria() {
        registrou = true;
        try {
            entrou = ranking.registrar(sessao.resumo());
        } catch (RankingException e) {
            entrou = false;
            erroRanking = ERRO_AO_SALVAR + e.getMessage();
        }
    }
}
