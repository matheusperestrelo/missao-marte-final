package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Acao;
import missaomarte.application.Dificuldade;
import missaomarte.application.GameSession;
import missaomarte.application.MissaoFactory;
import missaomarte.application.ResultadoPartida;
import missaomarte.domain.Cacador;
import missaomarte.domain.Cenario;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;

class TextoHudTest {

    /** Relógio que o teste avança à mão. */
    private static final class RelogioManual extends Clock {
        private Instant agora = Instant.parse("2026-11-20T14:30:00Z");

        void avancar(long segundos) {
            agora = agora.plusSeconds(segundos);
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return agora;
        }
    }

    private static Missao missao() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(1, 0)));
        missao.adicionarPassageiro(new Professor("Dr. Lima", new Posicao(3, 3)));
        return missao;
    }

    private static GameSession sessao(Missao missao, Clock relogio) {
        MissaoFactory fabrica = new MissaoFactory(new Random(0)) {
            @Override
            public Missao criar(Dificuldade dificuldade, int tamanho, Cenario cenario) {
                return missao;
            }
        };
        GameSession sessao = new GameSession(fabrica, new Random(42), relogio);
        sessao.iniciar("Ana", Dificuldade.FACIL, 5);
        return sessao;
    }

    private static GameSession sessao() {
        return sessao(missao(), new RelogioManual());
    }

    @Test
    @DisplayName("R6.1 barra mostra pontos e tempo")
    void r6_1_barraComPontosETempo() {
        assertEquals(List.of("Pontos: 30", "Tempo: 00:00"), TextoHud.barra(sessao()));
    }

    @Test
    @DisplayName("R6.1 vidas cheias e vazias somam 3 e acompanham a nave")
    void r6_1_iconesDeVida() {
        GameSession sessao = sessao();
        assertEquals(3, TextoHud.vidasCheias(sessao));
        assertEquals(0, TextoHud.vidasVazias(sessao));

        sessao.getMissao().getNave().perderVida();

        assertEquals(2, TextoHud.vidasCheias(sessao));
        assertEquals(1, TextoHud.vidasVazias(sessao));
    }

    @Test
    @DisplayName("R6.2 painel mostra piloto, dificuldade, entregues, restantes e movimentos")
    void r6_2_textosDoPainel() {
        assertEquals(List.of(
                "Piloto: Ana",
                "Dificuldade: Fácil",
                "Entregues: 0/2",
                "Restantes: 2",
                "Movimentos: 0", "Escudo: sem carga"), TextoHud.painel(sessao()));
    }

    @Test
    @DisplayName("R6.2 painel acompanha a sessão depois dos turnos")
    void r6_2_painelDepoisDeJogar() {
        GameSession sessao = sessao();
        sessao.jogar(Acao.DIREITA);
        sessao.jogar(Acao.EMBARCAR);

        assertEquals(List.of(
                "Piloto: Ana",
                "Dificuldade: Fácil",
                "Entregues: 0/2",
                "Restantes: 1",
                "Movimentos: 1", "Escudo: sem carga"), TextoHud.painel(sessao));
    }

    @Test
    @DisplayName("R6.2 vagas ocupadas e livres somam a capacidade da nave")
    void r6_2_iconesDeVaga() {
        GameSession sessao = sessao();
        assertEquals(0, TextoHud.vagasOcupadas(sessao));
        assertEquals(4, TextoHud.vagasLivres(sessao));

        sessao.jogar(Acao.DIREITA);
        sessao.jogar(Acao.EMBARCAR);

        assertEquals(1, TextoHud.vagasOcupadas(sessao));
        assertEquals(3, TextoHud.vagasLivres(sessao));
    }

    @Test
    @DisplayName("Fase 7: o painel informa quando o escudo foi coletado")
    void fase7_estadoDoEscudoNoHud() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarEscudo(new missaomarte.domain.Escudo(new Posicao(1, 0)));
        GameSession sessao = sessao(missao, new RelogioManual());

        assertEquals("Escudo: sem carga", TextoHud.painel(sessao).get(5));
        sessao.jogar(Acao.DIREITA);
        assertEquals("Escudo: carregado", TextoHud.painel(sessao).get(5));
    }

    @Test
    @DisplayName("R6.3 rodapé com os controles")
    void r6_3_rodape() {
        assertEquals("WASD/setas: mover · E: embarcar · Q/Esc: sair", TextoHud.RODAPE);
    }

    @Test
    @DisplayName("R6.4 tempo corre durante a partida em mm:ss")
    void r6_4_tempoCorre() {
        RelogioManual relogio = new RelogioManual();
        GameSession sessao = sessao(missao(), relogio);

        relogio.avancar(75);

        assertEquals("Tempo: 01:15", TextoHud.barra(sessao).get(1));
    }

    @Test
    @DisplayName("R6.4 tempo para no valor final depois do fim da partida")
    void r6_4_tempoParadoNoFim() {
        RelogioManual relogio = new RelogioManual();
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(1, 0)));
        GameSession sessao = sessao(missao, relogio);
        relogio.avancar(10);
        sessao.jogar(Acao.DIREITA);
        sessao.jogar(Acao.EMBARCAR);
        sessao.jogar(Acao.ESQUERDA);
        assertEquals(ResultadoPartida.VITORIA, sessao.getResultado());

        relogio.avancar(100);

        assertEquals("Tempo: 00:10", TextoHud.barra(sessao).get(1));
    }

    @Test
    @DisplayName("R6.4 formato mm:ss com zeros à esquerda")
    void r6_4_formatoDoTempo() {
        assertEquals("00:00", TextoHud.tempo(0));
        assertEquals("01:05", TextoHud.tempo(65));
        assertEquals("61:01", TextoHud.tempo(3661));
    }

    @Test
    @DisplayName("R6.6 ler os textos não muda a sessão")
    void r6_6_leituraNaoMudaASessao() {
        GameSession sessao = sessao();
        sessao.jogar(Acao.DIREITA);
        int pontos = sessao.getPontos();
        int movimentos = sessao.getMovimentos();

        TextoHud.barra(sessao);
        TextoHud.painel(sessao);
        TextoHud.vidasCheias(sessao);
        TextoHud.vagasOcupadas(sessao);

        assertEquals(pontos, sessao.getPontos());
        assertEquals(movimentos, sessao.getMovimentos());
        assertFalse(sessao.isEncerrada());
    }

    @Test
    @DisplayName("Radar do caçador: só aparece com caçador e mostra a distância em casas")
    void radarDoCacador() {
        GameSession semCacador = sessao(missao(), new RelogioManual());
        assertEquals(6, TextoHud.painel(semCacador).size());

        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        missao.adicionarPerigo(new Cacador(new Posicao(2, -1)));
        GameSession comCacador = sessao(missao, new RelogioManual());

        assertEquals("Caçador: a 3 casas", TextoHud.painel(comCacador).get(6));
        assertEquals("Caçador: a 1 casa", TextoHud.radarCacador(1));
        assertEquals("Caçador: ALCANCE!", TextoHud.radarCacador(0));
    }

    @Test
    @DisplayName("Deserto: o painel conta os turnos até a ventania")
    void avisoDeVentania() {
        assertEquals("Ventania em 3 turnos", TextoHud.avisoVentania(3));
        assertEquals("Ventania no próximo turno!", TextoHud.avisoVentania(1));

        Missao missao = new Missao(new Mapa(5), new Nave(4), Cenario.DESERTO);
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        GameSession sessao = sessao(missao, new RelogioManual());

        assertEquals("Ventania em 4 turnos", TextoHud.painel(sessao).get(6));
    }
}
