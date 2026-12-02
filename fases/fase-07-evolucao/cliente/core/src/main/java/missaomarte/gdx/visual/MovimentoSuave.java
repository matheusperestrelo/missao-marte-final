package missaomarte.gdx.visual;

import java.util.IdentityHashMap;
import java.util.Map;

import missaomarte.domain.ElementoMapa;

/**
 * Posição desenhada de cada elemento do mapa, por identidade. Não olha o tipo:
 * qualquer elemento cuja posição lógica mudou desliza até ela. Sem libGDX.
 */
public class MovimentoSuave {

    private final Map<ElementoMapa, PosicaoVisual> posicoes = new IdentityHashMap<>();

    /**
     * Elemento novo nasce no lugar; conhecido passa a mirar a posição lógica; ausente é
     * esquecido. Um salto de mais de uma casa (o pirata fugindo) é teletransporte: o
     * elemento reaparece no destino em vez de deslizar pelo mapa.
     */
    public void sincronizar(Iterable<ElementoMapa> elementos) {
        Map<ElementoMapa, PosicaoVisual> atuais = new IdentityHashMap<>();
        for (ElementoMapa elemento : elementos) {
            PosicaoVisual visual = posicoes.get(elemento);
            if (visual == null || visual.saltoAte(elemento.posicao().x(), elemento.posicao().y())) {
                visual = new PosicaoVisual(elemento.posicao().x(), elemento.posicao().y());
            } else {
                visual.mirar(elemento.posicao().x(), elemento.posicao().y());
            }
            atuais.put(elemento, visual);
        }
        posicoes.clear();
        posicoes.putAll(atuais);
    }

    public void avancar(float delta) {
        posicoes.values().forEach(p -> p.avancar(delta));
    }

    /** Posição desenhada do elemento, ou {@code null} se ele não está sendo acompanhado. */
    public PosicaoVisual posicao(ElementoMapa elemento) {
        return posicoes.get(elemento);
    }

    public boolean todosChegaram() {
        return posicoes.values().stream().allMatch(PosicaoVisual::chegou);
    }
}
