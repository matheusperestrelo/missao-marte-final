package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Dificuldade;
import missaomarte.application.ResumoPartida;

class TextoCaixaFinalTest {

    private static ResumoPartida resumo(boolean vitoria) {
        return new ResumoPartida("Ana", Dificuldade.FACIL, 38, 7, 2, 83, vitoria);
    }

    @Test
    @DisplayName("R5.1 vitória: título, resumo e Enter para continuar")
    void r5_1_vitoria() {
        assertEquals(List.of("MISSÃO CUMPRIDA", "Pontos: 38", "Tempo: 01:23", "Movimentos: 7",
                        "Entregues: 2/3", "Pressione Enter para continuar"),
                TextoCaixaFinal.linhas(resumo(true), 3, Optional.empty(), false));
    }

    @Test
    @DisplayName("R5.2 derrota: GAME OVER, causa, resumo e Enter para continuar")
    void r5_2_derrota() {
        assertEquals(List.of("GAME OVER", "Nave destruída", "Pontos: 38", "Tempo: 01:23",
                        "Movimentos: 7", "Entregues: 2/3", "Pressione Enter para continuar"),
                TextoCaixaFinal.linhas(resumo(false), 3, Optional.of("Nave destruída"), false));
    }

    @Test
    @DisplayName("R5.3 o resumo mostra os valores da sessão")
    void r5_3_resumoComValoresDaSessao() {
        ResumoPartida outro = new ResumoPartida("Beto", Dificuldade.DIFICIL, 120, 15, 5, 3600, false);
        List<String> linhas = TextoCaixaFinal.linhas(outro, 6, Optional.of("Pontuação zerada"), false);
        assertEquals(List.of("GAME OVER", "Pontuação zerada", "Pontos: 120", "Tempo: 60:00",
                "Movimentos: 15", "Entregues: 5/6", "Pressione Enter para continuar"), linhas);
    }

    @Test
    @DisplayName("R5.4 entrar no Top 10 acrescenta a linha; sem entrar ela não aparece")
    void r5_4_top10() {
        List<String> com = TextoCaixaFinal.linhas(resumo(true), 3, Optional.empty(), true);
        List<String> sem = TextoCaixaFinal.linhas(resumo(true), 3, Optional.empty(), false);
        assertEquals(List.of("MISSÃO CUMPRIDA", "Pontos: 38", "Tempo: 01:23", "Movimentos: 7",
                "Entregues: 2/3", "Você entrou no Top 10!", "Pressione Enter para continuar"), com);
        assertEquals(com.size() - 1, sem.size());
    }
}
