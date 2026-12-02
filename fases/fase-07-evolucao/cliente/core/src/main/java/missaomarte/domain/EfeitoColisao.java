package missaomarte.domain;

/** O que acontece quando um perigo encontra a nave. */
public enum EfeitoColisao {
    /** A nave perde uma vida (asteroide, inimigo, caçador, patrulheiro). */
    DANO,
    /** O perigo leva um passageiro de bordo de volta ao mapa (pirata). */
    ROUBO
}
