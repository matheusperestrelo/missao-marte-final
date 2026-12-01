package missaomarte.gdx.toque;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputProcessor;

/**
 * Embrulha a entrada de uma tela no modo toque. Repassa tudo, menos o botão Voltar do Android:
 * se a tela é {@link ReageAoVoltar}, chama {@code aoVoltar()}; senão, entrega o Esc.
 */
public class ProcessadorToque implements InputProcessor {

    private final InputProcessor tela;
    private final ReageAoVoltar voltar;

    /** @param voltar tratamento próprio do Voltar, ou {@code null} para entregar o Esc à tela */
    public ProcessadorToque(InputProcessor tela, ReageAoVoltar voltar) {
        this.tela = tela;
        this.voltar = voltar;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Keys.BACK) {
            if (voltar == null) {
                return tela.keyDown(Keys.ESCAPE);
            }
            voltar.aoVoltar();
            return true;
        }
        return tela.keyDown(keycode);
    }

    @Override
    public boolean keyUp(int keycode) {
        return tela.keyUp(keycode);
    }

    @Override
    public boolean keyTyped(char character) {
        return tela.keyTyped(character);
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return tela.touchDown(screenX, screenY, pointer, button);
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return tela.touchUp(screenX, screenY, pointer, button);
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return tela.touchCancelled(screenX, screenY, pointer, button);
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return tela.touchDragged(screenX, screenY, pointer);
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return tela.mouseMoved(screenX, screenY);
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return tela.scrolled(amountX, amountY);
    }
}
