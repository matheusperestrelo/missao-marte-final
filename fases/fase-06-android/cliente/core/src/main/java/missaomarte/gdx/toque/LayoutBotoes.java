package missaomarte.gdx.toque;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import missaomarte.gdx.MissaoMarteGame;

/**
 * Posição dos botões de toque, em coordenadas de mundo. O jogo ocupa (0, 0, 800, 600) e o
 * mundo se estende igualmente para os dois lados. Com faixa de pelo menos {@link #FAIXA_MINIMA}
 * por lado, as setas ficam em cruz na faixa da esquerda e Embarcar/Abortar na da direita;
 * senão, nos cantos de baixo, sobre a área do jogo. Sem libGDX.
 */
public final class LayoutBotoes {

    /** Largura mínima de cada faixa lateral para tirar os botões de cima do jogo. */
    public static final float FAIXA_MINIMA = 150f;

    private static final float FOLGA = 4f;

    private final Map<BotaoToque, Retangulo> retangulos;

    private LayoutBotoes(Map<BotaoToque, Retangulo> retangulos) {
        this.retangulos = Collections.unmodifiableMap(retangulos);
    }

    /** Calcula o layout para um mundo da largura dada (a altura útil é a do jogo, 600). */
    public static LayoutBotoes calcular(float larguraMundo, float alturaMundo) {
        float faixa = (larguraMundo - MissaoMarteGame.LARGURA) / 2f;
        Map<BotaoToque, Retangulo> r = new EnumMap<>(BotaoToque.class);
        if (faixa >= FAIXA_MINIMA) {
            nasFaixas(r, faixa);
        } else {
            nosCantos(r);
        }
        return new LayoutBotoes(r);
    }

    public Map<BotaoToque, Retangulo> retangulos() {
        return retangulos;
    }

    /** Botão sob o ponto de mundo, ou vazio se o toque caiu fora de todos. */
    public Optional<BotaoToque> botaoEm(float x, float y) {
        for (Map.Entry<BotaoToque, Retangulo> e : retangulos.entrySet()) {
            if (e.getValue().contem(x, y)) {
                return Optional.of(e.getKey());
            }
        }
        return Optional.empty();
    }

    private static void nasFaixas(Map<BotaoToque, Retangulo> r, float faixa) {
        float t = Math.min(64f, (faixa - 20f) / 3f);
        cruz(r, -faixa / 2f - t / 2f, 60f, t);

        float largura = Math.min(160f, faixa - 24f);
        r.put(BotaoToque.EMBARCAR, new Retangulo(
                MissaoMarteGame.LARGURA + (faixa - largura) / 2f, 100f, largura, 80f));
        float larguraAbortar = largura * 0.6f;
        r.put(BotaoToque.ABORTAR, new Retangulo(
                MissaoMarteGame.LARGURA + (faixa - larguraAbortar) / 2f, 200f, larguraAbortar, 44f));
    }

    private static void nosCantos(Map<BotaoToque, Retangulo> r) {
        cruz(r, 12f + 52f + FOLGA, 12f, 52f);
        r.put(BotaoToque.EMBARCAR, new Retangulo(MissaoMarteGame.LARGURA - 12f - 140f, 12f, 140f, 72f));
        r.put(BotaoToque.ABORTAR, new Retangulo(MissaoMarteGame.LARGURA - 12f - 84f, 92f, 84f, 40f));
    }

    /** Setas em cruz; (xCentro, y) é o canto inferior esquerdo da seta de baixo. */
    private static void cruz(Map<BotaoToque, Retangulo> r, float xCentro, float y, float t) {
        float passo = t + FOLGA;
        r.put(BotaoToque.BAIXO, new Retangulo(xCentro, y, t, t));
        r.put(BotaoToque.ESQUERDA, new Retangulo(xCentro - passo, y + passo, t, t));
        r.put(BotaoToque.DIREITA, new Retangulo(xCentro + passo, y + passo, t, t));
        r.put(BotaoToque.CIMA, new Retangulo(xCentro, y + 2 * passo, t, t));
    }
}
