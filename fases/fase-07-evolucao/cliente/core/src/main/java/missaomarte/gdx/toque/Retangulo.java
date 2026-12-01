package missaomarte.gdx.toque;

/** Retângulo em coordenadas de mundo (y para cima); (x, y) é o canto inferior esquerdo. Sem libGDX. */
public record Retangulo(float x, float y, float largura, float altura) {

    /** Verdadeiro se o ponto está dentro (borda esquerda e inferior incluídas). */
    public boolean contem(float px, float py) {
        return px >= x && px < x + largura && py >= y && py < y + altura;
    }

    /** Verdadeiro se os dois retângulos compartilham área; encostar na borda não conta. */
    public boolean intersecta(Retangulo o) {
        return x < o.x + o.largura && o.x < x + largura
                && y < o.y + o.altura && o.y < y + altura;
    }
}
