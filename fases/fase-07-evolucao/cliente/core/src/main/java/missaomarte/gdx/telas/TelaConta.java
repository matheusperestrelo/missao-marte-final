package missaomarte.gdx.telas;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

import missaomarte.gdx.ControleConta;
import missaomarte.gdx.ControleConta.Estado;
import missaomarte.gdx.FormularioConta;
import missaomarte.gdx.FormularioConta.Campo;
import missaomarte.gdx.FormularioConta.Modo;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.TelaBase;

/**
 * Entrar / Criar conta: nome e senha mascarada. Tab ou setas trocam o campo,
 * F2 alterna o modo, Enter confirma e Esc volta ao Menu. A lógica fica no
 * {@link ControleConta}; a tela só repassa teclas e desenha.
 */
public class TelaConta extends TelaBase {

    private static final String DICA =
            "Tab/setas trocam o campo · F2 alterna entrar/criar · Enter confirma · Esc volta";

    private final ControleConta controle;

    public TelaConta(MissaoMarteGame game) {
        super(game);
        this.controle = new ControleConta(game.getServidor(), game.getConta());
    }

    @Override
    protected InputProcessor entrada() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char caractere) {
                if (!ativa()) {
                    return false;
                }
                controle.caractere(caractere);
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (!ativa()) {
                    return false;
                }
                switch (keycode) {
                    case Keys.TAB:
                    case Keys.UP:
                    case Keys.DOWN:
                        controle.trocarCampo();
                        return true;
                    case Keys.F2:
                        tocarSelecionar();
                        controle.alternarModo();
                        return true;
                    case Keys.BACKSPACE:
                        controle.apagar();
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        controle.confirmar();
                        return true;
                    case Keys.ESCAPE:
                        if (controle.podeVoltar()) {
                            game.irParaMenu();
                        }
                        return true;
                    default:
                        return false;
                }
            }
        };
    }

    @Override
    protected void desenhar(float delta) {
        // A resposta do servidor chega pelo callback; a navegação acontece aqui, no quadro seguinte.
        if (controle.estado() == Estado.CONCLUIDO) {
            game.irParaMenu();
            return;
        }
        FormularioConta f = controle.formulario();
        boolean criar = f.modo() == Modo.CRIAR_CONTA;
        boolean noNome = f.campo() == Campo.NOME;

        desenharFundo();
        game.getBatch().begin();
        escrever(criar ? "Criar conta" : "Entrar", 0, 540, MissaoMarteGame.LARGURA, Align.center, Color.WHITE, 2f);
        escrever(criar ? "(F2 para entrar numa conta existente)" : "(F2 para criar uma conta nova)",
                0, 495, MissaoMarteGame.LARGURA, Align.center, Color.GRAY, 1f);

        escrever("Nome:", 160, 420, 480, Align.left, noNome ? Color.YELLOW : Color.LIGHT_GRAY, 1.2f);
        escrever(f.nome() + (noNome ? "_" : ""), 160, 390, 480, Align.left, Color.WHITE, 1.4f);

        escrever("Senha:", 160, 330, 480, Align.left, noNome ? Color.LIGHT_GRAY : Color.YELLOW, 1.2f);
        escrever(f.senhaMascarada() + (noNome ? "" : "_"), 160, 300, 480, Align.left, Color.WHITE, 1.4f);

        if (criar) {
            escrever("Nome: 3 a 20 letras, números, _ ou -  ·  Senha: 8 caracteres ou mais",
                    0, 250, MissaoMarteGame.LARGURA, Align.center, Color.GRAY, 1f);
        }
        controle.mensagem().ifPresent(texto -> escrever(texto, 60, 200, 680, Align.center,
                controle.estado() == Estado.ENVIANDO ? Color.CYAN : Color.ORANGE, 1.1f));
        escrever(DICA, 0, 60, MissaoMarteGame.LARGURA, Align.center, Color.GRAY, 1f);
        game.getBatch().end();
    }
}
