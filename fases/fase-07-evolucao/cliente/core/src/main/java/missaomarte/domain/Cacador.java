package missaomarte.domain;

/**
 * Persegue a nave: a cada {@link #INTERVALO} turnos dá um passo na direção dela,
 * pelo eixo em que está mais longe (empate: horizontal). Não usa sorteio, então
 * o jogador consegue prever e despistar; por andar na metade do ritmo, dá para fugir.
 */
public class Cacador extends Perigo {

    public static final int INTERVALO = 2;

    private int turnos;

    public Cacador(Posicao posicao) {
        super(posicao);
    }

    @Override
    public TipoElemento tipo() {
        return TipoElemento.CACADOR;
    }

    @Override
    public void agir(ContextoTurno contexto) {
        turnos++;
        if (turnos % INTERVALO != 0) {
            return;
        }
        int dx = contexto.nave().x() - posicao.x();
        int dy = contexto.nave().y() - posicao.y();
        if (dx == 0 && dy == 0) {
            return;
        }
        Direcao horizontal = dx > 0 ? Direcao.DIREITA : Direcao.ESQUERDA;
        Direcao vertical = dy > 0 ? Direcao.BAIXO : Direcao.CIMA;
        boolean horizontalPrimeiro = Math.abs(dx) >= Math.abs(dy);
        Direcao preferida = horizontalPrimeiro ? horizontal : vertical;
        Direcao alternativa = horizontalPrimeiro ? vertical : horizontal;
        int outraDistancia = horizontalPrimeiro ? dy : dx;
        // Pilar no caminho: contorna pelo outro eixo, se ainda faltar andar nele.
        if (!passo(preferida, contexto.mapa()) && outraDistancia != 0) {
            passo(alternativa, contexto.mapa());
        }
    }

    /** Distância em casas (horizontal + vertical) até a posição. */
    public int distanciaAte(Posicao outra) {
        return Math.abs(outra.x() - posicao.x()) + Math.abs(outra.y() - posicao.y());
    }
}
