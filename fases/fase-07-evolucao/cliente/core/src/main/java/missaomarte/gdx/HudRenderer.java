package missaomarte.gdx;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.utils.Align;

import missaomarte.application.GameSession;
import missaomarte.application.ResumoPartida;
import missaomarte.gdx.catalogo.Imagem;
import missaomarte.gdx.visual.TextoCaixaFinal;
import missaomarte.gdx.visual.TextoHud;

/**
 * Desenha o que fica em volta e por cima do mapa: barra superior (vidas, pontos, tempo), painel lateral,
 * rodapé e a caixa final. Só desenha: textos e contagens vêm de {@link TextoHud} e {@link TextoCaixaFinal}.
 * Layout em 800x600: barra no topo (y 564 a 600), mapa de 16,36 até 544 de largura, painel à direita,
 * rodapé abaixo do mapa.
 */
public class HudRenderer {

    private static final float CAIXA_LARGURA = 360f;
    private static final float CAIXA_ALTURA = 300f; // cabe o status do envio ao servidor
    private static final Color COR_CAIXA = new Color(0f, 0f, 0f, 0.8f);

    private static final float TELA_LARGURA = 800f;
    private static final float ICONE = 24f;
    private static final float ICONE_PASSO = 28f;
    private static final float BARRA_TEXTO_Y = 588f;
    private static final float BARRA_ICONE_Y = 568f;
    private static final float MARGEM = 16f;
    private static final float BARRA_PONTOS_X = 130f;
    private static final float BARRA_TEMPO_X = 300f;
    private static final float PAINEL_X = 560f;
    private static final float PAINEL_LARGURA = 230f;
    private static final float PAINEL_TOPO = 556f;
    private static final int VAGAS_POR_LINHA = 8;
    private static final float RODAPE_Y = 24f;

    private final MissaoMarteGame game;
    private final MapaGeometria geometria;

    public HudRenderer(MissaoMarteGame game, MapaGeometria geometria) {
        this.game = game;
        this.geometria = geometria;
    }

    /**
     * Barra, painel e rodapé. Chamar com o batch fora de {@code begin()}/{@code end()}.
     * Só lê a sessão; mensagens e alerta vêm do controle da tela.
     */
    public void desenhar(GameSession sessao, List<String> mensagens, Optional<String> alerta) {
        game.getBatch().begin();
        desenharBarra(sessao);
        desenharPainel(sessao, mensagens, alerta);
        escrever(TextoHud.RODAPE, MARGEM, RODAPE_Y, TELA_LARGURA - 2 * MARGEM, Align.left, Color.GRAY, 1f);
        game.getBatch().end();
    }

    private void desenharBarra(GameSession sessao) {
        icones(Imagem.VIDA_CHEIA, TextoHud.vidasCheias(sessao), MARGEM, BARRA_ICONE_Y);
        icones(Imagem.VIDA_VAZIA, TextoHud.vidasVazias(sessao),
                MARGEM + TextoHud.vidasCheias(sessao) * ICONE_PASSO, BARRA_ICONE_Y);
        List<String> textos = TextoHud.barra(sessao);
        escrever(textos.get(0), BARRA_PONTOS_X, BARRA_TEXTO_Y, 160f, Align.left, Color.WHITE, 1f);
        escrever(textos.get(1), BARRA_TEMPO_X, BARRA_TEXTO_Y, 160f, Align.left, Color.WHITE, 1f);
    }

    private void desenharPainel(GameSession sessao, List<String> mensagens, Optional<String> alerta) {
        float y = PAINEL_TOPO;
        for (String linha : TextoHud.painel(sessao)) {
            y -= escrever(linha, PAINEL_X, y, PAINEL_LARGURA, Align.left, Color.WHITE, 1f) + 8f;
        }
        // Vagas: ocupadas primeiro, depois as livres, em linhas de até VAGAS_POR_LINHA ícones.
        int ocupadas = TextoHud.vagasOcupadas(sessao);
        int total = ocupadas + TextoHud.vagasLivres(sessao);
        y -= ICONE;
        for (int i = 0; i < total; i++) {
            if (i > 0 && i % VAGAS_POR_LINHA == 0) {
                y -= ICONE_PASSO;
            }
            Imagem imagem = i < ocupadas ? Imagem.VAGA_OCUPADA : Imagem.VAGA_LIVRE;
            game.getBatch().draw(game.getRecursos().quadro(imagem, 0),
                    PAINEL_X + (i % VAGAS_POR_LINHA) * ICONE_PASSO, y, ICONE, ICONE);
        }
        y -= 16f;
        for (String mensagem : mensagens) {
            y -= escrever(mensagem, PAINEL_X, y, PAINEL_LARGURA, Align.left, Color.LIGHT_GRAY, 1f) + 8f;
        }
        if (alerta.isPresent()) {
            escrever(alerta.get(), PAINEL_X, y, PAINEL_LARGURA, Align.left, Color.YELLOW, 1f);
        }
    }

    private void icones(Imagem imagem, int quantidade, float x, float y) {
        for (int i = 0; i < quantidade; i++) {
            game.getBatch().draw(game.getRecursos().quadro(imagem, 0), x + i * ICONE_PASSO, y, ICONE, ICONE);
        }
    }

    /** Caixa centralizada sobre o mapa. Chamar com o batch fora de {@code begin()}/{@code end()}. */
    public void desenharCaixaFinal(ResumoPartida resumo, int total, Optional<String> causa, boolean entrouTop10) {
        desenharCaixaFinal(resumo, total, causa, entrouTop10, Collections.emptyList(), true);
    }

    /** Caixa final com as linhas do envio ao servidor (modo logado). */
    public void desenharCaixaFinal(ResumoPartida resumo, int total, Optional<String> causa, boolean entrouTop10,
                                   List<String> envio, boolean podeContinuar) {
        float x = geometria.origemX() + (geometria.larguraGrade() - CAIXA_LARGURA) / 2f;
        float y = geometria.origemY() + (geometria.alturaGrade() - CAIXA_ALTURA) / 2f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        ShapeRenderer shapes = game.getShapeRenderer();
        shapes.begin(ShapeType.Filled);
        shapes.setColor(COR_CAIXA);
        shapes.rect(x, y, CAIXA_LARGURA, CAIXA_ALTURA);
        shapes.end();

        game.getBatch().begin();
        List<String> linhas = TextoCaixaFinal.linhas(resumo, total, causa, entrouTop10, envio, podeContinuar);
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
            cursor -= escrever(linhas.get(i), x, cursor, CAIXA_LARGURA, Align.center, cor, escala) + 10f;
        }
        game.getBatch().end();
    }

    private float escrever(String texto, float x, float y, float largura, int alinhamento, Color cor, float escala) {
        BitmapFont fonte = game.getFonte();
        fonte.getData().setScale(escala);
        fonte.setColor(cor);
        float altura = fonte.draw(game.getBatch(), texto, x, y, largura, alinhamento, true).height;
        fonte.setColor(Color.WHITE);
        fonte.getData().setScale(1f);
        return altura;
    }
}
