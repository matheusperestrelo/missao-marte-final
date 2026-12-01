package missaomarte.domain;

import java.util.Objects;

/** Coletável que concede uma única carga de proteção contra colisão. */
public final class Escudo implements ElementoMapa {

    private final Posicao posicao;

    public Escudo(Posicao posicao) {
        this.posicao = Objects.requireNonNull(posicao, "posicao");
    }

    @Override
    public Posicao posicao() {
        return posicao;
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.ESCUDO;
    }
}
