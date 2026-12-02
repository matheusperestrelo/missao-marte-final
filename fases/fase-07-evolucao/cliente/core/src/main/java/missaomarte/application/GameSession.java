package missaomarte.application;

import java.time.Clock;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.OptionalInt;
import java.util.Random;

import missaomarte.domain.Cenario;
import missaomarte.domain.EfeitoColisao;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Passageiro;

/** Estado e regras de uma partida; recebe uma Acao e devolve os eventos do turno. */
public class GameSession {

    private static final String PILOTO_PADRAO = "Piloto Anônimo";
    private static final int TAMANHO_PADRAO = 5;

    private final MissaoFactory fabrica;
    private final Random random;
    private final Clock clock;

    private Missao missao;
    private String piloto;
    private Dificuldade dificuldade;
    private int turnos;
    private Placar placar;
    private long inicioMillis;
    private long duracaoSegundos;
    private ResultadoPartida resultado = ResultadoPartida.EM_ANDAMENTO;

    public GameSession(MissaoFactory fabrica, Random random, Clock clock) {
        this.fabrica = fabrica;
        this.random = random;
        this.clock = clock;
    }

    public void iniciar(String piloto, Dificuldade dificuldade, int tamanho) {
        iniciar(piloto, dificuldade, tamanho, Cenario.MARTE);
    }

    public void iniciar(String piloto, Dificuldade dificuldade, int tamanho, Cenario cenario) {
        this.piloto = (piloto == null || piloto.trim().isEmpty()) ? PILOTO_PADRAO : piloto;
        this.dificuldade = dificuldade;
        int tamanhoFinal = tamanho < 1 ? TAMANHO_PADRAO : tamanho;
        // A fábrica sempre cria >= 4 passageiros; missão vazia não ocorre por aqui.
        this.missao = fabrica.criar(dificuldade, tamanhoFinal, cenario == null ? Cenario.MARTE : cenario);
        this.turnos = 0;
        this.placar = new Placar(dificuldade.pontuacaoInicial());
        this.duracaoSegundos = 0;
        this.resultado = ResultadoPartida.EM_ANDAMENTO;
        this.inicioMillis = clock.millis();
    }

    public ResultadoTurno jogar(Acao acao) {
        if (acao == Acao.INVALIDA) {
            return new ResultadoTurno(Collections.emptyList(), true);
        }
        if (acao == Acao.SAIR) {
            resultado = ResultadoPartida.ABORTADA;
            congelarDuracao();
            return new ResultadoTurno(Collections.emptyList(), false);
        }

        List<EventoJogo> eventos = new ArrayList<>();
        Nave nave = missao.getNave();
        turnos++;

        if (acao.ehMovimento()) {
            missao.moverNave(acao.direcao());
            placar.reduzirPonto();
            placar.registrarMovimento();
            eventos.add(new EventoJogo(TipoEvento.MOVIMENTO, null, 0));
            int entregues = missao.desembarcarNaBase();
            if (entregues > 0) {
                eventos.add(new EventoJogo(TipoEvento.ENTREGA, null, entregues));
            }
        } else {
            embarcar(eventos);
        }
        soprarVentania(eventos);

        if (missao.coletarEscudoNaPosicaoDaNave()) {
            placar.carregarEscudo();
            eventos.add(new EventoJogo(TipoEvento.ESCUDO_COLETADO, null, 0));
        }

        missao.moverInimigos(() -> MissaoFactory.direcaoSorteada(random.nextInt(4)));

        if (missao.haColisao(EfeitoColisao.DANO)) {
            if (placar.consumirEscudo()) {
                eventos.add(new EventoJogo(TipoEvento.COLISAO_ABSORBIDA, null, nave.getVidas()));
            } else {
                nave.perderVida();
                eventos.add(new EventoJogo(TipoEvento.COLISAO, null, nave.getVidas()));
                if (nave.getVidas() == 0) {
                    eventos.add(new EventoJogo(TipoEvento.DERROTA_NAVE_DESTRUIDA, null, 0));
                    resultado = ResultadoPartida.DERROTA;
                }
            }
        } else if (missao.haColisao(EfeitoColisao.ROUBO) && missao.getABordo() > 0) {
            sofrerRoubo(eventos);
        }
        if (placar.getPontos() <= 0) {
            eventos.add(new EventoJogo(TipoEvento.DERROTA_PONTUACAO_ZERADA, null, 0));
            resultado = ResultadoPartida.DERROTA;
        }
        if (resultado == ResultadoPartida.EM_ANDAMENTO && missao.todosEntregues()) {
            eventos.add(new EventoJogo(TipoEvento.VITORIA, null, 0));
            resultado = ResultadoPartida.VITORIA;
        }
        if (resultado != ResultadoPartida.EM_ANDAMENTO) {
            congelarDuracao();
        }
        return new ResultadoTurno(Collections.unmodifiableList(new ArrayList<>(eventos)), false);
    }

    // Embarque só por missao.embarcar: mantém a conta a bordo + entregues + restantes.
    private void embarcar(List<EventoJogo> eventos) {
        Passageiro passageiro = missao.passageiroNaPosicaoDaNave();
        if (passageiro == null) {
            eventos.add(new EventoJogo(TipoEvento.EMBARQUE_RECUSADO_SEM_PASSAGEIRO, null, 0));
        } else if (!missao.embarcar(passageiro)) {
            eventos.add(new EventoJogo(TipoEvento.EMBARQUE_RECUSADO_NAVE_CHEIA, null, 0));
        } else {
            placar.adicionarPontos(passageiro.pontuacao());
            eventos.add(new EventoJogo(TipoEvento.EMBARQUE, passageiro.getNome(), passageiro.pontuacao()));
        }
    }

    // Deserto: a cada N turnos o vento empurra a nave; cair na base também entrega.
    private void soprarVentania(List<EventoJogo> eventos) {
        int intervalo = missao.getCenario().ventaniaACada();
        if (intervalo == 0 || turnos % intervalo != 0 || !missao.empurrarNave()) {
            return;
        }
        eventos.add(new EventoJogo(TipoEvento.VENTANIA, null, 0));
        int entregues = missao.desembarcarNaBase();
        if (entregues > 0) {
            eventos.add(new EventoJogo(TipoEvento.ENTREGA, null, entregues));
        }
    }

    /** Turnos até a próxima ventania (1 = no próximo turno); vazio fora do deserto. */
    public OptionalInt turnosAteVentania() {
        int intervalo = missao.getCenario().ventaniaACada();
        if (intervalo == 0) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(intervalo - turnos % intervalo);
    }

    public Cenario getCenario() {
        return missao.getCenario();
    }

    // Pirata com gente a bordo: o escudo o repele; sem escudo, ele leva o último
    // passageiro de volta ao mapa e os pontos do embarque vão junto (evita farmar pontos).
    private void sofrerRoubo(List<EventoJogo> eventos) {
        if (placar.consumirEscudo()) {
            missao.repelirPirata(random::nextInt);
            eventos.add(new EventoJogo(TipoEvento.ROUBO_REPELIDO, null, 0));
            return;
        }
        missao.sofrerRoubo(random::nextInt).ifPresent(roubado -> {
            placar.adicionarPontos(-roubado.pontuacao());
            eventos.add(new EventoJogo(TipoEvento.ROUBO, roubado.getNome(), roubado.pontuacao()));
        });
    }

    private void congelarDuracao() {
        duracaoSegundos = (clock.millis() - inicioMillis) / 1000;
    }

    public Missao getMissao() {
        return missao;
    }

    public String getPiloto() {
        return piloto;
    }

    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    public int getPontos() {
        return placar.getPontos();
    }

    public Placar getPlacar() {
        return placar;
    }

    public boolean isEscudoCarregado() {
        return placar.isEscudoCarregado();
    }

    public int getVidas() {
        return missao.getNave().getVidas();
    }

    public int getMovimentos() {
        return placar.getMovimentos();
    }

    public long getDuracaoSegundos() {
        return isEncerrada() ? duracaoSegundos : (clock.millis() - inicioMillis) / 1000;
    }

    public ResultadoPartida getResultado() {
        return resultado;
    }

    public boolean isEncerrada() {
        return resultado != ResultadoPartida.EM_ANDAMENTO;
    }

    public ResumoPartida resumo() {
        return new ResumoPartida(piloto, dificuldade, placar.getPontos(), placar.getMovimentos(), missao.getEntregues(),
                getDuracaoSegundos(), resultado == ResultadoPartida.VITORIA);
    }
}
