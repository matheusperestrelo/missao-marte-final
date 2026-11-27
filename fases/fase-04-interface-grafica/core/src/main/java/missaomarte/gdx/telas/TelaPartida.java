package missaomarte.gdx.telas;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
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
import missaomarte.gdx.TelaBase;
import missaomarte.application.ResultadoTurno;
import missaomarte.gdx.visual.DirecaoVisual;
import missaomarte.gdx.visual.EfeitosPartida;
import missaomarte.gdx.visual.MovimentoSuave;
import missaomarte.gdx.visual.ReacaoTurno;
import missaomarte.gdx.visual.RelogioAnimacao;

/**
 * Partida: converte tecla em {@code Acao} (via {@link MapeadorTeclas} e {@link ControlePartida})
 * e desenha o estado da sessão. Não tem regra de jogo.
 */
public class TelaPartida extends TelaBase {

    private static final float LADO = 48f;
    private static final float ORIGEM_X = 16f;
    private static final float ORIGEM_Y = 36f;
    private static final float PAINEL_X = 560f;
    private static final float PAINEL_LARGURA = 230f;
    private static final float PAINEL_TOPO = 580f;
    private static final Color COR_FUNDO_GRADE = new Color(0.10f, 0.10f, 0.18f, 1f);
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
                    if (caixaVisivel()) {
                        navegar(controle.enter());
                    }
                    return true;
                }
                controle.tecla(mapeador.acao(keycode));
                direcao.registrar(controle.ultimaAcao());
                controle.ultimoResultado().ifPresent(TelaPartida.this::reagir);
                if (controle.abandonada()) {
                    game.irParaMenu();
                }
                return true;
            }
        };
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
                game.irParaRanking(controle.resumo(), controle.entrouNoRanking());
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
        desenharGrade();
        SpriteBatch batch = game.getBatch();
        batch.begin();
        mundo.desenhar(batch, controle.sessao().getMissao(), movimento, relogio, direcao, efeitos);
        batch.end();
        desenharTextos();
        if (caixaVisivel()) {
            efeitos.consumirSomFinal().ifPresent(som -> game.getRecursos().som(som).play());
            hud.desenharCaixaFinal(controle.resumo(), controle.sessao().getMissao().getTotal(),
                    controle.causa(), controle.entrouNoRanking());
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

    private void desenharTextos() {
        game.getBatch().begin();
        desenharPainel();
        game.getBatch().end();
    }

    private void desenharPainel() {
        float y = PAINEL_TOPO;
        for (String linha : controle.estado()) {
            y -= escrever(linha, PAINEL_X, y, PAINEL_LARGURA, Align.left, Color.WHITE, 1f) + 8;
        }
        y -= 12;
        for (String mensagem : controle.mensagens()) {
            y -= escrever(mensagem, PAINEL_X, y, PAINEL_LARGURA, Align.left, Color.LIGHT_GRAY, 1f) + 8;
        }
        if (controle.alerta().isPresent()) {
            y -= escrever(controle.alerta().get(), PAINEL_X, y, PAINEL_LARGURA, Align.left, Color.YELLOW, 1f) + 8;
        }
        escrever("W/A/S/D ou setas movem · E embarca · Q ou Esc sai", PAINEL_X, 70, PAINEL_LARGURA,
                Align.left, Color.GRAY, 1f);
    }
}
