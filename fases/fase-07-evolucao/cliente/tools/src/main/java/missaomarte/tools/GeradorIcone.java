package missaomarte.tools;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * Desenha o ícone do app Android: a nave sobre o fundo escuro do jogo, nas cinco
 * densidades padrão. Determinístico, como as demais imagens.
 */
public final class GeradorIcone {

    /** Densidade e lado em pixels do ícone de cada pasta mipmap. */
    private static final String[] DENSIDADES = {"mdpi", "hdpi", "xhdpi", "xxhdpi", "xxxhdpi"};
    private static final int[] LADOS = {48, 72, 96, 144, 192};

    private GeradorIcone() {
    }

    /** Desenha o ícone quadrado com {@code lado} pixels. */
    public static BufferedImage desenhar(int lado) {
        BufferedImage icone = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = icone.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setColor(new Color(0x0B0F2A));
            g.fill(new Rectangle2D.Double(0, 0, lado, lado));
            Random sorteio = new Random(42);
            g.setColor(new Color(200, 200, 255));
            for (int i = 0; i < 14; i++) {
                double x = sorteio.nextDouble() * lado;
                double y = sorteio.nextDouble() * lado;
                double d = Math.max(1, lado / 64.0);
                g.fill(new Ellipse2D.Double(x, y, d, d));
            }
            // A nave é desenhada em 48x48; ocupa cerca de 70% do ícone, centralizada.
            double escala = lado * 0.7 / 48.0;
            double margem = lado * 0.15;
            g.translate(margem, margem);
            g.scale(escala, escala);
            GeradorImagens.nave(g);
        } finally {
            g.dispose();
        }
        return icone;
    }

    /** Grava {@code mipmap-<densidade>/ic_launcher.png} das cinco densidades em {@code pastaRes}. */
    public static void gravar(Path pastaRes) throws IOException {
        for (int i = 0; i < DENSIDADES.length; i++) {
            Path arquivo = pastaRes.resolve("mipmap-" + DENSIDADES[i]).resolve("ic_launcher.png");
            Files.createDirectories(arquivo.getParent());
            ImageIO.write(desenhar(LADOS[i]), "png", arquivo.toFile());
        }
    }
}
