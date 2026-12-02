package missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CacadorTest {

    private final Mapa mapa = new Mapa(5);

    private static ContextoTurno naveEm(Mapa mapa, Posicao nave) {
        return new ContextoTurno(mapa, nave, () -> {
            throw new AssertionError("o caçador não usa sorteio");
        });
    }

    @Test
    @DisplayName("Caçador descansa um turno e anda no seguinte, sempre em direção à nave")
    void andaACadaDoisTurnos() {
        Cacador cacador = new Cacador(new Posicao(3, 0));

        cacador.agir(naveEm(mapa, Posicao.ORIGEM));
        assertEquals(new Posicao(3, 0), cacador.posicao());

        cacador.agir(naveEm(mapa, Posicao.ORIGEM));
        assertEquals(new Posicao(2, 0), cacador.posicao());
    }

    @Test
    @DisplayName("Caçador anda pelo eixo mais distante; no empate, pela horizontal")
    void escolheOEixoMaisDistante() {
        Cacador vertical = new Cacador(new Posicao(1, 4));
        vertical.agir(naveEm(mapa, Posicao.ORIGEM));
        vertical.agir(naveEm(mapa, Posicao.ORIGEM));
        assertEquals(new Posicao(1, 3), vertical.posicao());

        Cacador empate = new Cacador(new Posicao(-2, -2));
        empate.agir(naveEm(mapa, Posicao.ORIGEM));
        empate.agir(naveEm(mapa, Posicao.ORIGEM));
        assertEquals(new Posicao(-1, -2), empate.posicao());
    }

    @Test
    @DisplayName("Caçador na célula da nave fica parado e mede a distância em casas")
    void paradoSobreANave() {
        Cacador cacador = new Cacador(new Posicao(2, 2));
        cacador.agir(naveEm(mapa, new Posicao(2, 2)));
        cacador.agir(naveEm(mapa, new Posicao(2, 2)));

        assertEquals(new Posicao(2, 2), cacador.posicao());
        assertEquals(0, cacador.distanciaAte(new Posicao(2, 2)));
        assertEquals(7, cacador.distanciaAte(new Posicao(-2, -1)));
    }
}
