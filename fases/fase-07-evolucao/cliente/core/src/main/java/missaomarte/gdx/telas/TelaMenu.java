package missaomarte.gdx.telas;

import java.util.Random;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;

import missaomarte.domain.Direcao;
import missaomarte.gdx.ComandoMenu;
import missaomarte.gdx.ControleMenu;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.ModoEntrada;
import missaomarte.gdx.TelaBase;
import missaomarte.gdx.TextoMenu;
import missaomarte.gdx.catalogo.Imagem;
import missaomarte.gdx.visual.DirecaoVisual;
import missaomarte.gdx.toque.AreasLista;
import missaomarte.gdx.toque.ReageAoVoltar;
import missaomarte.gdx.toque.Retangulo;

/**
 * Tela inicial. Converte teclado e toque em chamadas ao {@link ControleMenu} e desenha o
 * estado dele no estilo dos menus de jogos espaciais: logotipo, fundo cinematográfico,
 * lista à esquerda com a opção destacada e um pouco de movimento (estrelas e uma nave
 * cruzando a tela). As opções mudam entre o modo convidado e o modo logado.
 */
public class TelaMenu extends TelaBase implements ReageAoVoltar {

    private static final float LISTA_X = 60;
    private static final float LISTA_TOPO = 400;
    private static final float LISTA_LARGURA = 300;
    private static final float LINHA_ALTURA = 44;
    private static final float LINHA_ESPACO = 6;

    private static final float TITULO_X = 100;
    private static final float TITULO_Y = 462;
    private static final Color LARANJA = new Color(1f, 0.48f, 0.12f, 1f);
    private static final Color AZUL_CLARO = new Color(0.55f, 0.85f, 1f, 1f);
    private static final Color TEXTO_APAGADO = new Color(0.72f, 0.76f, 0.83f, 1f);
    private static final String RODAPE_TECLADO = "Setas: escolher  ·  Enter: confirmar  ·  1-%c: atalho";
    private static final String RODAPE_TOQUE = "Toque na opção";
    private static final String ASSINATURA = "UNIFOR · FASE 7";

    /** A nave cruza a tela a cada {@code CICLO_VOO} segundos, levando {@code DURACAO_VOO}. */
    private static final float CICLO_VOO = 14f;
    private static final float DURACAO_VOO = 5f;
    private static final float ALTURA_VOO = 72f;

    private static final int ESTRELAS = 70;

    /** Botões Sim e Não da confirmação (só no modo toque). */
    private static final Retangulo SIM = new Retangulo(200, 60, 180, 50);
    private static final Retangulo NAO = new Retangulo(420, 60, 180, 50);

    private final ControleMenu controle;
    private final float[] estrelaX = new float[ESTRELAS];
    private final float[] estrelaY = new float[ESTRELAS];
    private final float[] estrelaVelocidade = new float[ESTRELAS];
    private float tempo;

    public TelaMenu(MissaoMarteGame game) {
        super(game);
        this.controle = new ControleMenu(game.getRanking(), game.getConta());
        // Camada de estrelas próximas que passa devagar por cima do fundo (paralaxe).
        Random sorteio = new Random(5);
        for (int i = 0; i < ESTRELAS; i++) {
            estrelaX[i] = sorteio.nextFloat() * MissaoMarteGame.LARGURA;
            estrelaY[i] = sorteio.nextFloat() * 600f;
            estrelaVelocidade[i] = 6f + sorteio.nextFloat() * 22f;
        }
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
                if (!ativa()) {
                    return false;
                }
                switch (keycode) {
                    case Keys.ESCAPE:
                        executar(controle.esc());
                        return true;
                    case Keys.UP:
                        if (!controle.confirmando()) {
                            tocarSelecionar();
                        }
                        controle.cima();
                        return true;
                    case Keys.DOWN:
                        if (!controle.confirmando()) {
                            tocarSelecionar();
                        }
                        controle.baixo();
                        return true;
                    case Keys.ENTER:
                    case Keys.NUMPAD_ENTER:
                        if (!controle.confirmando()) {
                            tocarSelecionar();
                        }
                        executar(controle.confirmar());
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
        tempo += delta;
        desenharFundo(Imagem.FUNDO_MENU);
        desenharEstrelas(delta);
        desenharDestaque();

        SpriteBatch batch = game.getBatch();
        batch.begin();
        if (!controle.confirmando()) {
            desenharVoo(batch);
        }
        batch.draw(game.getRecursos().textura(Imagem.TITULO), TITULO_X, TITULO_Y);
        escrever(controle.modo().toUpperCase(java.util.Locale.ROOT), 0, TITULO_Y - 6, MissaoMarteGame.LARGURA,
                Align.center, game.getConta().logado() ? AZUL_CLARO : TEXTO_APAGADO, 1f);

        AreasLista areas = areas();
        for (int i = 0; i < controle.opcoes().size(); i++) {
            Retangulo area = areas.retangulo(i);
            String opcao = controle.opcoes().get(i);
            boolean marcada = i == controle.selecionada();
            float texto = area.y() + area.altura() - 13;
            escrever(TextoMenu.atalho(opcao), area.x() + 14, texto, 20, Align.left,
                    marcada ? LARANJA : Color.GRAY, 1.3f);
            escrever(TextoMenu.rotulo(opcao), area.x() + 40, texto, area.largura() - 40, Align.left,
                    marcada ? Color.WHITE : TEXTO_APAGADO, 1.3f);
        }

        if (controle.confirmando()) {
            escrever(ControleMenu.PERGUNTA_LIMPAR, 0, 135, MissaoMarteGame.LARGURA, Align.center,
                    Color.YELLOW, 1.2f);
            if (game.getModo() == ModoEntrada.TOQUE) {
                desenharBotao(SIM, "Sim");
                desenharBotao(NAO, "Não");
            }
        } else {
            controle.mensagem().ifPresent(texto -> escrever(texto, 0, 135, MissaoMarteGame.LARGURA,
                    Align.center, Color.GREEN, 1.2f));
        }
        String rodape = game.getModo() == ModoEntrada.TOQUE
                ? RODAPE_TOQUE : String.format(RODAPE_TECLADO, controle.ultimaOpcao());
        escrever(rodape, LISTA_X, 30, 500, Align.left, Color.GRAY, 1f);
        escrever(ASSINATURA, 0, 30, MissaoMarteGame.LARGURA - 24, Align.right, Color.DARK_GRAY, 1f);
        batch.end();
    }

    /** Estrelas próximas passando da direita para a esquerda. */
    private void desenharEstrelas(float delta) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        ShapeRenderer shapes = game.getShapeRenderer();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        for (int i = 0; i < ESTRELAS; i++) {
            estrelaX[i] -= estrelaVelocidade[i] * delta;
            if (estrelaX[i] < 0) {
                estrelaX[i] += MissaoMarteGame.LARGURA;
            }
            float brilho = 0.35f + estrelaVelocidade[i] / 40f;
            shapes.setColor(brilho, brilho, Math.min(1f, brilho + 0.1f), 0.8f);
            float lado = estrelaVelocidade[i] > 20f ? 2f : 1f;
            shapes.rect(estrelaX[i], estrelaY[i], lado, lado);
        }
        shapes.end();
    }

    /** Barra da opção destacada: degradê laranja que some para a direita, com filete pulsando. */
    private void desenharDestaque() {
        Retangulo area = areas().retangulo(controle.selecionada());
        float pulso = 0.75f + 0.25f * MathUtils.sin(tempo * 4f);
        Color forte = new Color(LARANJA.r, LARANJA.g, LARANJA.b, 0.85f * pulso);
        Color some = new Color(LARANJA.r, LARANJA.g, LARANJA.b, 0f);
        Gdx.gl.glEnable(GL20.GL_BLEND);
        ShapeRenderer shapes = game.getShapeRenderer();
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.rect(area.x(), area.y(), area.largura(), area.altura(), forte, some, some, forte);
        shapes.setColor(1f, 0.75f, 0.45f, 1f);
        shapes.rect(area.x(), area.y(), 4, area.altura());
        shapes.end();
    }

    /** A nave do jogo cruza a tela de tempos em tempos, com o propulsor aceso. */
    private void desenharVoo(SpriteBatch batch) {
        float fase = tempo % CICLO_VOO;
        if (fase > DURACAO_VOO) {
            return;
        }
        float lado = 40f;
        float x = -lado + (MissaoMarteGame.LARGURA + 2 * lado) * (fase / DURACAO_VOO);
        float y = ALTURA_VOO + 6f * MathUtils.sin(fase * 2f);
        float graus = DirecaoVisual.graus(Direcao.DIREITA);
        int quadro = ((int) (tempo * 8f)) % Imagem.PROPULSOR.quadros();
        TextureRegion chama = game.getRecursos().quadro(Imagem.PROPULSOR, quadro);
        TextureRegion nave = game.getRecursos().quadro(Imagem.NAVE, 0);
        batch.draw(chama, x, y, lado / 2f, lado / 2f, lado, lado, 1f, 1f, graus);
        batch.draw(nave, x, y, lado / 2f, lado / 2f, lado, lado, 1f, 1f, graus);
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
