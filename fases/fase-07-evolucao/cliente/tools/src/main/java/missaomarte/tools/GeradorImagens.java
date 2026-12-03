package missaomarte.tools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import javax.imageio.ImageIO;
import missaomarte.gdx.catalogo.Imagem;

/**
 * Desenha as imagens do catálogo com Java2D. Tudo é determinístico: o único
 * aleatório (estrelas e crateras) usa semente fixa.
 */
public final class GeradorImagens {

    private static final Color FERRUGEM = new Color(0x8C4A2F);
    private static final Color FERRUGEM_ESCURA = new Color(0x6E3A25);
    private static final Color VERMELHO = new Color(0xD63A3A);
    private static final Color AMARELO = new Color(0xF7D547);

    private GeradorImagens() {
    }

    /** Desenha a faixa inteira (todos os quadros lado a lado). */
    public static BufferedImage desenhar(Imagem imagem) {
        BufferedImage faixa = new BufferedImage(
                imagem.quadros() * imagem.larguraQuadro(), imagem.alturaQuadro(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = faixa.createGraphics();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int quadro = 0; quadro < imagem.quadros(); quadro++) {
                Graphics2D gq = (Graphics2D) g.create();
                gq.translate(quadro * imagem.larguraQuadro(), 0);
                desenharQuadro(imagem, quadro, gq);
                gq.dispose();
            }
        } finally {
            g.dispose();
        }
        return faixa;
    }

    public static void gravar(Imagem imagem, Path pasta) throws IOException {
        Path arquivo = pasta.resolve(imagem.caminho());
        Files.createDirectories(arquivo.getParent());
        ImageIO.write(desenhar(imagem), "png", arquivo.toFile());
    }

    private static void desenharQuadro(Imagem imagem, int quadro, Graphics2D g) {
        switch (imagem) {
            case FUNDO -> fundo(g);
            case FUNDO_MENU -> ArteMenu.fundo(g);
            case TITULO -> ArteMenu.titulo(g);
            case TERRENO -> terreno(g);
            case FUNDO_DESERTO -> fundoDeserto(g);
            case FUNDO_GELO -> fundoGelo(g);
            case FUNDO_FORTALEZA -> fundoFortaleza(g);
            case TERRENO_DESERTO -> terrenoDeserto(g);
            case TERRENO_GELO -> terrenoGelo(g);
            case TERRENO_FORTALEZA -> terrenoFortaleza(g);
            case PILAR -> pilar(g);
            case NAVE -> Sprites.nave(g);
            case PROPULSOR -> Sprites.propulsor(g, quadro);
            case BASE -> Sprites.base(g, quadro);
            case INIMIGO -> Sprites.inimigo(g, quadro);
            case ASTEROIDE -> Sprites.asteroide(g);
            case CACADOR -> Sprites.cacador(g, quadro);
            case PATRULHEIRO -> Sprites.patrulheiro(g);
            case PIRATA -> Sprites.pirata(g, quadro);
            case ESCUDO -> escudo(g);
            case PROFESSOR -> Sprites.professor(g);
            case ENGENHEIRO -> Sprites.engenheiro(g);
            case ASTRONAUTA -> Sprites.astronauta(g);
            case GENERICA -> Sprites.generica(g);
            case EXPLOSAO -> Sprites.explosao(g, quadro);
            case VIDA_CHEIA -> Sprites.coracao(g, true);
            case VIDA_VAZIA -> Sprites.coracao(g, false);
            case VAGA_OCUPADA -> Sprites.vaga(g, true);
            case VAGA_LIVRE -> Sprites.vaga(g, false);
        }
    }

    private static void fundo(Graphics2D g) {
        g.setColor(new Color(0x0B0F2A));
        g.fill(new Rectangle2D.Double(0, 0, 800, 600));
        Random sorteio = new Random(42);
        for (int i = 0; i < 160; i++) {
            int x = sorteio.nextInt(800);
            int y = sorteio.nextInt(600);
            int brilho = 140 + sorteio.nextInt(116);
            g.setColor(new Color(brilho, brilho, 255));
            g.fill(new Rectangle2D.Double(x, y, 1 + sorteio.nextInt(2), 1 + sorteio.nextInt(2)));
        }
    }

    private static void terreno(Graphics2D g) {
        g.setColor(FERRUGEM);
        g.fill(new Rectangle2D.Double(0, 0, 48, 48));
        Random sorteio = new Random(7);
        g.setColor(FERRUGEM_ESCURA);
        for (int i = 0; i < 6; i++) {
            double d = 3 + sorteio.nextInt(5);
            g.fill(new Ellipse2D.Double(sorteio.nextInt(40), sorteio.nextInt(40), d, d));
        }
        g.setColor(new Color(0, 0, 0, 50));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Rectangle2D.Double(0.5, 0.5, 47, 47));
    }

    // ---------- Cenários ----------

    private static void estrelas(Graphics2D g, long semente, int quantidade, int alturaMaxima) {
        Random sorteio = new Random(semente);
        for (int i = 0; i < quantidade; i++) {
            int brilho = 150 + sorteio.nextInt(106);
            g.setColor(new Color(brilho, brilho, Math.min(255, brilho + 20)));
            g.fill(new Rectangle2D.Double(sorteio.nextInt(800), sorteio.nextInt(alturaMaxima),
                    1 + sorteio.nextInt(2), 1 + sorteio.nextInt(2)));
        }
    }

    private static void sol(Graphics2D g, double cx, double cy, double raio, Color cor) {
        for (int halo = 4; halo >= 1; halo--) {
            double r = raio + halo * 9;
            g.setColor(new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 22));
            g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        }
        g.setColor(cor);
        g.fill(new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio));
    }

    /** Céu de crepúsculo com dois sóis e dunas escuras. */
    private static void fundoDeserto(Graphics2D g) {
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x140B22), 0, 600, new Color(0x5C2F1D)));
        g.fill(new Rectangle2D.Double(0, 0, 800, 600));
        estrelas(g, 11, 90, 260);
        sol(g, 62, 170, 34, new Color(0xF7B34A));
        sol(g, 30, 238, 17, new Color(0xFFE7A8));
        Path2D longe = new Path2D.Double();
        longe.moveTo(0, 470);
        longe.curveTo(180, 420, 320, 500, 480, 455);
        longe.curveTo(620, 415, 720, 470, 800, 445);
        longe.lineTo(800, 600);
        longe.lineTo(0, 600);
        longe.closePath();
        g.setColor(new Color(0x4A2716));
        g.fill(longe);
        Path2D perto = new Path2D.Double();
        perto.moveTo(0, 540);
        perto.curveTo(150, 500, 300, 570, 470, 530);
        perto.curveTo(620, 495, 730, 545, 800, 520);
        perto.lineTo(800, 600);
        perto.lineTo(0, 600);
        perto.closePath();
        g.setColor(new Color(0x321A10));
        g.fill(perto);
    }

    /** Noite polar com aurora e montanhas de gelo. */
    private static void fundoGelo(Graphics2D g) {
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x050B1A), 0, 600, new Color(0x16314A)));
        g.fill(new Rectangle2D.Double(0, 0, 800, 600));
        estrelas(g, 23, 110, 330);
        for (int faixa = 0; faixa < 3; faixa++) {
            Path2D aurora = new Path2D.Double();
            double base = 110 + faixa * 38;
            aurora.moveTo(0, base);
            aurora.curveTo(200, base - 70, 420, base + 60, 800, base - 30);
            aurora.lineTo(800, base + 22);
            aurora.curveTo(420, base + 92, 200, base - 38, 0, base + 26);
            aurora.closePath();
            g.setColor(faixa == 1 ? new Color(0x4F, 0xE0, 0xB0, 46) : new Color(0x3A, 0xB8, 0xE0, 36));
            g.fill(aurora);
        }
        Path2D montanhas = new Path2D.Double();
        montanhas.moveTo(0, 520);
        double[][] picos = {{70, 430}, {150, 500}, {240, 410}, {340, 495}, {430, 420},
                {520, 505}, {610, 425}, {700, 490}, {800, 440}};
        for (double[] pico : picos) {
            montanhas.lineTo(pico[0], pico[1]);
        }
        montanhas.lineTo(800, 600);
        montanhas.lineTo(0, 600);
        montanhas.closePath();
        g.setColor(new Color(0x1C3A55));
        g.fill(montanhas);
        g.setColor(new Color(0x6F9CC0));
        g.setStroke(new BasicStroke(2f));
        g.draw(montanhas);
        Random neve = new Random(5);
        g.setColor(new Color(255, 255, 255, 150));
        for (int i = 0; i < 70; i++) {
            g.fill(new Ellipse2D.Double(neve.nextInt(800), neve.nextInt(600), 2, 2));
        }
    }

    /** Casco interno de uma estação: placas de metal escuras e luzes de serviço. */
    private static void fundoFortaleza(Graphics2D g) {
        g.setColor(new Color(0x0A0C12));
        g.fill(new Rectangle2D.Double(0, 0, 800, 600));
        g.setStroke(new BasicStroke(2f));
        for (int y = 0; y < 600; y += 60) {
            for (int x = 0; x < 800; x += 80) {
                g.setColor(new Color(0x141922));
                g.fill(new Rectangle2D.Double(x + 3, y + 3, 74, 54));
                g.setColor(new Color(0x232A38));
                g.draw(new Rectangle2D.Double(x + 3, y + 3, 74, 54));
            }
        }
        g.setColor(new Color(0x1E2533));
        g.fill(new Rectangle2D.Double(0, 286, 800, 28));
        Random luzes = new Random(13);
        for (int i = 0; i < 40; i++) {
            g.setColor(luzes.nextBoolean() ? new Color(0xE04848) : new Color(0x48C8E0));
            g.fill(new Ellipse2D.Double(luzes.nextInt(800), luzes.nextInt(600), 3, 3));
        }
        g.setColor(new Color(0x48C8E0));
        for (int x = 10; x < 800; x += 40) {
            g.fill(new Rectangle2D.Double(x, 298, 18, 4));
        }
    }

    private static void terrenoDeserto(Graphics2D g) {
        g.setColor(new Color(0xC79B5E));
        g.fill(new Rectangle2D.Double(0, 0, 48, 48));
        g.setColor(new Color(0xDDB679));
        g.setStroke(new BasicStroke(1.6f));
        for (int i = 0; i < 3; i++) {
            Path2D ondulacao = new Path2D.Double();
            double y = 10 + i * 14;
            ondulacao.moveTo(2, y);
            ondulacao.curveTo(14, y - 5, 30, y + 5, 46, y - 1);
            g.draw(ondulacao);
        }
        Random graos = new Random(17);
        g.setColor(new Color(0xA67C45));
        for (int i = 0; i < 8; i++) {
            g.fill(new Rectangle2D.Double(graos.nextInt(46), graos.nextInt(46), 1.5, 1.5));
        }
        g.setColor(new Color(0, 0, 0, 40));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Rectangle2D.Double(0.5, 0.5, 47, 47));
    }

    private static void terrenoGelo(Graphics2D g) {
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0xC7E8F7), 48, 48, new Color(0x8CC3E0)));
        g.fill(new Rectangle2D.Double(0, 0, 48, 48));
        g.setColor(new Color(255, 255, 255, 170));
        g.setStroke(new BasicStroke(1.2f));
        Path2D rachadura = new Path2D.Double();
        rachadura.moveTo(6, 40);
        rachadura.lineTo(17, 28);
        rachadura.lineTo(15, 19);
        rachadura.lineTo(27, 10);
        rachadura.moveTo(17, 28);
        rachadura.lineTo(30, 32);
        rachadura.lineTo(41, 24);
        g.draw(rachadura);
        g.setColor(new Color(255, 255, 255, 120));
        g.fill(new Rectangle2D.Double(32, 6, 9, 2));
        g.fill(new Rectangle2D.Double(36, 10, 5, 2));
        g.setColor(new Color(0x4F86A8));
        g.setStroke(new BasicStroke(1f));
        g.draw(new Rectangle2D.Double(0.5, 0.5, 47, 47));
    }

    private static void terrenoFortaleza(Graphics2D g) {
        g.setColor(new Color(0x353C49));
        g.fill(new Rectangle2D.Double(0, 0, 48, 48));
        g.setColor(new Color(0x2B313C));
        for (int y = 8; y < 48; y += 8) {
            g.fill(new Rectangle2D.Double(4, y, 40, 2));
        }
        g.setColor(new Color(0x5A6372));
        for (double[] rebite : new double[][] {{3, 3}, {41, 3}, {3, 41}, {41, 41}}) {
            g.fill(new Ellipse2D.Double(rebite[0], rebite[1], 4, 4));
        }
        g.setColor(new Color(0x1C2028));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(new Rectangle2D.Double(0.75, 0.75, 46.5, 46.5));
    }

    /** Pilar de aço da fortaleza: bloco com faixa de alerta. */
    private static void pilar(Graphics2D g) {
        RoundRectangle2D bloco = new RoundRectangle2D.Double(4, 4, 40, 40, 8, 8);
        g.setPaint(new java.awt.GradientPaint(4, 4, new Color(0x8A93A6), 44, 44, new Color(0x4A5163)));
        g.fill(bloco);
        java.awt.Shape recorte = g.getClip();
        g.clip(new Rectangle2D.Double(4, 20, 40, 9));
        for (int x = -8; x < 48; x += 10) {
            Path2D listra = new Path2D.Double();
            listra.moveTo(x, 29);
            listra.lineTo(x + 5, 29);
            listra.lineTo(x + 14, 20);
            listra.lineTo(x + 9, 20);
            listra.closePath();
            g.setColor(AMARELO);
            g.fill(new Rectangle2D.Double(x, 20, 10, 9));
            g.setColor(new Color(0x1E1E1E));
            g.fill(listra);
        }
        g.setClip(recorte);
        g.setColor(new Color(0x2A2F3A));
        g.setStroke(new BasicStroke(2f));
        g.draw(bloco);
        g.setColor(VERMELHO);
        g.fill(new Ellipse2D.Double(21, 9, 6, 6));
    }

    /** Desenha um escudo de energia em 48x48, com fundo transparente. */
    private static void escudo(Graphics2D g) {
        Path2D externo = new Path2D.Double();
        externo.moveTo(24, 4);
        externo.lineTo(40, 11);
        externo.lineTo(38, 27);
        externo.curveTo(36, 35, 30, 40, 24, 44);
        externo.curveTo(18, 40, 12, 35, 10, 27);
        externo.lineTo(8, 11);
        externo.closePath();
        g.setColor(new Color(0x10395E));
        g.fill(externo);
        g.setColor(new Color(0x59E5FF));
        g.setStroke(new BasicStroke(2.4f));
        g.draw(externo);

        Path2D interno = new Path2D.Double();
        interno.moveTo(24, 9);
        interno.lineTo(35, 14);
        interno.lineTo(33, 26);
        interno.curveTo(31, 32, 27, 36, 24, 38);
        interno.curveTo(21, 36, 17, 32, 15, 26);
        interno.lineTo(13, 14);
        interno.closePath();
        g.setColor(new Color(0x177DB1));
        g.fill(interno);
        g.setColor(new Color(0xB9F8FF));
        g.setStroke(new BasicStroke(1.5f));
        g.draw(interno);

        g.setColor(new Color(0xE9FFFF));
        g.fill(new Ellipse2D.Double(20, 15, 8, 8));
        g.setColor(new Color(0x55DFFF));
        g.setStroke(new BasicStroke(2f));
        g.draw(new java.awt.geom.Arc2D.Double(17, 23, 14, 10, 205, 130, java.awt.geom.Arc2D.OPEN));
    }
}
