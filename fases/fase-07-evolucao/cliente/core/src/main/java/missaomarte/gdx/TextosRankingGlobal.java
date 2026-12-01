package missaomarte.gdx;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import missaomarte.application.Dificuldade;
import missaomarte.application.servidor.LinhaRankingGlobal;

/** Textos da tela de Ranking global, sem libGDX. */
public final class TextosRankingGlobal {

    public static final String VAZIO = "Ninguém venceu ainda. Seja o primeiro do ranking global!";

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private TextosRankingGlobal() {
    }

    /** Uma linha por jogador, ou a frase de ranking vazio. */
    public static List<String> linhas(List<LinhaRankingGlobal> ranking, ZoneId fuso) {
        List<String> linhas = new ArrayList<>();
        if (ranking.isEmpty()) {
            linhas.add(VAZIO);
            return linhas;
        }
        for (LinhaRankingGlobal l : ranking) {
            linhas.add(l.posicao() + ". " + l.nome() + " - " + l.pontuacao() + " pts | " + dificuldade(l.dificuldade())
                    + " | Tempo: " + l.duracaoSegundos() + "s | Movimentos: " + l.movimentos()
                    + " | " + data(l.dataHora(), fuso));
        }
        return linhas;
    }

    /** {@code FACIL} vira "Fácil"; um valor desconhecido aparece como veio. */
    public static String dificuldade(String nomeEnum) {
        try {
            return Dificuldade.valueOf(nomeEnum).toString();
        } catch (IllegalArgumentException | NullPointerException e) {
            return String.valueOf(nomeEnum);
        }
    }

    /**
     * Data ISO-8601 em UTC do servidor convertida para o fuso do jogador, como
     * {@code dd/MM/yyyy HH:mm}. Texto ilegível aparece como veio.
     */
    public static String data(String iso, ZoneId fuso) {
        try {
            return FORMATO.format(Instant.parse(iso).atZone(fuso));
        } catch (DateTimeParseException | NullPointerException e) {
            return String.valueOf(iso);
        }
    }
}
