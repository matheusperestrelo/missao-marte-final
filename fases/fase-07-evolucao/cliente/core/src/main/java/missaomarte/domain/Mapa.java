package missaomarte.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public class Mapa {

    private final int tamanho;
    private final Set<Posicao> bloqueios;

    public Mapa(int tamanho) {
        this(tamanho, Collections.emptySet());
    }

    /** Mapa com células bloqueadas (pilares), onde nada entra. */
    public Mapa(int tamanho, Set<Posicao> bloqueios) {
        this.tamanho = tamanho;
        this.bloqueios = Collections.unmodifiableSet(new LinkedHashSet<>(bloqueios));
    }

    public int getTamanho() {
        return tamanho;
    }

    public int getMin() {
        return -tamanho;
    }

    public int getMax() {
        return tamanho;
    }

    public boolean contem(Posicao posicao) {
        return posicao.x() >= getMin() && posicao.x() <= getMax()
                && posicao.y() >= getMin() && posicao.y() <= getMax();
    }

    public boolean bloqueada(Posicao posicao) {
        return bloqueios.contains(posicao);
    }

    /** Dentro do mapa e sem bloqueio: dá para entrar. */
    public boolean transitavel(Posicao posicao) {
        return contem(posicao) && !bloqueada(posicao);
    }

    public Set<Posicao> getBloqueios() {
        return bloqueios;
    }
}
