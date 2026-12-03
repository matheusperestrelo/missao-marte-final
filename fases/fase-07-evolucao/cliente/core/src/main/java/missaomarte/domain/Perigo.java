package missaomarte.domain;

/**
 * Algo que fere a nave ao ocupar a mesma célula. Cada subtipo decide como age no
 * turno ({@link #agir}) e o que a colisão provoca ({@link #efeito}); a missão
 * trata todos do mesmo jeito, sem perguntar o tipo.
 */
public abstract class Perigo implements ElementoMapa {

    protected Posicao posicao;

    protected Perigo(Posicao posicao) {
        this.posicao = posicao;
    }

    @Override
    public Posicao posicao() {
        return posicao;
    }

    public boolean colideCom(Posicao outra) {
        return posicao.equals(outra);
    }

    /** Ação do perigo depois da jogada da nave. O padrão é ficar parado. */
    public void agir(ContextoTurno contexto) {
    }

    /** O que a colisão provoca. O padrão é dano (tira vida). */
    public EfeitoColisao efeito() {
        return EfeitoColisao.DANO;
    }

    /** Dá um passo na direção, se o destino for transitável (no mapa e sem pilar). */
    protected boolean passo(Direcao direcao, Mapa mapa) {
        Posicao destino = posicao.mover(direcao);
        if (!mapa.transitavel(destino)) {
            return false;
        }
        posicao = destino;
        return true;
    }
}
