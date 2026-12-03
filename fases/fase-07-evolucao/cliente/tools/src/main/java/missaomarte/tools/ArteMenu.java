package missaomarte.tools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.LinearGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.util.Random;

/**
 * Arte da tela inicial: o logotipo "MISSÃO MARTE" e o fundo cinematográfico.
 * O logotipo é desenhado com formas geométricas (sem fonte do sistema), para sair
 * igual em qualquer máquina, como o resto dos assets gerados.
 */
final class ArteMenu {

    static final int TITULO_LARGURA = 600;
    static final int TITULO_ALTURA = 120;

    private static final double ALTURA = 56;
    private static final double LARGURA = 40;
    private static final double TRACO = 10;
    private static final double CHANFRO = 7;
    private static final double ESPACO = 8;
    private static final double ESPACO_PALAVRA = 26;
    private static final double INCLINACAO = -0.16;

    private ArteMenu() {
    }

    // ---------- logotipo ----------

    private static Area retangulo(double x, double y, double largura, double altura) {
        return new Area(new Rectangle2D.Double(x, y, largura, altura));
    }

    private static Area poligono(double... pontos) {
        Path2D caminho = new Path2D.Double();
        caminho.moveTo(pontos[0], pontos[1]);
        for (int i = 2; i < pontos.length; i += 2) {
            caminho.lineTo(pontos[i], pontos[i + 1]);
        }
        caminho.closePath();
        return new Area(caminho);
    }

    /** Cantos cortados a 45 graus: o acabamento "militar" das letras. */
    private static Area chanfrar(Area letra, double largura) {
        Area molde = poligono(CHANFRO, 0, largura - CHANFRO, 0, largura, CHANFRO, largura, ALTURA - CHANFRO,
                largura - CHANFRO, ALTURA, CHANFRO, ALTURA, 0, ALTURA - CHANFRO, 0, CHANFRO);
        letra.intersect(molde);
        return letra;
    }

    private static double largura(char letra) {
        return letra == 'I' ? TRACO : LARGURA;
    }

    /** Uma letra do logotipo na caixa 40 x 56 (o I tem 10 de largura). */
    private static Area letra(char c) {
        double t = TRACO;
        double l = LARGURA;
        Area a = new Area();
        switch (c) {
            case 'M' -> {
                a.add(retangulo(0, 0, t, ALTURA));
                a.add(retangulo(l - t, 0, t, ALTURA));
                a.add(poligono(t, 0, l / 2, 20, l - t, 0, l - t, 13, l / 2, 33, t, 13));
            }
            case 'I' -> a.add(retangulo(0, 0, t, ALTURA));
            case 'S' -> {
                a.add(retangulo(0, 0, l, t));
                a.add(retangulo(0, 0, t, 28));
                a.add(retangulo(0, 23, l, t));
                a.add(retangulo(l - t, 23, t, ALTURA - 23));
                a.add(retangulo(0, ALTURA - t, l, t));
            }
            case 'A' -> {
                a.add(retangulo(0, 0, t, ALTURA));
                a.add(retangulo(l - t, 0, t, ALTURA));
                a.add(retangulo(0, 0, l, t));
                a.add(retangulo(0, 26, l, t));
            }
            case 'O' -> {
                a.add(retangulo(0, 0, l, ALTURA));
                a.subtract(retangulo(t, t, l - 2 * t, ALTURA - 2 * t));
            }
            case 'R' -> {
                a.add(retangulo(0, 0, t, ALTURA));
                a.add(retangulo(0, 0, l, t));
                a.add(retangulo(l - t, 0, t, 32));
                a.add(retangulo(0, 24, l, t));
                a.add(poligono(14, 32, 26, 32, l, 49, l, ALTURA, 29, ALTURA));
            }
            case 'T' -> {
                a.add(retangulo(0, 0, l, t));
                a.add(retangulo((l - t) / 2, 0, t, ALTURA));
            }
            case 'E' -> {
                a.add(retangulo(0, 0, t, ALTURA));
                a.add(retangulo(0, 0, l, t));
                a.add(retangulo(0, 23, l - 8, t));
                a.add(retangulo(0, ALTURA - t, l, t));
            }
            default -> {
            }
        }
        return chanfrar(a, largura(c));
    }

    /** Til em degrau sobre o A (fica acima da caixa da letra). */
    private static Area til() {
        return poligono(4, -6, 16, -14, 24, -9, 34, -15, 36, -10, 24, -3, 16, -8, 6, -1);
    }

    /** Contorno completo do texto, já inclinado, com o topo das letras em y = 0. */
    static Area formaDoTitulo() {
        String texto = "MISSAO MARTE";
        Area titulo = new Area();
        double x = 0;
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == ' ') {
                x += ESPACO_PALAVRA - ESPACO;
                continue;
            }
            Area letra = letra(c);
            if (i == 4) {
                letra.add(til());
            }
            letra.transform(AffineTransform.getTranslateInstance(x, 0));
            titulo.add(letra);
            x += largura(c) + ESPACO;
        }
        titulo.transform(new AffineTransform(1, 0, INCLINACAO, 1, -INCLINACAO * ALTURA, 0));
        return titulo;
    }

    /** Logotipo metálico com contorno escuro, brilho laranja e filete de destaque. */
    static void titulo(Graphics2D g) {
        Area forma = formaDoTitulo();
        double largura = forma.getBounds2D().getWidth();
        double dx = (TITULO_LARGURA - largura) / 2 - forma.getBounds2D().getMinX();
        double topo = 28;
        forma.transform(AffineTransform.getTranslateInstance(dx, topo));

        for (int i = 6; i >= 1; i--) {
            g.setColor(new Color(255, 120, 30, 10 + (6 - i) * 4));
            g.setStroke(new BasicStroke(i * 3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(forma);
        }
        g.setColor(new Color(0x0B0D14));
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(forma);
        g.setPaint(new LinearGradientPaint(0f, (float) topo, 0f, (float) (topo + ALTURA),
                new float[] {0f, 0.45f, 0.55f, 1f},
                new Color[] {new Color(0xFFFFFF), new Color(0xD5DCE8), new Color(0x8D99AE), new Color(0xB9C3D3)}));
        g.fill(forma);
        Shape recorte = g.getClip();
        g.clip(forma);
        g.setColor(new Color(255, 255, 255, 150));
        g.fill(new Rectangle2D.Double(0, topo + 2, TITULO_LARGURA, 3));
        g.setColor(new Color(0xFF7A1E));
        g.fill(new Rectangle2D.Double(0, topo + ALTURA * 0.5 - 1, TITULO_LARGURA, 2));
        g.setClip(recorte);

        double y = topo + ALTURA + 14;
        double inicio = (TITULO_LARGURA - largura) / 2 + 30;
        double fim = (TITULO_LARGURA + largura) / 2 - 30;
        g.setPaint(new GradientPaint((float) inicio, 0, new Color(255, 122, 30, 0),
                TITULO_LARGURA / 2f, 0, new Color(0xFF7A1E)));
        g.fill(new Rectangle2D.Double(inicio, y, TITULO_LARGURA / 2.0 - inicio, 3));
        g.setPaint(new GradientPaint(TITULO_LARGURA / 2f, 0, new Color(0xFF7A1E),
                (float) fim, 0, new Color(255, 122, 30, 0)));
        g.fill(new Rectangle2D.Double(TITULO_LARGURA / 2.0, y, fim - TITULO_LARGURA / 2.0, 3));
        Path2D losango = new Path2D.Double();
        losango.moveTo(TITULO_LARGURA / 2.0, y - 5);
        losango.lineTo(TITULO_LARGURA / 2.0 + 6, y + 1.5);
        losango.lineTo(TITULO_LARGURA / 2.0, y + 8);
        losango.lineTo(TITULO_LARGURA / 2.0 - 6, y + 1.5);
        losango.closePath();
        g.setColor(new Color(0xFFB45C));
        g.fill(losango);
    }

    // ---------- fundo ----------

    /** Espaço profundo: nebulosa, planeta vermelho com atmosfera, lua e uma frota ao longe. */
    static void fundo(Graphics2D g) {
        g.setPaint(new GradientPaint(0, 0, new Color(0x05060F), 800, 600, new Color(0x0D0B1E)));
        g.fill(new Rectangle2D.Double(0, 0, 800, 600));
        nebulosa(g, 170, 160, 300, new Color(0x5A2A8C), 70);
        nebulosa(g, 330, 90, 220, new Color(0x1F5FA8), 55);
        nebulosa(g, 620, 520, 260, new Color(0xA8401F), 45);

        Random estrelas = new Random(77);
        for (int i = 0; i < 260; i++) {
            int brilho = 120 + estrelas.nextInt(136);
            double tamanho = estrelas.nextDouble() < 0.08 ? 2.2 : 1.1;
            g.setColor(new Color(brilho, brilho, Math.min(255, brilho + 25)));
            g.fill(new Ellipse2D.Double(estrelas.nextInt(800), estrelas.nextInt(600), tamanho, tamanho));
        }

        planeta(g, 640, 470, 250);
        lua(g, 452, 262, 24);
        AffineTransform original = g.getTransform();
        g.translate(10, 78);
        naveMae(g);
        g.setTransform(original);
        esquadrao(g);

        // Vinheta: escurece as bordas e a faixa do menu, à esquerda, para o texto ler bem.
        g.setPaint(new GradientPaint(0, 0, new Color(0, 0, 0, 170), 420, 0, new Color(0, 0, 0, 0)));
        g.fill(new Rectangle2D.Double(0, 0, 420, 600));
        g.setPaint(new GradientPaint(0, 520, new Color(0, 0, 0, 0), 0, 600, new Color(0, 0, 0, 160)));
        g.fill(new Rectangle2D.Double(0, 520, 800, 80));
    }

    private static void nebulosa(Graphics2D g, double cx, double cy, double raio, Color cor, int alfa) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) raio, new float[] {0f, 1f},
                new Color[] {new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), alfa),
                    new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), 0)}));
        g.fill(new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio));
    }

    private static void planeta(Graphics2D g, double cx, double cy, double raio) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) (raio * 1.18), new float[] {0.82f, 1f},
                new Color[] {new Color(255, 120, 60, 90), new Color(255, 120, 60, 0)}));
        g.fill(new Ellipse2D.Double(cx - raio * 1.18, cy - raio * 1.18, raio * 2.36, raio * 2.36));
        Ellipse2D disco = new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio);
        g.setPaint(new RadialGradientPaint((float) (cx - raio * 0.45), (float) (cy - raio * 0.5), (float) (raio * 1.6),
                new float[] {0f, 0.5f, 1f},
                new Color[] {new Color(0xE0774A), new Color(0x8C3A22), new Color(0x1E0C0A)}));
        g.fill(disco);
        Shape recorte = g.getClip();
        g.clip(disco);
        Random faixas = new Random(3);
        // Poeira suave, sem faixas marcadas (Marte não tem as bandas de um gigante gasoso).
        for (int i = 0; i < 6; i++) {
            double y = cy - raio + faixas.nextDouble() * 2 * raio;
            g.setColor(new Color(60, 20, 12, 12 + faixas.nextInt(14)));
            g.fill(new Ellipse2D.Double(cx - raio * 1.1 + faixas.nextInt(60), y, raio * 1.6, 14 + faixas.nextInt(26)));
        }
        g.setColor(new Color(240, 200, 170, 60));
        g.fill(new Ellipse2D.Double(cx - raio * 0.55, cy - raio * 0.98, raio * 0.9, raio * 0.22));
        for (int i = 0; i < 7; i++) {
            double r = 6 + faixas.nextInt(16);
            double x = cx - raio * 0.8 + faixas.nextDouble() * raio;
            double y = cy - raio * 0.8 + faixas.nextDouble() * raio;
            g.setColor(new Color(40, 14, 10, 70));
            g.fill(new Ellipse2D.Double(x, y, r, r * 0.8));
        }
        g.setPaint(new GradientPaint((float) (cx - raio), (float) (cy - raio), new Color(0, 0, 0, 0),
                (float) (cx + raio * 0.6), (float) (cy + raio * 0.6), new Color(0, 0, 0, 200)));
        g.fill(disco);
        g.setClip(recorte);
        g.setColor(new Color(255, 170, 120, 120));
        g.setStroke(new BasicStroke(2.5f));
        g.draw(new java.awt.geom.Arc2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio, 95, 85,
                java.awt.geom.Arc2D.OPEN));
    }

    private static void lua(Graphics2D g, double cx, double cy, double raio) {
        Ellipse2D disco = new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio);
        g.setPaint(new RadialGradientPaint((float) (cx - raio * 0.4), (float) (cy - raio * 0.4), (float) (raio * 1.7),
                new float[] {0f, 1f}, new Color[] {new Color(0xC9CED6), new Color(0x22252E)}));
        g.fill(disco);
        g.setColor(new Color(0, 0, 0, 50));
        g.fill(new Ellipse2D.Double(cx - 8, cy - 4, 9, 7));
        g.fill(new Ellipse2D.Double(cx + 4, cy + 6, 6, 5));
    }

    /** Silhueta de uma nave-mãe em cunha, com luzes de navegação. */
    private static void naveMae(Graphics2D g) {
        Path2D casco = new Path2D.Double();
        casco.moveTo(520, 120);
        casco.lineTo(760, 92);
        casco.lineTo(782, 104);
        casco.lineTo(770, 128);
        casco.lineTo(700, 140);
        casco.lineTo(560, 134);
        casco.closePath();
        g.setPaint(new GradientPaint(520, 92, new Color(0x3A4252), 780, 140, new Color(0x12151D)));
        g.fill(casco);
        g.setColor(new Color(0x4C5568));
        g.fill(new Rectangle2D.Double(690, 82, 26, 12));
        g.fill(new Rectangle2D.Double(700, 74, 10, 8));
        g.setColor(new Color(0x0A0C12));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(casco);
        g.setColor(new Color(0x7FD3FF));
        for (int i = 0; i < 9; i++) {
            g.fill(new Rectangle2D.Double(580 + i * 20, 122 - i * 1.6, 6, 1.6));
        }
        g.setColor(new Color(0xFF4B4B));
        g.fill(new Ellipse2D.Double(518, 118, 4, 4));
        g.setPaint(new RadialGradientPaint(778f, 106f, 14f, new float[] {0f, 1f},
                new Color[] {new Color(120, 200, 255, 200), new Color(120, 200, 255, 0)}));
        g.fill(new Ellipse2D.Double(764, 92, 28, 28));
    }

    /** Três caças em formação, com rastro de motor. */
    private static void esquadrao(Graphics2D g) {
        double[][] cacas = {{560, 300}, {590, 318}, {530, 322}};
        for (double[] c : cacas) {
            g.setPaint(new GradientPaint((float) (c[0] - 60), 0, new Color(120, 200, 255, 0),
                    (float) c[0], 0, new Color(120, 200, 255, 110)));
            g.fill(new Rectangle2D.Double(c[0] - 60, c[1] - 0.8, 60, 1.6));
            Path2D caca = new Path2D.Double();
            caca.moveTo(c[0] + 14, c[1]);
            caca.lineTo(c[0], c[1] - 5);
            caca.lineTo(c[0] + 3, c[1]);
            caca.lineTo(c[0], c[1] + 5);
            caca.closePath();
            g.setColor(new Color(0x9AA6BA));
            g.fill(caca);
            g.setColor(new Color(0xBFE9FF));
            g.fill(new Ellipse2D.Double(c[0] - 1.5, c[1] - 1.5, 3, 3));
        }
    }
}
