package missaomarte.gdx.visual;

/** Decide quando a música toca e pausa. Sem libGDX. */
public class ControleMusica {

    private final Trilha trilha;

    public ControleMusica(Trilha trilha) {
        this.trilha = trilha;
    }

    private boolean tocando;

    /** Toca se ainda não está tocando (primeira vez ou depois da pausa); não recomeça uma música em curso. */
    public void aoAbrirMenu() {
        if (!tocando) {
            trilha.tocar();
            tocando = true;
        }
    }

    /** Vitória ou derrota pausam a música. O abandono não chama nada: a música segue. */
    public void aoTerminarPartida() {
        if (tocando) {
            trilha.pausar();
            tocando = false;
        }
    }
}
