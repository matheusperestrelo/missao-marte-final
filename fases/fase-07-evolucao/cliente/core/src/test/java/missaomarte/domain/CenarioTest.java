package missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CenarioTest {

    @Test
    @DisplayName("Só a Fortaleza tem pilares: x e y pares e diferentes de zero")
    void pilares() {
        assertTrue(Cenario.MARTE.pilares(5).isEmpty());
        assertTrue(Cenario.DESERTO.pilares(5).isEmpty());
        assertTrue(Cenario.GELO.pilares(5).isEmpty());

        Set<Posicao> pilares = Cenario.FORTALEZA.pilares(5);
        assertEquals(16, pilares.size());
        assertTrue(pilares.contains(new Posicao(2, 2)));
        assertTrue(pilares.contains(new Posicao(-4, 2)));
        assertFalse(pilares.contains(new Posicao(0, 2)), "a cruz central fica livre");
        assertFalse(pilares.contains(new Posicao(1, 2)));
    }

    @Test
    @DisplayName("O mapa do cenário já vem com os pilares bloqueados")
    void mapaComPilares() {
        Mapa mapa = Cenario.FORTALEZA.criarMapa(5);

        assertTrue(mapa.contem(new Posicao(2, 2)));
        assertTrue(mapa.bloqueada(new Posicao(2, 2)));
        assertFalse(mapa.transitavel(new Posicao(2, 2)));
        assertTrue(mapa.transitavel(new Posicao(1, 2)));
        assertFalse(mapa.transitavel(new Posicao(6, 0)), "fora do mapa não é transitável");
    }

    @Test
    @DisplayName("Regras de cada cenário: só o deserto venta, só o gelo escorrega")
    void regras() {
        assertEquals(0, Cenario.MARTE.ventaniaACada());
        assertEquals(4, Cenario.DESERTO.ventaniaACada());
        assertFalse(Cenario.MARTE.escorregadio());
        assertTrue(Cenario.GELO.escorregadio());
        for (Cenario cenario : Cenario.values()) {
            assertFalse(cenario.descricao().isBlank(), cenario.name());
            assertEquals(cenario.nome(), cenario.toString());
        }
    }

    @Test
    @DisplayName("No gelo a nave desliza uma casa a mais, parando na borda ou no pilar")
    void geloDesliza() {
        Missao gelo = new Missao(new Mapa(5), new Nave(4), Cenario.GELO);
        assertEquals(2, gelo.moverNave(Direcao.DIREITA));
        assertEquals(new Posicao(2, 0), gelo.getNave().posicao());
        assertEquals(2, gelo.moverNave(Direcao.DIREITA));
        assertEquals(1, gelo.moverNave(Direcao.DIREITA), "só uma casa até a borda");
        assertEquals(new Posicao(5, 0), gelo.getNave().posicao());
        assertEquals(0, gelo.moverNave(Direcao.DIREITA));

        Missao marte = new Missao(new Mapa(5), new Nave(4));
        assertEquals(1, marte.moverNave(Direcao.DIREITA));
        assertEquals(new Posicao(1, 0), marte.getNave().posicao());
    }

    @Test
    @DisplayName("Pilares bloqueiam a nave, o patrulheiro (meia-volta) e desviam o caçador")
    void pilaresBloqueiam() {
        Mapa mapa = Cenario.FORTALEZA.criarMapa(5);
        Missao missao = new Missao(mapa, new Nave(4), Cenario.FORTALEZA);
        missao.moverNave(Direcao.DIREITA);
        missao.moverNave(Direcao.DIREITA);
        assertEquals(1, missao.moverNave(Direcao.BAIXO), "(2,1) é corredor");
        assertEquals(0, missao.moverNave(Direcao.BAIXO), "(2,2) é pilar");
        assertEquals(new Posicao(2, 1), missao.getNave().posicao());

        ContextoTurno turno = new ContextoTurno(mapa, new Posicao(5, 5), () -> Direcao.CIMA);
        Patrulheiro patrulheiro = new Patrulheiro(new Posicao(1, 2), Direcao.DIREITA);
        patrulheiro.agir(turno);
        assertEquals(new Posicao(0, 2), patrulheiro.posicao());
        assertEquals(Direcao.ESQUERDA, patrulheiro.direcao());

        // Patrulheiro entre dois pilares (3,2): vira 90 graus e faz a ronda na coluna livre.
        Patrulheiro cercado = new Patrulheiro(new Posicao(3, 2), Direcao.DIREITA);
        cercado.agir(turno);
        assertEquals(new Posicao(3, 1), cercado.posicao());
        assertEquals(Direcao.CIMA, cercado.direcao());
        cercado.agir(turno);
        assertEquals(new Posicao(3, 0), cercado.posicao());

        // Caçador em (1,2) quer ir para a direita (pilar em 2,2): contorna descendo.
        Cacador cacador = new Cacador(new Posicao(1, 2));
        ContextoTurno nave = new ContextoTurno(mapa, new Posicao(5, 3), () -> Direcao.CIMA);
        cacador.agir(nave);
        cacador.agir(nave);
        assertEquals(new Posicao(1, 3), cacador.posicao());
    }

    @Test
    @DisplayName("Ventania empurra para leste quando há espaço")
    void ventania() {
        Missao missao = new Missao(new Mapa(1), new Nave(4), Cenario.DESERTO);
        assertTrue(missao.empurrarNave());
        assertEquals(new Posicao(1, 0), missao.getNave().posicao());
        assertFalse(missao.empurrarNave(), "na borda o vento não empurra");
    }
}
