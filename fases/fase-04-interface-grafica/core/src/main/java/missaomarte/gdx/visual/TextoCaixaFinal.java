package missaomarte.gdx.visual;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import missaomarte.application.ResumoPartida;

/** Linhas da caixa final, montadas só a partir do resumo da partida. Sem libGDX. */
public final class TextoCaixaFinal {

    public static final String CONTINUAR = "Pressione Enter para continuar";

    private TextoCaixaFinal() {
    }

    /**
     * Título, causa (só na derrota), resumo, "Top 10" (só se entrou) e o aviso de continuar.
     * O total de passageiros vem de fora porque o {@link ResumoPartida} não o guarda.
     */
    public static List<String> linhas(ResumoPartida resumo, int total, Optional<String> causa,
                                      boolean entrouTop10) {
        List<String> linhas = new ArrayList<>();
        linhas.add(resumo.vitoria() ? "MISSÃO CUMPRIDA" : "GAME OVER");
        if (!resumo.vitoria()) {
            causa.ifPresent(linhas::add);
        }
        linhas.add("Pontos: " + resumo.pontos());
        linhas.add("Tempo: " + tempo(resumo.duracaoSegundos()));
        linhas.add("Movimentos: " + resumo.movimentos());
        linhas.add("Entregues: " + resumo.entregues() + "/" + total);
        if (entrouTop10) {
            linhas.add("Você entrou no Top 10!");
        }
        linhas.add(CONTINUAR);
        return linhas;
    }

    private static String tempo(long segundos) {
        return String.format("%02d:%02d", segundos / 60, segundos % 60);
    }
}
