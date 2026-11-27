package missaomarte.gdx.visual;

import java.util.Optional;

import missaomarte.domain.Posicao;
import missaomarte.gdx.catalogo.Som;

/**
 * Efeitos visuais da partida que duram no tempo: a explosão (4 quadros de
 * {@link RelogioAnimacao#EXPLOSAO}, uma vez, na célula da colisão) e a nave que
 * some ao fim da explosão quando é destruída. Sem libGDX.
 */
public class EfeitosPartida {

    /** Quadros da explosão (igual a {@code Imagem.EXPLOSAO.quadros()}). */
    static final int QUADROS_EXPLOSAO = 4;

    private Posicao celulaExplosao;
    private float tempoExplosao;
    private boolean destruicaoPendente;
    private boolean naveDestruida;
    private Som somFinal;
    private boolean caixaMostrada;

    /** Recebe a reação de um turno; uma colisão nova reinicia a explosão. */
    public void receber(ReacaoTurno reacao) {
        reacao.somFinal().ifPresent(som -> somFinal = som);
        Optional<Posicao> explosao = reacao.explosao();
        if (explosao.isPresent()) {
            celulaExplosao = explosao.get();
            tempoExplosao = 0f;
            destruicaoPendente = reacao.naveDestruida();
        }
    }

    public void avancar(float delta) {
        if (celulaExplosao == null) {
            return;
        }
        tempoExplosao += delta;
        if (tempoExplosao >= QUADROS_EXPLOSAO * RelogioAnimacao.EXPLOSAO) {
            celulaExplosao = null;
            if (destruicaoPendente) {
                naveDestruida = true;
                destruicaoPendente = false;
            }
        }
    }

    /** Célula da explosão em andamento; vazio se não há explosão tocando. */
    public Optional<Posicao> explosao() {
        return Optional.ofNullable(celulaExplosao);
    }

    /** Quadro da explosão em andamento (0 a 3); 0 se não há explosão. */
    public int quadroExplosao() {
        if (celulaExplosao == null) {
            return 0;
        }
        return Math.min(QUADROS_EXPLOSAO - 1, (int) (tempoExplosao / RelogioAnimacao.EXPLOSAO));
    }

    /** Falso depois que a explosão de uma nave destruída termina. */
    public boolean naveVisivel() {
        return !naveDestruida;
    }

    /**
     * A caixa final só aparece com a partida terminada, a posição desenhada já na lógica
     * e a explosão do último turno acabada. O primeiro quadro em que fica visível libera
     * o som final ({@link #consumirSomFinal()}).
     */
    public boolean caixaVisivel(boolean partidaTerminada, boolean movimentoChegou) {
        boolean visivel = partidaTerminada && movimentoChegou && celulaExplosao == null;
        if (visivel) {
            caixaMostrada = true;
        }
        return visivel;
    }

    /** Som de vitória ou derrota, devolvido uma única vez depois que a caixa ficou visível. */
    public Optional<Som> consumirSomFinal() {
        if (!caixaMostrada || somFinal == null) {
            return Optional.empty();
        }
        Optional<Som> som = Optional.of(somFinal);
        somFinal = null;
        return som;
    }
}
