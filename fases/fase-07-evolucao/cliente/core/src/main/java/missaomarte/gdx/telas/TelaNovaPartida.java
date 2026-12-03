package missaomarte.gdx.telas;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.TextInputListener;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import missaomarte.application.Dificuldade;
import missaomarte.gdx.FormularioNovaPartida;
import missaomarte.gdx.FormularioNovaPartida.Etapa;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.ModoEntrada;
import missaomarte.gdx.ResultadoFormulario;
import missaomarte.gdx.TelaBase;
import missaomarte.gdx.toque.Retangulo;
import missaomarte.gdx.visual.VisualCenario;

/** Nova partida: nome do piloto, dificuldade e cenário. O estado fica no {@link FormularioNovaPartida}. */
public class TelaNovaPartida extends TelaBase {

    private static final String DICA_NOME = "Enter confirma · vazio = Piloto Anônimo · Esc volta ao Menu";
    private static final String DICA_DIFICULDADE =
            "Cima/baixo: dificuldade · Esquerda/direita: cenário · Enter inicia · Esc volta ao nome";

    private static final String DICA_CONTA = "Logado: a partida usa o nome da conta";
    private static final String DICA_DIFICULDADE_CONTA =
            "Cima/baixo: dificuldade · Esquerda/direita: cenário · Enter inicia · Esc volta ao Menu";

    private static final String DICA_NOME_TOQUE = "Toque no nome para digitar · vazio = Piloto Anônimo";

    // Áreas tocáveis (mundo, y para cima): o nome, a lista de dificuldades e o botão Começar.
    private static final Retangulo AREA_NOME = new Retangulo(120, 385, 560, 60);
    private static final Retangulo AREA_DIFICULDADE = new Retangulo(120, 185, 290, 140);
    private static final Retangulo AREA_CENARIO = new Retangulo(420, 185, 340, 140);
    private static final Retangulo AREA_COMECAR = new Retangulo(300, 60, 200, 60);

    private final FormularioNovaPartida formulario;

    public TelaNovaPartida(MissaoMarteGame game) {
        super(game);
        // Logado: o nome é o da conta e a tela começa na dificuldade.
        this.formulario = new FormularioNovaPartida(game.getConta().nome());
    }

    @Override
    protected InputProcessor entrada() {
        return new InputAdapter() {
            @Override
            public boolean keyTyped(char caractere) {
                if (!ativa()) {
                    return false;
                }
                formulario.caractere(caractere);
                return true;
            }

            @Override
            public boolean keyDown(int keycode) {
                if (!ativa()) {
                    return false;
                }
                switch (keycode) {
                    case Keys.BACKSPACE:
                        formulario.apagar();
                        return true;
                    case Keys.UP:
                        tocarSeDificuldade();
                        formulario.cima();
                        return true;
                    case Keys.DOWN:
                        tocarSeDificuldade();
                        formulario.baixo();
                        return true;
                    case Keys.RIGHT:
                        tocarSeDificuldade();
                        formulario.proximoCenario();
                        return true;
                    case Keys.LEFT:
                        tocarSeDificuldade();
                        formulario.cenarioAnterior();
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        executar(formulario.enter());
                        return true;
                    case Keys.ESCAPE:
                        executar(formulario.esc());
                        return true;
                    default:
                        return false;
                }
            }

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (!ativa() || game.getModo() != ModoEntrada.TOQUE) {
                    return false;
                }
                Vector2 ponto = paraMundo(screenX, screenY);
                if (AREA_COMECAR.contem(ponto.x, ponto.y)) {
                    executar(formulario.comecar());
                } else if (AREA_DIFICULDADE.contem(ponto.x, ponto.y)) {
                    tocarSelecionar();
                    formulario.proximaDificuldade();
                } else if (AREA_CENARIO.contem(ponto.x, ponto.y)) {
                    tocarSelecionar();
                    formulario.proximoCenario();
                } else if (AREA_NOME.contem(ponto.x, ponto.y) && !formulario.nomeDaConta()) {
                    pedirNome();
                }
                return true;
            }
        };
    }

    /** Abre a caixa de texto nativa já com o nome atual; cancelar não muda nada. */
    private void pedirNome() {
        Gdx.input.getTextInput(new TextInputListener() {
            @Override
            public void input(String texto) {
                // Pode chegar fora da thread de render e depois de a tela sair: aplica na thread do jogo.
                Gdx.app.postRunnable(() -> {
                    if (ativa()) {
                        formulario.definirNome(texto);
                    }
                });
            }

            @Override
            public void canceled() {
                // o nome não muda
            }
        }, "Nome do piloto", formulario.nome(), "");
    }

    private void tocarSeDificuldade() {
        if (formulario.etapa() == Etapa.DIFICULDADE) {
            tocarSelecionar();
        }
    }

    private void executar(ResultadoFormulario resultado) {
        switch (resultado) {
            case INICIAR:
                tocarSelecionar();
                game.iniciarPartida(formulario.nome(), formulario.selecionada(), formulario.cenario());
                break;
            case VOLTAR_MENU:
                game.irParaMenu();
                break;
            case CONTINUA:
            default:
                break;
        }
    }

    @Override
    protected void desenhar(float delta) {
        boolean noNome = formulario.etapa() == Etapa.NOME;
        Color corNome = noNome ? Color.YELLOW : Color.LIGHT_GRAY;
        Color corLista = noNome ? Color.LIGHT_GRAY : Color.YELLOW;

        // O fundo já mostra o cenário escolhido.
        desenharFundo(VisualCenario.fundo(formulario.cenario()));
        game.getBatch().begin();
        escrever("Nova partida", 0, 540, MissaoMarteGame.LARGURA, Align.center, Color.WHITE, 2f);

        escrever("Nome do piloto:", 120, 440, 560, Align.left, corNome, 1.2f);
        escrever(formulario.nome() + (noNome ? "_" : ""), 120, 410, 560, Align.left, Color.WHITE, 1.4f);
        boolean toque = game.getModo() == ModoEntrada.TOQUE;
        escrever(formulario.nomeDaConta() ? DICA_CONTA : (toque ? DICA_NOME_TOQUE : DICA_NOME),
                120, 375, 560, Align.left, Color.GRAY, 1f);

        escrever("Dificuldade:", 120, 310, 280, Align.left, corLista, 1.2f);
        float y = 280;
        for (Dificuldade opcao : formulario.opcoes()) {
            boolean marcada = opcao == formulario.selecionada();
            String texto = (marcada ? "> " : "  ") + opcao;
            Color cor = marcada ? (noNome ? Color.WHITE : Color.YELLOW) : Color.GRAY;
            y -= escrever(texto, 140, y, 270, Align.left, cor, 1.4f) + 14;
        }

        escrever("Cenário:", 420, 310, 340, Align.left, corLista, 1.2f);
        String nomeCenario = noNome ? formulario.cenario().nome() : "< " + formulario.cenario().nome() + " >";
        float alturaNome = escrever(nomeCenario, 420, 280, 340, Align.left, noNome ? Color.WHITE : Color.YELLOW, 1.2f);
        escrever(formulario.cenario().descricao(), 420, 280 - alturaNome - 12, 340, Align.left, Color.LIGHT_GRAY, 1f);
        if (toque) {
            escrever("Toque na dificuldade ou no cenário para trocar", 120, 150, 560, Align.left, Color.GRAY, 1f);
            desenharBotao(AREA_COMECAR, "Começar");
        } else if (!noNome) {
            escrever(formulario.nomeDaConta() ? DICA_DIFICULDADE_CONTA : DICA_DIFICULDADE,
                    120, 150, 560, Align.left, Color.GRAY, 1f);
        }
        game.getBatch().end();
    }

    private void desenharBotao(Retangulo r, String rotulo) {
        game.getBatch().end();
        game.getShapeRenderer().begin(ShapeRenderer.ShapeType.Filled);
        game.getShapeRenderer().setColor(0.2f, 0.25f, 0.4f, 1f);
        game.getShapeRenderer().rect(r.x(), r.y(), r.largura(), r.altura());
        game.getShapeRenderer().end();
        game.getBatch().begin();
        escrever(rotulo, r.x(), r.y() + r.altura() - 18, r.largura(), Align.center, Color.WHITE, 1.4f);
    }
}
