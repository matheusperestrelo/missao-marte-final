package missaomarte.gdx.visual;

/** Relógio das animações em laço da partida. Sem libGDX: só acumula o tempo dos quadros. */
public class RelogioAnimacao {

    /** Segundos por quadro das animações em laço (base, inimigos, propulsor). */
    public static final float LACO = 0.2f;
    /** Segundos por quadro da explosão. */
    public static final float EXPLOSAO = 0.08f;

    private float tempo;

    public void avancar(float delta) {
        tempo += delta;
    }

    /** Quadro atual, de 0 a {@code quadros - 1}, voltando ao 0 depois do último. */
    public int quadroEmLaco(int quadros, float segundosPorQuadro) {
        return (int) (tempo / segundosPorQuadro) % quadros;
    }
}
