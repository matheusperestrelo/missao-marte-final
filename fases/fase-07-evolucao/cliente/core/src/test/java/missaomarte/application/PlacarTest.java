package missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PlacarTest {

    @Test
    @DisplayName("O placar contabiliza pontos e movimentos e consome uma carga uma única vez")
    void registraPontuacaoMovimentosECargaUnica() {
        Placar placar = new Placar(30);

        placar.reduzirPonto();
        placar.adicionarPontos(10);
        placar.registrarMovimento();

        assertEquals(39, placar.getPontos());
        assertEquals(1, placar.getMovimentos());
        assertFalse(placar.isEscudoCarregado());

        placar.carregarEscudo();
        assertTrue(placar.isEscudoCarregado());
        assertTrue(placar.consumirEscudo());
        assertFalse(placar.isEscudoCarregado());
        assertFalse(placar.consumirEscudo());
    }
}
