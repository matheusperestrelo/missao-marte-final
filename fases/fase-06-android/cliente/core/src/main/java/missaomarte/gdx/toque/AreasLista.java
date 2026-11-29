package missaomarte.gdx.toque;

import java.util.OptionalInt;

/**
 * Retângulos das linhas de uma lista vertical, em coordenadas de mundo (y para cima). O desenho e
 * o toque do Menu usam as mesmas áreas. Sem libGDX.
 */
public class AreasLista {

    private final float x;
    private final float yTopo;
    private final float largura;
    private final float alturaLinha;
    private final float espacamento;
    private final int quantidade;

    /** {@code yTopo} é a borda de cima da primeira linha; as seguintes descem. */
    public AreasLista(float x, float yTopo, float largura, float alturaLinha, float espacamento, int quantidade) {
        this.x = x;
        this.yTopo = yTopo;
        this.largura = largura;
        this.alturaLinha = alturaLinha;
        this.espacamento = espacamento;
        this.quantidade = quantidade;
    }

    public int quantidade() {
        return quantidade;
    }

    public Retangulo retangulo(int indice) {
        float topo = yTopo - indice * (alturaLinha + espacamento);
        return new Retangulo(x, topo - alturaLinha, largura, alturaLinha);
    }

    /** Índice da linha sob o ponto, ou vazio se ele cair fora de todas. */
    public OptionalInt indiceEm(float px, float py) {
        for (int i = 0; i < quantidade; i++) {
            if (retangulo(i).contem(px, py)) {
                return OptionalInt.of(i);
            }
        }
        return OptionalInt.empty();
    }
}
