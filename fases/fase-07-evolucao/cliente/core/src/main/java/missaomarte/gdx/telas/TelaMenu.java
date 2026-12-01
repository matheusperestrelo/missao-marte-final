package missaomarte.gdx.telas;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import missaomarte.gdx.ComandoMenu;
import missaomarte.gdx.ControleMenu;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.ModoEntrada;
import missaomarte.gdx.TelaBase;
import missaomarte.gdx.toque.AreasLista;
import missaomarte.gdx.toque.ReageAoVoltar;
import missaomarte.gdx.toque.Retangulo;

/**
 * Menu principal. Converte o teclado em chamadas ao {@link ControleMenu} e desenha o estado dele.
 * As opções mudam entre o modo convidado e o modo logado.
 */
public class TelaMenu extends TelaBase implements ReageAoVoltar {

    private static final float LISTA_X = 240;
    private static final float LISTA_TOPO = 425;
    private static final float LISTA_LARGURA = 400;
    private static final float LINHA_ALTURA = 44;
    private static final float LINHA_ESPACO = 6;

    /** Botões Sim e Não da confirmação (só no modo toque). */
    private static final Retangulo SIM = new Retangulo(200, 60, 180, 50);
    private static final Retangulo NAO = new Retangulo(420, 60, 180, 50);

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

            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (!ativa() || game.getModo() != ModoEntrada.TOQUE) {
                    return false;
                }
                Vector2 ponto = paraMundo(screenX, screenY);
                if (controle.confirmando()) {
                    if (SIM.contem(ponto.x, ponto.y)) {
                        executar(controle.caractere('S'));
                    } else if (NAO.contem(ponto.x, ponto.y)) {
                        executar(controle.caractere('N'));
                    }
                    return true;
                }
                areas().indiceEm(ponto.x, ponto.y).ifPresent(i -> {
                    tocarSelecionar();
                    executar(controle.caractere((char) ('1' + i)));
                });
                return true;
            }
        };
    }

    private AreasLista areas() {
        return new AreasLista(LISTA_X, LISTA_TOPO, LISTA_LARGURA, LINHA_ALTURA, LINHA_ESPACO,
                controle.opcoes().size());
    }

    /** Botão Voltar do Android: cancela a confirmação ou, fora dela, fecha o jogo. */
    @Override
    public void aoVoltar() {
        if (ativa()) {
            executar(controle.voltar());
        }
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

        AreasLista areas = areas();
        for (int i = 0; i < controle.opcoes().size(); i++) {
            Retangulo area = areas.retangulo(i);
            escrever(controle.opcoes().get(i), area.x() + 40, area.y() + area.altura() - 12,
                    area.largura() - 40, Align.left, Color.WHITE, 1.4f);
        }

        if (controle.confirmando()) {
            escrever(ControleMenu.PERGUNTA_LIMPAR, 0, 150, MissaoMarteGame.LARGURA, Align.center,
                    Color.YELLOW, 1.2f);
            if (game.getModo() == ModoEntrada.TOQUE) {
                desenharBotao(SIM, "Sim");
                desenharBotao(NAO, "Não");
            }
        } else {
            controle.mensagem().ifPresent(texto -> escrever(texto, 0, 150, MissaoMarteGame.LARGURA,
                    Align.center, Color.GREEN, 1.2f));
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
        escrever(rotulo, r.x(), r.y() + r.altura() - 14, r.largura(), Align.center, Color.WHITE, 1.4f);
    }
}
