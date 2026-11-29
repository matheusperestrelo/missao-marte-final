package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ControleMusicaTest {

    private static class TrilhaFalsa implements Trilha {
        final List<String> chamadas = new ArrayList<>();

        @Override
        public void tocar() {
            chamadas.add("tocar");
        }

        @Override
        public void pausar() {
            chamadas.add("pausar");
        }
    }

    private final TrilhaFalsa trilha = new TrilhaFalsa();
    private final ControleMusica musica = new ControleMusica(trilha);

    @Test
    @DisplayName("R4.1 o Menu aberto pela primeira vez começa a música")
    void r4_1_primeiroMenuToca() {
        musica.aoAbrirMenu();
        assertEquals(List.of("tocar"), trilha.chamadas);
    }

    @Test
    @DisplayName("R4.2 voltar ao Menu com a música tocando não a recomeça")
    void r4_2_menuComMusicaTocandoNaoRecomeca() {
        musica.aoAbrirMenu();
        musica.aoAbrirMenu();
        musica.aoAbrirMenu();
        assertEquals(List.of("tocar"), trilha.chamadas);
    }

    @Test
    @DisplayName("R4.3 o fim da partida pausa a música")
    void r4_3_fimDaPartidaPausa() {
        musica.aoAbrirMenu();
        musica.aoTerminarPartida();
        assertEquals(List.of("tocar", "pausar"), trilha.chamadas);
    }

    @Test
    @DisplayName("R4.4 o Menu aberto com a música pausada a retoma")
    void r4_4_menuRetomaDepoisDaPausa() {
        musica.aoAbrirMenu();
        musica.aoTerminarPartida();
        musica.aoAbrirMenu();
        assertEquals(List.of("tocar", "pausar", "tocar"), trilha.chamadas);
    }

    @Test
    @DisplayName("R4.5 abandonar a partida mantém a música: voltar ao Menu não pausa nem recomeça")
    void r4_5_abandonoMantemAMusica() {
        musica.aoAbrirMenu();
        // abandono (Q/Esc): a tela só chama irParaMenu(), que abre o Menu de novo
        musica.aoAbrirMenu();
        assertEquals(List.of("tocar"), trilha.chamadas);
    }
}
