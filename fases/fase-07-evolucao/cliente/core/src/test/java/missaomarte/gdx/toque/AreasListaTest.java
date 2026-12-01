package missaomarte.gdx.toque;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AreasListaTest {

    private final AreasLista areas = new AreasLista(240, 425, 400, 44, 6, 5);

    @Test
    @DisplayName("R6.1 o centro de cada linha devolve o índice dela")
    void r6_1_centroDeCadaLinhaDevolveOIndice() {
        for (int i = 0; i < 5; i++) {
            Retangulo r = areas.retangulo(i);
            assertEquals(OptionalInt.of(i), areas.indiceEm(r.x() + r.largura() / 2, r.y() + r.altura() / 2));
        }
    }

    @Test
    @DisplayName("R6.1 as linhas descem a partir do topo, sem sobreposição")
    void r6_1_linhasDescemSemSobrepor() {
        assertEquals(425f, areas.retangulo(0).y() + areas.retangulo(0).altura());
        for (int i = 0; i < 4; i++) {
            assertFalse(areas.retangulo(i).intersecta(areas.retangulo(i + 1)));
            assertTrue(areas.retangulo(i).y() > areas.retangulo(i + 1).y());
        }
    }

    @Test
    @DisplayName("R6.1 fora das linhas (no espaçamento, nas laterais, abaixo) devolve vazio")
    void r6_1_foraDasLinhasDevolveVazio() {
        Retangulo primeira = areas.retangulo(0);
        assertEquals(OptionalInt.empty(), areas.indiceEm(primeira.x() + 10, primeira.y() - 3)); // espaçamento
        assertEquals(OptionalInt.empty(), areas.indiceEm(primeira.x() - 1, primeira.y() + 10));
        assertEquals(OptionalInt.empty(), areas.indiceEm(primeira.x() + primeira.largura(), primeira.y() + 10));
        assertEquals(OptionalInt.empty(), areas.indiceEm(300, 5));
        assertEquals(OptionalInt.empty(), areas.indiceEm(300, 500));
    }

    @Test
    @DisplayName("R6.1 uma lista de 4 linhas (logado) não tem a quinta área")
    void r6_1_quantidadeMenorTemMenosAreas() {
        AreasLista logado = new AreasLista(240, 425, 400, 44, 6, 4);
        Retangulo quinta = areas.retangulo(4);
        assertEquals(OptionalInt.empty(),
                logado.indiceEm(quinta.x() + quinta.largura() / 2, quinta.y() + quinta.altura() / 2));
    }
}
