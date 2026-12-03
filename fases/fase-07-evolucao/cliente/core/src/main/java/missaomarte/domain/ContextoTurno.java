package missaomarte.domain;

import java.util.function.Supplier;

/**
 * O que um perigo pode consultar para agir no turno: o mapa, onde a nave está e
 * um sorteio de direção (só quem anda ao acaso o usa, uma vez por turno).
 */
public record ContextoTurno(Mapa mapa, Posicao nave, Supplier<Direcao> sorteio) {
}
