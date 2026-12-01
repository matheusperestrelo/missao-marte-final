package missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MissaoEscudoTest {

    @Test
    @DisplayName("A missão coleta e remove o escudo quando a nave chega à célula")
    void coletaEscudoNaPosicaoDaNave() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        Escudo escudo = new Escudo(new Posicao(1, 0));
        missao.adicionarEscudo(escudo);

        assertFalse(missao.coletarEscudoNaPosicaoDaNave());
        assertTrue(missao.elementos().contains(escudo));

        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());

        assertTrue(missao.coletarEscudoNaPosicaoDaNave());
        assertFalse(missao.coletarEscudoNaPosicaoDaNave());
        assertFalse(missao.elementos().contains(escudo));
    }

    @Test
    @DisplayName("A missão não aceita dois escudos")
    void aceitaApenasUmEscudo() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        missao.adicionarEscudo(new Escudo(new Posicao(1, 0)));

        assertThrows(IllegalStateException.class,
                () -> missao.adicionarEscudo(new Escudo(new Posicao(0, 1))));
    }
}
