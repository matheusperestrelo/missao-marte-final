package missaomarte.gdx;

import java.util.List;
import java.util.Optional;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;

import missaomarte.application.ResumoPartida;
import missaomarte.gdx.visual.TextoCaixaFinal;

/**
 * Desenha o que fica por cima do mapa. Nesta tarefa só a caixa final: retângulo escuro
 * semitransparente com as linhas de {@link TextoCaixaFinal}. Barra, painel e rodapé vêm na tarefa 5.
 */
public class HudRenderer {

    private static final float CAIXA_LARGURA = 360f;
    private static final float CAIXA_ALTURA = 240f;
    private static final Color COR_CAIXA = new Color(0f, 0f, 0f, 0.8f);

    private final MissaoMarteGame game;
    private final MapaGeometria geometria;

    public HudRenderer(MissaoMarteGame game, MapaGeometria geometria) {
        this.game = game;
        this.geometria = geometria;
    }

    /** Caixa centralizada sobre o mapa. Chamar com o batch fora de {@code begin()}/{@code end()}. */
    public void desenharCaixaFinal(ResumoPartida resumo, int total, Optional<String> causa, boolean entrouTop10) {
        float x = geometria.origemX() + (geometria.larguraGrade() - CAIXA_LARGURA) / 2f;
        float y = geometria.origemY() + (geometria.alturaGrade() - CAIXA_ALTURA) / 2f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        ShapeRenderer shapes = game.getShapeRenderer();
        shapes.begin(ShapeType.Filled);
        shapes.setColor(COR_CAIXA);
        shapes.rect(x, y, CAIXA_LARGURA, CAIXA_ALTURA);
        shapes.end();

        game.getBatch().begin();
        List<String> linhas = TextoCaixaFinal.linhas(resumo, total, causa, entrouTop10);
        float cursor = y + CAIXA_ALTURA - 16f;
        for (int i = 0; i < linhas.size(); i++) {
            Color cor = Color.WHITE;
            float escala = 1f;
            if (i == 0) {
                cor = resumo.vitoria() ? Color.GREEN : Color.RED;
                escala = 1.6f;
            } else if (i == linhas.size() - 1) {
                cor = Color.CYAN;
            }
            cursor -= escrever(linhas.get(i), x, cursor, cor, escala) + 10f;
        }
        game.getBatch().end();
    }

    private float escrever(String texto, float x, float y, Color cor, float escala) {
        BitmapFont fonte = game.getFonte();
        fonte.getData().setScale(escala);
        fonte.setColor(cor);
        float altura = fonte.draw(game.getBatch(), texto, x, y, CAIXA_LARGURA, Align.center, true).height;
        fonte.setColor(Color.WHITE);
        fonte.getData().setScale(1f);
        return altura;
    }
}
