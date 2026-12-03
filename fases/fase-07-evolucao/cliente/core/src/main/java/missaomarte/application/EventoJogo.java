package missaomarte.application;

/**
 * Algo que aconteceu no turno.
 * {@code passageiro} só é preenchido no EMBARQUE e no ROUBO (nulo nos demais).
 * {@code valor} é pontos ganhos (EMBARQUE), pontos perdidos (ROUBO), quantidade
 * (ENTREGA) ou vidas restantes (COLISAO e COLISAO_ABSORBIDA); 0 nos demais.
 */
public record EventoJogo(TipoEvento tipo, String passageiro, int valor) {
}
