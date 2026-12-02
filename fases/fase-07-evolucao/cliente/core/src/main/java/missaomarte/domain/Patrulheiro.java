package missaomarte.domain;

/**
 * Faz ronda em linha reta: uma casa por turno no seu sentido e, na borda do mapa,
 * dá meia-volta. Totalmente previsível: o desafio é atravessar a linha na hora certa.
 */
public class Patrulheiro extends Perigo implements Orientado {

    private Direcao direcao;

    public Patrulheiro(Posicao posicao, Direcao direcao) {
        super(posicao);
        if (direcao == null) {
            throw new IllegalArgumentException("direção não pode ser nula");
        }
        this.direcao = direcao;
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.PATRULHEIRO;
    }

    @Override
    public Direcao direcao() {
        return direcao;
    }

    @Override
    public void agir(ContextoTurno contexto) {
        if (!passo(direcao, contexto.mapa())) {
            direcao = direcao.oposta();
            passo(direcao, contexto.mapa());
        }
    }
}
