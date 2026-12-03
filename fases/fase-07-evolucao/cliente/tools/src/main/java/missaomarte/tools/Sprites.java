package missaomarte.tools;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Random;

/**
 * Sprites das unidades, itens e ícones do HUD, todos no mesmo guia de estilo:
 * <ul>
 *   <li>luz vinda do alto à esquerda: cada volume vai do tom claro (alto/esquerda)
 *       ao escuro (baixo/direita) e ganha um reflexo branco translúcido;</li>
 *   <li>contorno escuro único ({@link #CONTORNO}), 2 px nas unidades e 1,5 px nos
 *       ícones de 24 px, para a silhueta ser lida em qualquer terreno;</li>
 *   <li>sombra elíptica no chão para o que está pousado (pessoas, inimigos, rochas);
 *       o que voa ou gira com a direção (nave, patrulheiro) não tem sombra;</li>
 *   <li>cor por papel: aliados em tons quentes e neutros, inimigos em vermelho e
 *       magenta, perigos neutros em cinza, itens em ciano.</li>
 * </ul>
 * Tudo é determinístico: o único aleatório (faíscas da explosão) usa semente fixa.
 */
final class Sprites {

    static final Color CONTORNO = new Color(0x15121C);

    private static final Color AMARELO_ALERTA = new Color(0xFFD23F);

    private Sprites() {
    }

    // ---------- guia de estilo ----------

    private static Color alfa(Color cor, int alfa) {
        return new Color(cor.getRed(), cor.getGreen(), cor.getBlue(), alfa);
    }

    /** Volume iluminado do alto à esquerda. */
    private static void volume(Graphics2D g, Shape forma, Color claro, Color escuro) {
        Rectangle2D caixa = forma.getBounds2D();
        g.setPaint(new GradientPaint((float) caixa.getMinX(), (float) caixa.getMinY(), claro,
                (float) caixa.getMaxX(), (float) caixa.getMaxY(), escuro));
        g.fill(forma);
    }

    /** Mesmo volume, mas com a luz só na horizontal (cilindros, fuselagem). */
    private static void cilindro(Graphics2D g, Shape forma, Color claro, Color escuro) {
        Rectangle2D caixa = forma.getBounds2D();
        g.setPaint(new GradientPaint((float) caixa.getMinX(), 0, claro, (float) caixa.getMaxX(), 0, escuro));
        g.fill(forma);
    }

    private static void contorno(Graphics2D g, Shape forma, float largura) {
        g.setColor(CONTORNO);
        g.setStroke(new BasicStroke(largura, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(forma);
    }

    private static void reflexo(Graphics2D g, Shape forma, int alfa) {
        g.setColor(new Color(255, 255, 255, alfa));
        g.fill(forma);
    }

    private static void sombra(Graphics2D g, double cx, double cy, double largura, double altura) {
        g.setColor(new Color(0, 0, 0, 72));
        g.fill(new Ellipse2D.Double(cx - largura / 2, cy - altura / 2, largura, altura));
    }

    /** Halo de luz: a cor no centro some até a borda. */
    private static void brilho(Graphics2D g, double cx, double cy, double raio, Color cor, int alfaCentro) {
        g.setPaint(new RadialGradientPaint((float) cx, (float) cy, (float) raio,
                new float[] {0f, 1f}, new Color[] {alfa(cor, alfaCentro), alfa(cor, 0)}));
        g.fill(new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio));
    }

    private static void linha(Graphics2D g, double x1, double y1, double x2, double y2, Color cor, float largura) {
        g.setColor(cor);
        g.setStroke(new BasicStroke(largura, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(x1, y1, x2, y2));
    }

    private static Ellipse2D circulo(double cx, double cy, double raio) {
        return new Ellipse2D.Double(cx - raio, cy - raio, 2 * raio, 2 * raio);
    }

    // ---------- nave e propulsor ----------

    /** Nave de resgate apontando para cima (o jogo gira conforme a direção). */
    static void nave(Graphics2D g) {
        Path2D asaEsquerda = new Path2D.Double();
        asaEsquerda.moveTo(15, 24);
        asaEsquerda.lineTo(5, 36);
        asaEsquerda.lineTo(6, 42);
        asaEsquerda.lineTo(16, 37);
        asaEsquerda.closePath();
        Path2D asaDireita = new Path2D.Double();
        asaDireita.moveTo(33, 24);
        asaDireita.lineTo(43, 36);
        asaDireita.lineTo(42, 42);
        asaDireita.lineTo(32, 37);
        asaDireita.closePath();
        for (Path2D asa : new Path2D[] {asaEsquerda, asaDireita}) {
            volume(g, asa, new Color(0xF0574C), new Color(0x8A1A22));
            contorno(g, asa, 2f);
        }

        Path2D casco = new Path2D.Double();
        casco.moveTo(24, 3);
        casco.curveTo(31, 9, 34, 18, 34, 28);
        casco.lineTo(32.5, 39);
        casco.lineTo(15.5, 39);
        casco.lineTo(14, 28);
        casco.curveTo(14, 18, 17, 9, 24, 3);
        casco.closePath();
        cilindro(g, casco, new Color(0xF4F6FA), new Color(0x7D8799));

        Shape recorte = g.getClip();
        g.clip(casco);
        g.setPaint(new GradientPaint(14, 0, new Color(0xF0574C), 34, 0, new Color(0x9A1E27)));
        g.fill(new Rectangle2D.Double(10, 0, 30, 11));
        g.setColor(new Color(0x4A5163));
        g.fill(new Rectangle2D.Double(10, 30, 30, 2.5));
        reflexo(g, new Rectangle2D.Double(17, 8, 2.5, 26), 110);
        g.setClip(recorte);
        contorno(g, casco, 2f);

        Ellipse2D cabine = new Ellipse2D.Double(19, 13, 10, 12);
        volume(g, cabine, new Color(0x8FE0FF), new Color(0x1B4A9A));
        contorno(g, cabine, 1.5f);
        reflexo(g, new Ellipse2D.Double(21, 15, 3, 4.5), 210);

        RoundRectangle2D bocal = new RoundRectangle2D.Double(18, 38, 12, 4, 2, 2);
        volume(g, bocal, new Color(0x6B7385), new Color(0x2A2F3A));
        contorno(g, bocal, 1.5f);
    }

    /** Chama do motor atrás da nave: dois comprimentos alternados. */
    static void propulsor(Graphics2D g, int quadro) {
        // Nasce atrás do bocal (a nave cobre o topo) e cabe inteira no quadro de 48 px.
        double topo = 39;
        double comprimento = quadro == 0 ? 5 : 8.5;
        brilho(g, 24, 42, 7 + quadro * 2, new Color(0xFF8A1E), 130);
        Path2D externa = new Path2D.Double();
        externa.moveTo(18, topo);
        externa.quadTo(24, topo + comprimento * 2, 30, topo);
        externa.closePath();
        g.setPaint(new GradientPaint(0, (float) topo, new Color(0xFFB02E), 0, (float) (topo + comprimento), new Color(0xE8401C)));
        g.fill(externa);
        Path2D meio = new Path2D.Double();
        meio.moveTo(20.3, topo);
        meio.quadTo(24, topo + comprimento * 1.45, 27.7, topo);
        meio.closePath();
        g.setColor(new Color(0xFFE45C));
        g.fill(meio);
        Path2D nucleo = new Path2D.Double();
        nucleo.moveTo(22.2, topo);
        nucleo.quadTo(24, topo + comprimento * 0.9, 25.8, topo);
        nucleo.closePath();
        g.setColor(new Color(0xFFFBEA));
        g.fill(nucleo);
    }

    // ---------- base ----------

    /** Plataforma de pouso com luzes de pista que correm e farol que alterna. */
    static void base(Graphics2D g, int quadro) {
        Ellipse2D plataforma = new Ellipse2D.Double(3, 23, 42, 21);
        volume(g, plataforma, new Color(0x7A8496), new Color(0x2E3441));
        contorno(g, plataforma, 2f);
        Ellipse2D pista = new Ellipse2D.Double(8, 26.5, 32, 14);
        g.setColor(new Color(0x1E222B));
        g.fill(pista);
        g.setColor(AMARELO_ALERTA);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f,
                new float[] {3.5f, 3.5f}, quadro * 3.5f));
        g.draw(new Ellipse2D.Double(9.5, 28, 29, 11));

        RoundRectangle2D torre = new RoundRectangle2D.Double(18, 18, 12, 15, 4, 4);
        cilindro(g, torre, new Color(0xE9EDF3), new Color(0x7D8799));
        contorno(g, torre, 1.8f);
        Arc2D cupula = new Arc2D.Double(17, 11, 14, 14, 0, 180, Arc2D.CHORD);
        volume(g, cupula, new Color(0x8FE0FF), new Color(0x1B4A9A));
        contorno(g, cupula, 1.8f);
        reflexo(g, new Ellipse2D.Double(20, 13, 3, 3), 200);
        g.setColor(new Color(0x2B6FD6));
        g.fill(new Rectangle2D.Double(21, 24, 6, 5));

        linha(g, 24, 11, 24, 5, CONTORNO, 1.6f);
        Color farol = quadro == 0 ? new Color(0x4BE37A) : new Color(0xFFB53A);
        brilho(g, 24, 4.5, 6, farol, 150);
        g.setColor(farol);
        g.fill(circulo(24, 4.5, 2.2));
    }

    // ---------- inimigos ----------

    /** Alienígena rastejante: carapaça vermelha, olhos acesos e patas que alternam. */
    static void inimigo(Graphics2D g, int quadro) {
        sombra(g, 24, 42, 32, 7);
        double abre = quadro == 0 ? 0 : 3;
        for (int i = 0; i < 3; i++) {
            double y = 22 + i * 6;
            double ponta = (i % 2 == 0 ? abre : 3 - abre);
            linha(g, 14, y, 5, y + 4 + ponta, CONTORNO, 3.4f);
            linha(g, 34, y, 43, y + 4 + (3 - ponta), CONTORNO, 3.4f);
            linha(g, 14, y, 5, y + 4 + ponta, new Color(0x9E1D2C), 1.6f);
            linha(g, 34, y, 43, y + 4 + (3 - ponta), new Color(0x9E1D2C), 1.6f);
        }
        Ellipse2D corpo = new Ellipse2D.Double(10, 10, 28, 28);
        volume(g, corpo, new Color(0xFF6B5E), new Color(0x8A1426));
        Shape recorte = g.getClip();
        g.clip(corpo);
        g.setColor(alfa(new Color(0x7A1020), 110));
        g.setStroke(new BasicStroke(2f));
        g.draw(new Arc2D.Double(6, 20, 36, 24, 20, 140, Arc2D.OPEN));
        g.draw(new Arc2D.Double(6, 26, 36, 24, 25, 130, Arc2D.OPEN));
        g.setClip(recorte);
        contorno(g, corpo, 2f);
        reflexo(g, new Ellipse2D.Double(15, 13, 8, 4), 120);
        for (double x : new double[] {17.5, 30.5}) {
            brilho(g, x, 20, 6, new Color(0xD7FF4A), 120);
            Ellipse2D olho = circulo(x, 20, 3.6);
            g.setColor(new Color(0xE9FF7A));
            g.fill(olho);
            contorno(g, olho, 1.2f);
            g.setColor(CONTORNO);
            g.fill(circulo(x + (quadro == 0 ? -0.6 : 0.6), 20.5, 1.6));
        }
        linha(g, 20, 31, 24, 29, CONTORNO, 1.6f);
        linha(g, 28, 31, 24, 29, CONTORNO, 1.6f);
    }

    /** Drone caçador: casco blindado em losango e olho que pulsa. */
    static void cacador(Graphics2D g, int quadro) {
        sombra(g, 24, 44, 24, 5);
        for (double x : new double[] {2, 38}) {
            RoundRectangle2D motor = new RoundRectangle2D.Double(x, 20, 8, 8, 3, 3);
            volume(g, motor, new Color(0x6B7385), new Color(0x2A2F3A));
            contorno(g, motor, 1.5f);
            brilho(g, x == 2 ? 3 : 45, 24, 4, new Color(0xFF7A2E), quadro == 0 ? 160 : 90);
        }
        Path2D casco = new Path2D.Double();
        casco.moveTo(24, 5);
        casco.lineTo(41, 24);
        casco.lineTo(24, 43);
        casco.lineTo(7, 24);
        casco.closePath();
        volume(g, casco, new Color(0x5A6478), new Color(0x161A24));
        contorno(g, casco, 2f);
        Path2D placa = new Path2D.Double();
        placa.moveTo(24, 11);
        placa.lineTo(35, 24);
        placa.lineTo(24, 37);
        placa.lineTo(13, 24);
        placa.closePath();
        g.setColor(new Color(0x1E222D));
        g.fill(placa);
        g.setColor(new Color(0xE0384A));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(placa);
        reflexo(g, new Rectangle2D.Double(17, 15.5, 6, 1.4), 90);
        double raio = quadro == 0 ? 9 : 12;
        brilho(g, 24, 24, raio, new Color(0xFF2A3A), 200);
        Ellipse2D iris = circulo(24, 24, 4.2);
        volume(g, iris, new Color(0xFF8A8A), new Color(0xB3121F));
        contorno(g, iris, 1.2f);
        g.setColor(new Color(0xFFF1F1));
        g.fill(circulo(22.8, 22.8, 1.4));
    }

    /** Pirata espacial: disco roxo, cúpula com caveira e bandeira tremulando. */
    static void pirata(Graphics2D g, int quadro) {
        sombra(g, 24, 44, 30, 5);
        linha(g, 36, 3, 36, 20, CONTORNO, 1.6f);
        Path2D bandeira = new Path2D.Double();
        bandeira.moveTo(36.5, 3.5);
        if (quadro == 0) {
            bandeira.curveTo(40, 2, 43, 6, 46, 5);
            bandeira.lineTo(46, 12);
            bandeira.curveTo(43, 13, 40, 9, 36.5, 11);
        } else {
            bandeira.curveTo(40, 5, 43, 2, 46, 4);
            bandeira.lineTo(46, 11);
            bandeira.curveTo(43, 9, 40, 12, 36.5, 11);
        }
        bandeira.closePath();
        g.setColor(new Color(0x1B1B22));
        g.fill(bandeira);
        g.setColor(Color.WHITE);
        g.fill(circulo(41, quadro == 0 ? 7.5 : 7, 1.6));

        Arc2D cupula = new Arc2D.Double(13, 10, 22, 22, 0, 180, Arc2D.CHORD);
        volume(g, cupula, new Color(0xB8F4FF), new Color(0x3A8CB8));
        Shape recorte = g.getClip();
        g.clip(cupula);
        g.setColor(new Color(0xF4F1E8));
        g.fill(new Ellipse2D.Double(19.5, 13.5, 9, 8));
        g.fill(new Rectangle2D.Double(21.5, 19.5, 5, 3));
        g.setColor(CONTORNO);
        g.fill(circulo(22, 17.5, 1.4));
        g.fill(circulo(26, 17.5, 1.4));
        g.setClip(recorte);
        contorno(g, cupula, 1.6f);
        reflexo(g, new Ellipse2D.Double(16, 13, 4, 6), 150);

        Ellipse2D disco = new Ellipse2D.Double(3, 20, 42, 16);
        volume(g, disco, new Color(0xA77BEA), new Color(0x3A1868));
        contorno(g, disco, 2f);
        g.setColor(new Color(0x2A1050));
        g.fill(new Ellipse2D.Double(8, 29, 32, 4));
        for (int i = 0; i < 5; i++) {
            boolean acesa = (i + quadro) % 2 == 0;
            double x = 10 + i * 7;
            if (acesa) {
                brilho(g, x, 26.5, 4, new Color(0x5BFF96), 170);
            }
            g.setColor(acesa ? new Color(0x8CFFB4) : new Color(0x1E6B3A));
            g.fill(circulo(x, 26.5, 1.8));
        }
    }

    /** Patrulheiro: sentinela em seta (aponta para cima; o jogo gira no sentido da ronda). */
    static void patrulheiro(Graphics2D g) {
        Path2D corpo = new Path2D.Double();
        corpo.moveTo(24, 3);
        corpo.lineTo(43, 25);
        corpo.lineTo(33, 25);
        corpo.lineTo(32, 44);
        corpo.lineTo(16, 44);
        corpo.lineTo(15, 25);
        corpo.lineTo(5, 25);
        corpo.closePath();
        volume(g, corpo, new Color(0xFFE27A), new Color(0xC07A0C));
        Shape recorte = g.getClip();
        g.clip(corpo);
        g.clip(new Rectangle2D.Double(0, 31, 48, 17));
        for (int x = -10; x < 48; x += 8) {
            Path2D listra = new Path2D.Double();
            listra.moveTo(x, 48);
            listra.lineTo(x + 4, 48);
            listra.lineTo(x + 14, 31);
            listra.lineTo(x + 10, 31);
            listra.closePath();
            g.setColor(new Color(0x1E1C22));
            g.fill(listra);
        }
        g.setClip(recorte);
        Path2D gume = new Path2D.Double();
        gume.moveTo(24, 6);
        gume.lineTo(12, 20.5);
        gume.lineTo(15, 20.5);
        gume.lineTo(24, 9.5);
        gume.closePath();
        reflexo(g, gume, 140);
        contorno(g, corpo, 2f);
        RoundRectangle2D visor = new RoundRectangle2D.Double(17, 17, 14, 6, 5, 5);
        g.setColor(new Color(0x1E1C22));
        g.fill(visor);
        brilho(g, 24, 20, 7, new Color(0xFF3B30), 170);
        g.setColor(new Color(0xFF6B5E));
        g.fill(new RoundRectangle2D.Double(20, 18.5, 8, 3, 3, 3));
        contorno(g, visor, 1.4f);
    }

    // ---------- perigos e itens ----------

    /** Asteroide: rocha com luz do alto e crateras com borda iluminada embaixo. */
    static void asteroide(Graphics2D g) {
        sombra(g, 25, 43, 32, 6);
        Path2D rocha = new Path2D.Double();
        rocha.moveTo(10, 15);
        rocha.lineTo(19, 7);
        rocha.lineTo(31, 6);
        rocha.lineTo(40, 13);
        rocha.lineTo(43, 25);
        rocha.lineTo(38, 37);
        rocha.lineTo(26, 41);
        rocha.lineTo(14, 39);
        rocha.lineTo(6, 29);
        rocha.closePath();
        volume(g, rocha, new Color(0xAEB3BC), new Color(0x464A53));
        Shape recorte = g.getClip();
        g.clip(rocha);
        g.setColor(new Color(0, 0, 0, 55));
        g.fill(new Ellipse2D.Double(20, 22, 40, 30));
        // Crateras espalhadas (sem simetria, para não lembrar um rosto); a borda
        // iluminada fica embaixo à direita, do lado oposto à luz.
        for (double[] c : new double[][] {{25, 10, 10}, {10, 21, 6}, {29, 29, 5}}) {
            Ellipse2D cratera = new Ellipse2D.Double(c[0], c[1], c[2], c[2] * 0.85);
            g.setColor(new Color(0x50545D));
            g.fill(cratera);
            g.setColor(new Color(0x2E3138));
            g.fill(new Ellipse2D.Double(c[0] + 0.8, c[1] + 0.6, c[2] * 0.75, c[2] * 0.6));
            g.setColor(new Color(0xD4D8DE));
            g.setStroke(new BasicStroke(1.1f));
            g.draw(new Arc2D.Double(c[0], c[1], c[2], c[2] * 0.85, 280, 80, Arc2D.OPEN));
        }
        reflexo(g, new Ellipse2D.Double(12, 10, 10, 5), 70);
        g.setClip(recorte);
        contorno(g, rocha, 2f);
    }

    /** Sinal de "elemento desconhecido": caixa magenta com X, no mesmo estilo. */
    static void generica(Graphics2D g) {
        RoundRectangle2D caixa = new RoundRectangle2D.Double(8, 8, 32, 32, 9, 9);
        volume(g, caixa, new Color(0xD27BE6), new Color(0x6E2A86));
        contorno(g, caixa, 2f);
        linha(g, 18, 18, 30, 30, Color.WHITE, 3.2f);
        linha(g, 30, 18, 18, 30, Color.WHITE, 3.2f);
    }

    // ---------- passageiros ----------

    private enum Papel { PROFESSOR, ENGENHEIRO, ASTRONAUTA }

    static void professor(Graphics2D g) {
        pessoa(g, Papel.PROFESSOR, new Color(0x9C72E8), new Color(0x4B2A8C));
    }

    static void engenheiro(Graphics2D g) {
        pessoa(g, Papel.ENGENHEIRO, new Color(0xFFA040), new Color(0xB45410));
    }

    static void astronauta(Graphics2D g) {
        pessoa(g, Papel.ASTRONAUTA, new Color(0xFFFFFF), new Color(0x9AA6BA));
    }

    /** Tripulante em traje de pressão: mesmo corpo, acessório que identifica o papel. */
    private static void pessoa(Graphics2D g, Papel papel, Color trajeClaro, Color trajeEscuro) {
        sombra(g, 24, 44, 22, 5);
        for (double x : new double[] {18, 25}) {
            RoundRectangle2D perna = new RoundRectangle2D.Double(x, 33, 5, 9, 3, 3);
            volume(g, perna, trajeClaro.darker(), trajeEscuro.darker());
            contorno(g, perna, 1.6f);
        }
        RoundRectangle2D mochila = new RoundRectangle2D.Double(13, 22, 22, 13, 5, 5);
        volume(g, mochila, new Color(0x8A93A6), new Color(0x3C4250));
        contorno(g, mochila, 1.6f);
        RoundRectangle2D tronco = new RoundRectangle2D.Double(15, 21, 18, 16, 8, 8);
        volume(g, tronco, trajeClaro, trajeEscuro);
        contorno(g, tronco, 2f);

        switch (papel) {
            case PROFESSOR -> {
                RoundRectangle2D livro = new RoundRectangle2D.Double(28, 27, 8, 9, 2, 2);
                volume(g, livro, new Color(0x5FA8FF), new Color(0x1F4C9E));
                contorno(g, livro, 1.4f);
                linha(g, 30, 30, 34, 30, new Color(0xEAF2FF), 1f);
            }
            case ENGENHEIRO -> {
                g.setColor(new Color(0xF4F7C8));
                g.fill(new Rectangle2D.Double(15.5, 27, 17, 2.4));
                linha(g, 31, 26, 37, 34, CONTORNO, 3.2f);
                linha(g, 31, 26, 37, 34, new Color(0xB7BEC9), 1.6f);
            }
            case ASTRONAUTA -> {
                RoundRectangle2D painel = new RoundRectangle2D.Double(20, 25, 8, 6, 2, 2);
                volume(g, painel, new Color(0x5FA8FF), new Color(0x1F4C9E));
                contorno(g, painel, 1.2f);
                g.setColor(new Color(0xFF4B4B));
                g.fill(circulo(22, 28, 0.9));
                g.setColor(new Color(0x4BE37A));
                g.fill(circulo(25.5, 28, 0.9));
            }
            default -> {
            }
        }

        Ellipse2D cabeca = new Ellipse2D.Double(16, 5, 16, 16);
        if (papel == Papel.ASTRONAUTA) {
            volume(g, cabeca, new Color(0xFFFFFF), new Color(0xA9B4C6));
            contorno(g, cabeca, 2f);
            Ellipse2D visor = new Ellipse2D.Double(18.5, 8.5, 11, 9);
            volume(g, visor, new Color(0xFFE08A), new Color(0xB4740E));
            contorno(g, visor, 1.2f);
            reflexo(g, new Ellipse2D.Double(20, 9.5, 3.5, 3), 220);
            return;
        }
        volume(g, cabeca, new Color(0xFBD7B5), new Color(0xD39A6E));
        contorno(g, cabeca, 2f);
        g.setColor(CONTORNO);
        g.fill(circulo(21.5, 13.5, 1.1));
        g.fill(circulo(26.5, 13.5, 1.1));
        linha(g, 22.5, 17.5, 25.5, 17.5, new Color(0x8A4E3A), 1.2f);
        if (papel == Papel.PROFESSOR) {
            g.setColor(new Color(0xD9DCE3));
            g.fill(new Arc2D.Double(15.5, 4, 17, 10, 0, 180, Arc2D.CHORD));
            contorno(g, new Arc2D.Double(15.5, 4, 17, 10, 0, 180, Arc2D.OPEN), 1.4f);
            g.setColor(CONTORNO);
            g.setStroke(new BasicStroke(1.2f));
            g.draw(circulo(21.5, 13.5, 2.6));
            g.draw(circulo(26.5, 13.5, 2.6));
            g.draw(new Line2D.Double(24.1, 13.5, 23.9, 13.5));
        } else {
            Arc2D capacete = new Arc2D.Double(14.5, 2.5, 19, 14, 0, 180, Arc2D.CHORD);
            volume(g, capacete, new Color(0xFFE45C), new Color(0xC99700));
            contorno(g, capacete, 1.6f);
            RoundRectangle2D aba = new RoundRectangle2D.Double(13, 8.5, 22, 2.6, 2, 2);
            volume(g, aba, new Color(0xFFE45C), new Color(0xC99700));
            contorno(g, aba, 1.4f);
        }
        reflexo(g, new Ellipse2D.Double(19, 7.5, 4, 3), 140);
    }

    // ---------- efeitos ----------

    /** Explosão em 4 quadros: clarão, bola de fogo, fogo com fumaça e fumaça se desfazendo. */
    static void explosao(Graphics2D g, int quadro) {
        double[] raiosFogo = {9, 15, 18, 12};
        double[] raiosFumaca = {0, 12, 19, 22};
        int[] alfaFumaca = {0, 90, 150, 120};
        if (raiosFumaca[quadro] > 0) {
            Random puffs = new Random(31);
            for (int i = 0; i < 7; i++) {
                double angulo = i * Math.PI * 2 / 7 + puffs.nextDouble() * 0.4;
                double r = raiosFumaca[quadro] * 0.62;
                double cx = 24 + Math.cos(angulo) * r;
                double cy = 24 + Math.sin(angulo) * r;
                g.setColor(alfa(new Color(0x4A4A55), alfaFumaca[quadro]));
                g.fill(circulo(cx, cy, raiosFumaca[quadro] * 0.42));
            }
        }
        double r = raiosFogo[quadro];
        int alfaFogo = quadro == 3 ? 150 : 255;
        g.setPaint(new RadialGradientPaint(24f, 24f, (float) r, new float[] {0f, 0.35f, 0.7f, 1f},
                new Color[] {alfa(new Color(0xFFFBEA), alfaFogo), alfa(new Color(0xFFE45C), alfaFogo),
                    alfa(new Color(0xFF8A1E), alfaFogo), alfa(new Color(0xD9261C), 0)}));
        g.fill(circulo(24, 24, r));
        if (quadro < 3) {
            Random faiscas = new Random(7);
            for (int i = 0; i < 8; i++) {
                double angulo = i * Math.PI / 4 + faiscas.nextDouble() * 0.5;
                double inicio = r * 0.7;
                double fim = Math.min(21, r + 3 + quadro * 2);
                linha(g, 24 + Math.cos(angulo) * inicio, 24 + Math.sin(angulo) * inicio,
                        24 + Math.cos(angulo) * fim, 24 + Math.sin(angulo) * fim, new Color(0xFFE45C), 1.4f);
            }
        }
    }

    // ---------- HUD (24 px) ----------

    /** Coração das vidas: cheio com volume e brilho; vazio só com contorno. */
    static void coracao(Graphics2D g, boolean cheio) {
        Path2D coracao = new Path2D.Double();
        coracao.moveTo(12, 21.5);
        coracao.curveTo(1, 13, 2, 3, 7.5, 3);
        coracao.curveTo(10, 3, 11.5, 5, 12, 6.5);
        coracao.curveTo(12.5, 5, 14, 3, 16.5, 3);
        coracao.curveTo(22, 3, 23, 13, 12, 21.5);
        coracao.closePath();
        if (cheio) {
            volume(g, coracao, new Color(0xFF7A7A), new Color(0xA8122C));
            reflexo(g, new Ellipse2D.Double(5.5, 5.5, 4.5, 3), 200);
            contorno(g, coracao, 1.5f);
        } else {
            g.setColor(new Color(42, 47, 58, 140));
            g.fill(coracao);
            g.setColor(new Color(0x8A93A6));
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(coracao);
        }
    }

    /** Vaga a bordo: ocupada mostra um tripulante; livre é um encaixe tracejado. */
    static void vaga(Graphics2D g, boolean ocupada) {
        Ellipse2D encaixe = new Ellipse2D.Double(2.5, 2.5, 19, 19);
        if (ocupada) {
            volume(g, encaixe, new Color(0x6BE08A), new Color(0x1E7F43));
            Shape recorte = g.getClip();
            g.clip(encaixe);
            g.setColor(new Color(0xF4FFF6));
            g.fill(circulo(12, 9.5, 3.4));
            g.fill(new Ellipse2D.Double(5.5, 14, 13, 10));
            g.setClip(recorte);
            contorno(g, encaixe, 1.5f);
            reflexo(g, new Ellipse2D.Double(6, 5, 4, 2.5), 160);
        } else {
            g.setColor(new Color(42, 47, 58, 120));
            g.fill(encaixe);
            g.setColor(new Color(0x8A93A6));
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f,
                    new float[] {3f, 2.6f}, 0f));
            g.draw(encaixe);
        }
    }
}
