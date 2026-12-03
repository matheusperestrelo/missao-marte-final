package missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PatrulheiroTest {

    private final Mapa mapa = new Mapa(2);
    private final ContextoTurno turno = new ContextoTurno(mapa, Posicao.ORIGEM, () -> {
        throw new AssertionError("o patrulheiro não usa sorteio");
    });

    @Test
    @DisplayName("Patrulheiro anda uma casa por turno e dá meia-volta na borda")
    void rondaDeIdaEVolta() {
        Patrulheiro patrulheiro = new Patrulheiro(new Posicao(1, -1), Direcao.DIREITA);

        patrulheiro.agir(turno);
        assertEquals(new Posicao(2, -1), patrulheiro.posicao());

        patrulheiro.agir(turno);
        assertEquals(new Posicao(1, -1), patrulheiro.posicao());
        assertEquals(Direcao.ESQUERDA, patrulheiro.direcao());

        patrulheiro.agir(turno);
        assertEquals(new Posicao(0, -1), patrulheiro.posicao());
    }

    @Test
    @DisplayName("Meia-volta de cada direção")
    void direcaoOposta() {
        assertEquals(Direcao.BAIXO, Direcao.CIMA.oposta());
        assertEquals(Direcao.CIMA, Direcao.BAIXO.oposta());
        assertEquals(Direcao.DIREITA, Direcao.ESQUERDA.oposta());
        assertEquals(Direcao.ESQUERDA, Direcao.DIREITA.oposta());
    }

    @Test
    @DisplayName("Patrulheiro exige uma direção")
    void direcaoObrigatoria() {
        assertThrows(IllegalArgumentException.class, () -> new Patrulheiro(new Posicao(1, 1), null));
    }
}
