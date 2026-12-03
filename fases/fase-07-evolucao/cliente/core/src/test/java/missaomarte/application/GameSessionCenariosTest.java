package missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import missaomarte.application.Dubles.FabricaFixa;
import missaomarte.application.Dubles.RelogioControlado;
import missaomarte.domain.Cenario;
import missaomarte.domain.ElementoMapa;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;
import missaomarte.domain.TipoElemento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameSessionCenariosTest {

    private static GameSession sessao(Missao missao) {
        GameSession sessao = new GameSession(new FabricaFixa(missao), new Random(42), new RelogioControlado(1_000));
        sessao.iniciar("Ana", Dificuldade.FACIL, 5, missao.getCenario());
        return sessao;
    }

    private static List<TipoEvento> tipos(ResultadoTurno turno) {
        return turno.eventos().stream().map(EventoJogo::tipo).collect(Collectors.toList());
    }

    @Test
    @DisplayName("Deserto: a ventania sopra a cada 4 turnos, avisa antes e empurra a nave para leste")
    void ventaniaNoDeserto() {
        Missao missao = new Missao(new Mapa(5), new Nave(4), Cenario.DESERTO);
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        GameSession sessao = sessao(missao);

        assertEquals(4, sessao.turnosAteVentania().getAsInt());
        sessao.jogar(Acao.EMBARCAR);
        sessao.jogar(Acao.EMBARCAR);
        sessao.jogar(Acao.EMBARCAR);
        assertEquals(1, sessao.turnosAteVentania().getAsInt());

        ResultadoTurno quarto = sessao.jogar(Acao.EMBARCAR);

        assertEquals(List.of(TipoEvento.EMBARQUE_RECUSADO_SEM_PASSAGEIRO, TipoEvento.VENTANIA), tipos(quarto));
        assertEquals(new Posicao(1, 0), missao.getNave().posicao());
        assertEquals(4, sessao.turnosAteVentania().getAsInt());
    }

    @Test
    @DisplayName("Deserto: ser soprado para a base entrega os passageiros a bordo")
    void ventaniaEntregaNaBase() {
        Missao missao = new Missao(new Mapa(5), new Nave(4), Cenario.DESERTO);
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(-1, 0)));
        missao.adicionarPassageiro(new Professor("Dr. Lima", new Posicao(4, 4)));
        GameSession sessao = sessao(missao);

        sessao.jogar(Acao.ESQUERDA);
        sessao.jogar(Acao.EMBARCAR);
        sessao.jogar(Acao.EMBARCAR);
        ResultadoTurno quarto = sessao.jogar(Acao.EMBARCAR);

        assertEquals(List.of(TipoEvento.EMBARQUE_RECUSADO_SEM_PASSAGEIRO, TipoEvento.VENTANIA, TipoEvento.ENTREGA),
                tipos(quarto));
        assertEquals(1, missao.getEntregues());
    }

    @Test
    @DisplayName("Gelo: um movimento desliza duas casas e custa um ponto só")
    void geloDesliza() {
        Missao missao = new Missao(new Mapa(5), new Nave(4), Cenario.GELO);
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        GameSession sessao = sessao(missao);
        int pontos = sessao.getPontos();

        sessao.jogar(Acao.DIREITA);

        assertEquals(new Posicao(2, 0), missao.getNave().posicao());
        assertEquals(pontos - 1, sessao.getPontos());
        assertTrue(sessao.turnosAteVentania().isEmpty());
    }

    @Test
    @DisplayName("Marte segue a regra antiga: uma casa por movimento e sem vento")
    void marteSemMudanca() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarPassageiro(new Professor("Dr. Silva", new Posicao(4, 4)));
        GameSession sessao = sessao(missao);

        for (int i = 0; i < 4; i++) {
            assertFalse(tipos(sessao.jogar(Acao.EMBARCAR)).contains(TipoEvento.VENTANIA));
        }
        sessao.jogar(Acao.DIREITA);

        assertEquals(new Posicao(1, 0), missao.getNave().posicao());
        assertEquals(Cenario.MARTE, sessao.getCenario());
    }

    @Test
    @DisplayName("A fábrica respeita o cenário e nunca põe nada em cima de um pilar")
    void fabricaNaFortaleza() {
        for (long semente = 0; semente < 30; semente++) {
            for (Dificuldade d : Dificuldade.values()) {
                Missao missao = new MissaoFactory(new Random(semente)).criar(d, 5, Cenario.FORTALEZA);
                assertEquals(Cenario.FORTALEZA, missao.getCenario());
                Set<Posicao> ocupadas = new HashSet<>();
                for (ElementoMapa e : missao.elementos()) {
                    if (e.tipo() == TipoElemento.NAVE || e.tipo() == TipoElemento.BASE) {
                        continue;
                    }
                    assertFalse(missao.getMapa().bloqueada(e.posicao()), e.tipo() + " em cima de pilar");
                    assertTrue(ocupadas.add(e.posicao()), "duas coisas na mesma célula");
                }
            }
        }
    }

    @Test
    @DisplayName("Em Marte, escolher o cenário explicitamente gera o mesmo mapa de antes")
    void marteExplicitoIgualAoPadrao() {
        Missao padrao = new MissaoFactory(new Random(2026)).criar(Dificuldade.DIFICIL, 5);
        Missao explicito = new MissaoFactory(new Random(2026)).criar(Dificuldade.DIFICIL, 5, Cenario.MARTE);

        assertEquals(descrever(padrao), descrever(explicito));
    }

    private static List<String> descrever(Missao missao) {
        return missao.elementos().stream().map(e -> e.tipo() + "@" + e.posicao()).collect(Collectors.toList());
    }
}
