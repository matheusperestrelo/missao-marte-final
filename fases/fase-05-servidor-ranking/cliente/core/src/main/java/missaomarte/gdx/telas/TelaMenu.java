package missaomarte.gdx.telas;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

import missaomarte.gdx.ComandoMenu;
import missaomarte.gdx.ControleMenu;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.TelaBase;

/**
 * Menu principal. Converte o teclado em chamadas ao {@link ControleMenu} e desenha o estado dele.
 * As opções mudam entre o modo convidado e o modo logado.
 */
public class TelaMenu extends TelaBase {

    private final ControleMenu controle;

    public TelaMenu(MissaoMarteGame game) {
        super(game);
        this.controle = new ControleMenu(game.getRanking(), game.getConta());
    }

    @Override
    protected InputProcessor entrada() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char caractere) {
                if (!ativa()) {
                    return false;
                }
                boolean opcao = !controle.confirmando() && caractere >= '1' && caractere <= controle.ultimaOpcao();
                if (opcao) {
                    tocarSelecionar();
                }
                executar(controle.caractere(caractere));
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (!ativa() || keycode != Keys.ESCAPE) {
                    return false;
                }
                executar(controle.esc());
                return true;
            }
        };
    }

    private void executar(ComandoMenu comando) {
        switch (comando) {
            case NOVA_PARTIDA:
                game.irParaNovaPartida();
                break;
            case RANKING:
                game.irParaRanking();
                break;
            case RANKING_GLOBAL:
                game.irParaRankingGlobal();
                break;
            case ENTRAR_CONTA:
                game.irParaConta();
                break;
            case SAIR:
                game.sair();
                break;
            case NADA:
            default:
                break;
        }
    }

    @Override
    protected void desenhar(float delta) {
        desenharFundo();
        game.getBatch().begin();
        escrever("Missão Marte Unifor", 0, 520, MissaoMarteGame.LARGURA, Align.center, Color.WHITE, 2.2f);
        escrever(controle.modo(), 0, 455, MissaoMarteGame.LARGURA, Align.center,
                game.getConta().logado() ? Color.CYAN : Color.LIGHT_GRAY, 1.1f);

        float y = 400;
        for (String opcao : controle.opcoes()) {
            y -= escrever(opcao, 280, y, 340, Align.left, Color.WHITE, 1.4f) + 16;
        }

        if (controle.confirmando()) {
            escrever(ControleMenu.PERGUNTA_LIMPAR, 0, 150, MissaoMarteGame.LARGURA, Align.center,
                    Color.YELLOW, 1.2f);
        } else {
            controle.mensagem().ifPresent(texto -> escrever(texto, 0, 150, MissaoMarteGame.LARGURA,
                    Align.center, Color.GREEN, 1.2f));
        }
        game.getBatch().end();
    }
}
