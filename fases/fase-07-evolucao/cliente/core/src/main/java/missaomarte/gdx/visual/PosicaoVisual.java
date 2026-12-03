package missaomarte.gdx.visual;

/**
 * Posição desenhada de um elemento, em células fracionárias, que persegue o alvo
 * lógico a {@link #CELULAS_POR_SEGUNDO}. Nunca passa do alvo. Sem libGDX.
 */
public class PosicaoVisual {

    public static final float CELULAS_POR_SEGUNDO = 12f;

    private float x;
    private float y;
    private float alvoX;
    private float alvoY;

    public PosicaoVisual(int x, int y) {
        this.x = x;
        this.y = y;
        this.alvoX = x;
        this.alvoY = y;
    }

    public void mirar(int novoAlvoX, int novoAlvoY) {
        this.alvoX = novoAlvoX;
        this.alvoY = novoAlvoY;
    }

    /** O novo alvo fica a mais de uma casa do alvo atual (não é um passo comum). */
    public boolean saltoAte(int novoAlvoX, int novoAlvoY) {
        return Math.abs(novoAlvoX - alvoX) + Math.abs(novoAlvoY - alvoY) > 1;
    }

    public void avancar(float delta) {
        float passo = CELULAS_POR_SEGUNDO * delta;
        x = aproximar(x, alvoX, passo);
        y = aproximar(y, alvoY, passo);
    }

    private static float aproximar(float atual, float alvo, float passo) {
        if (Math.abs(alvo - atual) <= passo) {
            return alvo;
        }
        return atual + Math.signum(alvo - atual) * passo;
    }

    public boolean chegou() {
        return x == alvoX && y == alvoY;
    }

    public float x() {
        return x;
    }

    public float y() {
        return y;
    }
}
