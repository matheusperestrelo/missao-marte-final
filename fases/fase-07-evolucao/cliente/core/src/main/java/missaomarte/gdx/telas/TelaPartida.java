package missaomarte.gdx.telas;

import java.util.Map;
import java.util.Optional;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;

import missaomarte.gdx.ControlePartida;
import missaomarte.gdx.DestinoFim;
import missaomarte.gdx.HudRenderer;
import missaomarte.gdx.MapaGeometria;
import missaomarte.gdx.MapeadorTeclas;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.MundoRenderer;
import missaomarte.gdx.ModoEntrada;
import missaomarte.gdx.TelaBase;
import missaomarte.gdx.toque.BotaoToque;
import missaomarte.gdx.toque.LayoutBotoes;
import missaomarte.gdx.toque.Retangulo;
import missaomarte.application.Acao;
import missaomarte.application.ResultadoTurno;
import missaomarte.gdx.visual.DirecaoVisual;
import missaomarte.gdx.visual.EfeitosPartida;
import missaomarte.gdx.visual.MovimentoSuave;
import missaomarte.gdx.visual.ReacaoTurno;
import missaomarte.gdx.visual.RelogioAnimacao;
import missaomarte.gdx.visual.VisualCenario;

/**
 * Partida: converte tecla em {@code Acao} (via {@link MapeadorTeclas} e {@link ControlePartida})
 * e desenha o estado da sessão. Não tem regra de jogo.
 */
public class TelaPartida extends TelaBase {

    private static final float LADO = 48f;
    private static final float ORIGEM_X = 16f;
    private static final float ORIGEM_Y = 36f;
    private static final Color COR_FUNDO_GRADE = new Color(0.10f, 0.10f, 0.18f, 1f);
    private static final Color COR_BOTAO = new Color(0.20f, 0.30f, 0.55f, 0.85f);
    private static final Color COR_LINHA_GRADE = new Color(0.30f, 0.30f, 0.42f, 1f);

    private final ControlePartida controle;
    private final MapeadorTeclas mapeador = new MapeadorTeclas();
    private final MapaGeometria geometria;
    private final MundoRenderer mundo;
    private final HudRenderer hud;
    private final RelogioAnimacao relogio = new RelogioAnimacao();
    private final DirecaoVisual direcao = new DirecaoVisual();
    private final MovimentoSuave movimento = new MovimentoSuave();
    private final EfeitosPartida efeitos = new EfeitosPartida();
    private LayoutBotoes layout;
    private float larguraDoLayout = -1f;

    public TelaPartida(MissaoMarteGame game, ControlePartida controle) {
        super(game);
        this.controle = controle;
        this.geometria = MapaGeometria.de(controle.sessao().getMissao().getMapa(), ORIGEM_X, ORIGEM_Y, LADO);
        this.mundo = new MundoRenderer(game.getRecursos(), geometria);
        this.hud = new HudRenderer(game, geometria);
    }

    @Override
    protected InputProcessor entrada() {
        return new InputAdapter() {
            // Um turno por toque de tecla: o libGDX não repete keyDown ao segurar a tecla.
            @Override
            public boolean keyDown(int keycode) {
                if (!ativa()) {
                    return false;
                }
                if (keycode == Keys.ENTER || keycode == Keys.NUMPAD_ENTER) {
                    // Durante o envio ao servidor o controle devolve NENHUM: o Enter é ignorado.
                    if (caixaVisivel()) {
                        navegar(controle.enter());
                    }
                    return true;
                }
                if (keycode == Keys.R && controle.terminada()) {
                    controle.tentarEnviarDeNovo();
                    return true;
                }
                executar(mapeador.acao(keycode));
                return true;
            }

            // Um turno por toque: touchDown dispara uma vez; segurar o dedo não repete.
            @Override
            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                if (!ativa() || game.getModo() != ModoEntrada.TOQUE) {
                    return false;
                }
                if (controle.terminada()) {
                    // Caixa final: o toque vale Enter; os botões não jogam turno.
                    if (caixaVisivel()) {
                        navegar(controle.enter());
                    }
                    return true;
                }
                Vector2 ponto = paraMundo(screenX, screenY);
                layout().botaoEm(ponto.x, ponto.y).ifPresent(b -> executar(Optional.of(b.acao())));
                return true;
            }
        };
    }

    /** Mesmo caminho da tecla e do botão: executa o turno e reage ao resultado. */
    private void executar(Optional<Acao> acao) {
        controle.tecla(acao);
        direcao.registrar(controle.ultimaAcao());
        controle.ultimoResultado().ifPresent(this::reagir);
        if (controle.abandonada()) {
            game.irParaMenu();
        }
    }

    private LayoutBotoes layout() {
        float largura = game.getViewport().getWorldWidth();
        if (layout == null || largura != larguraDoLayout) {
            layout = LayoutBotoes.calcular(largura, game.getViewport().getWorldHeight());
            larguraDoLayout = largura;
        }
        return layout;
    }

    private void desenharBotoes() {
        Map<BotaoToque, Retangulo> botoes = layout().retangulos();
        ShapeRenderer shapes = game.getShapeRenderer();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        shapes.begin(ShapeType.Filled);
        shapes.setColor(COR_BOTAO);
        for (Retangulo r : botoes.values()) {
            shapes.rect(r.x(), r.y(), r.largura(), r.altura());
        }
        shapes.end();
        shapes.begin(ShapeType.Line);
        shapes.setColor(Color.WHITE);
        for (Retangulo r : botoes.values()) {
            shapes.rect(r.x(), r.y(), r.largura(), r.altura());
        }
        shapes.end();
        SpriteBatch batch = game.getBatch();
        batch.begin();
        for (Map.Entry<BotaoToque, Retangulo> e : botoes.entrySet()) {
            Retangulo r = e.getValue();
            escrever(e.getKey().rotulo(), r.x(), r.y() + r.altura() / 2f + 7f, r.largura(),
                    Align.center, Color.WHITE, 1f);
        }
        batch.end();
    }

    private void reagir(ResultadoTurno turno) {
        ReacaoTurno reacao = ReacaoTurno.de(turno, controle.sessao().getMissao().getNave().posicao());
        reacao.efeito().ifPresent(som -> game.getRecursos().som(som).play());
        efeitos.receber(reacao);
        if (controle.terminada()) {
            game.getMusica().aoTerminarPartida();
        }
    }

    private boolean caixaVisivel() {
        return efeitos.caixaVisivel(controle.terminada(), movimento.todosChegaram());
    }

    private void navegar(DestinoFim destino) {
        switch (destino) {
            case RANKING:
                if (!controle.online()) {
                    game.irParaRanking(controle.resumo(), controle.entrouNoRanking());
                } else if (game.getConta().logado()) {
                    game.irParaRankingGlobal(controle.resumo(), controle.posicaoGlobal());
                } else {
                    game.irParaMenu(); // a sessão expirou durante o envio: volta ao Menu como convidado
                }
                break;
            case MENU:
                game.irParaMenu();
                break;
            case NENHUM:
            default:
                break;
        }
    }

    @Override
    protected void desenhar(float delta) {
        movimento.sincronizar(controle.sessao().getMissao().elementos());
        movimento.avancar(delta);
        relogio.avancar(delta);
        efeitos.avancar(delta);
        desenharFundo(VisualCenario.fundo(controle.sessao().getCenario()));
        desenharGrade();
        SpriteBatch batch = game.getBatch();
        batch.begin();
        mundo.desenhar(batch, controle.sessao().getMissao(), movimento, relogio, direcao, efeitos);
        batch.end();
        hud.desenhar(controle.sessao(), controle.mensagens(), controle.alerta());
        if (game.getModo() == ModoEntrada.TOQUE && !controle.terminada()) {
            desenharBotoes();
        }
        if (caixaVisivel()) {
            efeitos.consumirSomFinal().ifPresent(som -> game.getRecursos().som(som).play());
            hud.desenharCaixaFinal(controle.resumo(), controle.sessao().getMissao().getTotal(),
                    controle.causa(), controle.entrouNoRanking(), controle.linhasEnvio(), !controle.enviando());
        }
    }

    private void desenharGrade() {
        ShapeRenderer shapes = game.getShapeRenderer();
        shapes.begin(ShapeType.Filled);
        shapes.setColor(COR_FUNDO_GRADE);
        shapes.rect(geometria.origemX(), geometria.origemY(), geometria.larguraGrade(), geometria.alturaGrade());
        shapes.end();

        shapes.begin(ShapeType.Line);
        shapes.setColor(COR_LINHA_GRADE);
        int n = geometria.celulasPorLado();
        for (int i = 0; i <= n; i++) {
            float deslocamento = i * geometria.lado();
            shapes.line(geometria.origemX() + deslocamento, geometria.origemY(),
                    geometria.origemX() + deslocamento, geometria.origemY() + geometria.alturaGrade());
            shapes.line(geometria.origemX(), geometria.origemY() + deslocamento,
                    geometria.origemX() + geometria.larguraGrade(), geometria.origemY() + deslocamento);
        }
        shapes.end();
    }
}
