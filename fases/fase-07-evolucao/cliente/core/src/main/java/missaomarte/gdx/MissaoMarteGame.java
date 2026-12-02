package missaomarte.gdx;

import java.time.Clock;
import java.util.Optional;
import java.util.Random;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import missaomarte.application.Dificuldade;
import missaomarte.application.GameSession;
import missaomarte.application.MissaoFactory;
import missaomarte.application.ResumoPartida;
import missaomarte.application.ranking.RankingService;
import missaomarte.application.servidor.ServidorDoJogo;
import missaomarte.domain.Cenario;
import missaomarte.gdx.telas.TelaConta;
import missaomarte.gdx.telas.TelaMenu;
import missaomarte.gdx.telas.TelaNovaPartida;
import missaomarte.gdx.telas.TelaPartida;
import missaomarte.gdx.telas.TelaRanking;
import missaomarte.gdx.telas.TelaRankingGlobal;
import missaomarte.gdx.visual.ControleMusica;

/**
 * Ponto de entrada do libGDX: cria os recursos gráficos compartilhados em
 * {@code create()} e os libera em {@code dispose()}. As dependências do jogo
 * chegam pelo construtor; quem as cria é o launcher (raiz de composição).
 */
public class MissaoMarteGame extends Game {

    public static final int LARGURA = 800;
    public static final int ALTURA = 600;

    /** Mapa fixo de 11×11 células (de -5 a +5); a tela de Nova partida não pergunta o tamanho. */
    public static final int TAMANHO_MAPA = 5;

    private final MissaoFactory fabrica;
    private final Random random;
    private final Clock clock;
    private final RankingService ranking;
    private final ServidorDoJogo servidor;
    private final ModoEntrada modo;
    private final ContaAtual conta = new ContaAtual(); // começa como convidado; sessão só em memória

    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont fonte;
    private Recursos recursos;
    private ControleMusica musica;

    public MissaoMarteGame(MissaoFactory fabrica, Random random, Clock clock, RankingService ranking,
                           ServidorDoJogo servidor) {
        this(fabrica, random, clock, ranking, servidor, ModoEntrada.TECLADO);
    }

    public MissaoMarteGame(MissaoFactory fabrica, Random random, Clock clock, RankingService ranking,
                           ServidorDoJogo servidor, ModoEntrada modo) {
        this.modo = modo;
        this.fabrica = fabrica;
        this.random = random;
        this.clock = clock;
        this.ranking = ranking;
        this.servidor = servidor;
    }

    @Override
    public void create() {
        camera = new OrthographicCamera();
        viewport = modo == ModoEntrada.TOQUE
                ? new ExtendViewport(LARGURA, ALTURA, camera)
                : new FitViewport(LARGURA, ALTURA, camera);
        if (modo == ModoEntrada.TOQUE) {
            // Sem isto o Voltar fecha o app de repente; com isto ele chega como keyDown(BACK).
            Gdx.input.setCatchKey(Keys.BACK, true);
        }
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        fonte = new BitmapFont();
        recursos = new Recursos();
        recursos.carregar();
        musica = new ControleMusica(new TrilhaGdx(recursos.musica()));
        musica.aoAbrirMenu();
        setScreen(new TelaMenu(this));
    }

    @Override
    public void dispose() {
        super.dispose(); // esconde a tela atual (hide)
        if (getScreen() != null) {
            getScreen().dispose();
        }
        batch.dispose();
        shapeRenderer.dispose();
        fonte.dispose();
        recursos.dispose();
    }

    // ---------- Navegação ----------

    public void irParaMenu() {
        musica.aoAbrirMenu();
        trocarTela(new TelaMenu(this));
    }

    public void irParaNovaPartida() {
        trocarTela(new TelaNovaPartida(this));
    }

    /** Ranking aberto pelo Menu, sem resumo de partida. */
    public void irParaRanking() {
        trocarTela(new TelaRanking(this, Optional.empty(), false));
    }

    /** Ranking aberto depois de uma vitória, com o resumo e a informação se entrou no Top 10. */
    public void irParaRanking(ResumoPartida resumo, boolean entrou) {
        trocarTela(new TelaRanking(this, Optional.of(resumo), entrou));
    }

    /** Tela Entrar/Criar conta (modo convidado). */
    public void irParaConta() {
        trocarTela(new TelaConta(this));
    }

    /** Ranking global aberto pelo Menu (modo logado). */
    public void irParaRankingGlobal() {
        trocarTela(new TelaRankingGlobal(this, Optional.empty(), Optional.empty()));
    }

    /** Ranking global depois de uma vitória logada, com o resumo e a posição devolvida pelo servidor. */
    public void irParaRankingGlobal(ResumoPartida resumo, Optional<Integer> posicao) {
        trocarTela(new TelaRankingGlobal(this, Optional.of(resumo), posicao));
    }

    /**
     * Cria uma sessão nova (partida do zero) e abre a tela da Partida. Logado, o
     * resultado vai para o servidor; convidado, a vitória vai para o ranking local.
     */
    public void iniciarPartida(String piloto, Dificuldade dificuldade, Cenario cenario) {
        GameSession sessao = new GameSession(fabrica, random, clock);
        sessao.iniciar(piloto, dificuldade, TAMANHO_MAPA, cenario);
        ControlePartida controle = conta.logado()
                ? new ControlePartida(sessao, ranking, new EnvioPartida(servidor, conta))
                : new ControlePartida(sessao, ranking);
        trocarTela(new TelaPartida(this, controle));
    }

    /** Fecha o jogo; o libGDX chama {@code dispose()} e libera os recursos. */
    public void sair() {
        Gdx.app.exit();
    }

    // As telas são leves e recriadas a cada navegação; a anterior é liberada aqui.
    private void trocarTela(Screen nova) {
        Screen anterior = getScreen();
        setScreen(nova);
        if (anterior != null) {
            anterior.dispose();
        }
    }

    // ---------- Recursos e dependências compartilhados ----------

    public MissaoFactory getFabrica() {
        return fabrica;
    }

    public Random getRandom() {
        return random;
    }

    public Clock getClock() {
        return clock;
    }

    public RankingService getRanking() {
        return ranking;
    }

    public ServidorDoJogo getServidor() {
        return servidor;
    }

    public ContaAtual getConta() {
        return conta;
    }

    public OrthographicCamera getCamera() {
        return camera;
    }

    public ModoEntrada getModo() {
        return modo;
    }

    public Viewport getViewport() {
        return viewport;
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public ShapeRenderer getShapeRenderer() {
        return shapeRenderer;
    }

    public ControleMusica getMusica() {
        return musica;
    }

    public Recursos getRecursos() {
        return recursos;
    }

    public BitmapFont getFonte() {
        return fonte;
    }
}
