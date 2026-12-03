package missaomarte.domain;

/**
 * Anda ao acaso como o inimigo, mas não tira vida: ao encontrar a nave com gente a
 * bordo, leva um passageiro de volta ao mapa e foge para outro ponto (ver
 * {@link Missao#sofrerRoubo}). Com a nave vazia, só passa.
 */
public class Pirata extends Perigo implements Teletransportavel {

    private int teletransportes;

    public Pirata(Posicao posicao) {
        super(posicao);
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.PIRATA;
    }

    @Override
    public void agir(ContextoTurno contexto) {
        passo(contexto.sorteio().get(), contexto.mapa());
    }

    @Override
    public EfeitoColisao efeito() {
        return EfeitoColisao.ROUBO;
    }

    /** Some de onde está e reaparece na posição dada (fuga depois do roubo). */
    void fugirPara(Posicao destino) {
        posicao = destino;
        teletransportes++;
    }

    @Override
    public int teletransportes() {
        return teletransportes;
    }
}
