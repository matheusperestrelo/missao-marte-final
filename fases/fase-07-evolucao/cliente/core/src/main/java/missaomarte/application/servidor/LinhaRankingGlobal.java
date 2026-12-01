package missaomarte.application.servidor;

/**
 * Uma linha do Top 10 global, como o servidor envia. {@code dificuldade} é o
 * nome do enum ({@code FACIL}, {@code MEDIO}, {@code DIFICIL}) e
 * {@code dataHora} é ISO-8601 em UTC.
 */
public record LinhaRankingGlobal(int posicao, String nome, int pontuacao, String dificuldade,
                                 int duracaoSegundos, int movimentos, String dataHora) {
}
