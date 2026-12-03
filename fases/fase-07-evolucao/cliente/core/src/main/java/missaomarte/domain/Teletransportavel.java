package missaomarte.domain;

/**
 * Elemento que às vezes some e reaparece longe (o pirata fugindo). O contador sobe
 * a cada teletransporte, para o desenho saber que não deve deslizar até o destino.
 */
public interface Teletransportavel {
    int teletransportes();
}
