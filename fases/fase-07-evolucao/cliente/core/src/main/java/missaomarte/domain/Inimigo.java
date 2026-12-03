package missaomarte.domain;

/** Anda uma casa ao acaso por turno. */
public class Inimigo extends Perigo {

    public Inimigo(Posicao posicao) {
        super(posicao);
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.INIMIGO;
    }

    public void mover(Direcao direcao, Mapa mapa) {
        passo(direcao, mapa);
    }

    @Override
    public void agir(ContextoTurno contexto) {
        mover(contexto.sorteio().get(), contexto.mapa());
    }
}
