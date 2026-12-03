package missaomarte.domain;

/**
 * Faz ronda em linha reta: uma casa por turno no seu sentido e, na borda do mapa
 * ou num pilar, dá meia-volta. Se os dois lados estiverem fechados (entre pilares),
 * vira 90 graus e segue a ronda no outro eixo. Totalmente previsível: o desafio é
 * atravessar a linha na hora certa.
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
        for (Direcao tentativa : tentativas()) {
            if (passo(tentativa, contexto.mapa())) {
                direcao = tentativa;
                return;
            }
        }
        // Cercado nos quatro lados: fica parado e mantém o sentido.
    }

    // Em frente, meia-volta e, por último, os dois lados (cima antes de baixo, esquerda antes de direita).
    private Direcao[] tentativas() {
        boolean horizontal = direcao == Direcao.ESQUERDA || direcao == Direcao.DIREITA;
        Direcao lado1 = horizontal ? Direcao.CIMA : Direcao.ESQUERDA;
        Direcao lado2 = horizontal ? Direcao.BAIXO : Direcao.DIREITA;
        return new Direcao[] {direcao, direcao.oposta(), lado1, lado2};
    }
}
