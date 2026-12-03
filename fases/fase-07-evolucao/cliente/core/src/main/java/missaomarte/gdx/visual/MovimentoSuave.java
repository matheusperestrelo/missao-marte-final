package missaomarte.gdx.visual;

import java.util.IdentityHashMap;
import java.util.Map;

import missaomarte.domain.ElementoMapa;
import missaomarte.domain.Teletransportavel;

/**
 * Posição desenhada de cada elemento do mapa, por identidade. Não olha o tipo:
 * qualquer elemento cuja posição lógica mudou desliza até ela. Sem libGDX.
 */
public class MovimentoSuave {

    private final Map<ElementoMapa, PosicaoVisual> posicoes = new IdentityHashMap<>();
    private final Map<ElementoMapa, Integer> teletransportes = new IdentityHashMap<>();

    /**
     * Elemento novo nasce no lugar; conhecido passa a mirar a posição lógica; ausente é
     * esquecido. Um teletransporte (o pirata fugindo) faz o elemento reaparecer no
     * destino em vez de deslizar; andar várias casas de uma vez (gelo, ventania) desliza.
     * O tipo continua sem importar: só o contador de {@link Teletransportavel}.
     */
    public void sincronizar(Iterable<ElementoMapa> elementos) {
        Map<ElementoMapa, PosicaoVisual> atuais = new IdentityHashMap<>();
        Map<ElementoMapa, Integer> contagens = new IdentityHashMap<>();
        for (ElementoMapa elemento : elementos) {
            PosicaoVisual visual = posicoes.get(elemento);
            int saltos = elemento instanceof Teletransportavel t ? t.teletransportes() : 0;
            boolean teletransportou = !teletransportes.getOrDefault(elemento, saltos).equals(saltos);
            contagens.put(elemento, saltos);
            if (visual == null || teletransportou) {
                visual = new PosicaoVisual(elemento.posicao().x(), elemento.posicao().y());
            } else {
                visual.mirar(elemento.posicao().x(), elemento.posicao().y());
            }
            atuais.put(elemento, visual);
        }
        posicoes.clear();
        posicoes.putAll(atuais);
        teletransportes.clear();
        teletransportes.putAll(contagens);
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
