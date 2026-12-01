package missaomarte.gdx;

import com.badlogic.gdx.audio.Music;

import missaomarte.gdx.visual.Trilha;

/** Adaptador da {@link Trilha} para o {@code Music} do libGDX: laço, volume menor que o dos efeitos. */
public class TrilhaGdx implements Trilha {

    private static final float VOLUME = 0.4f;

    private final Music musica;

    public TrilhaGdx(Music musica) {
        this.musica = musica;
        musica.setLooping(true);
        musica.setVolume(VOLUME);
    }

    @Override
    public void tocar() {
        musica.play();
    }

    @Override
    public void pausar() {
        musica.pause();
    }
}
