package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Acao;
import missaomarte.domain.Direcao;

class DirecaoVisualTest {

    @Test
    @DisplayName("R1.4 a nave começa virada para cima, a 0 grau")
    void r1_4_comecaParaCima() {
        assertEquals(0f, new DirecaoVisual().graus());
    }

    @Test
    @DisplayName("R1.3 cada movimento gira a nave para a sua direção")
    void r1_3_movimentoGira() {
        DirecaoVisual d = new DirecaoVisual();
        d.registrar(Optional.of(Acao.ESQUERDA));
        assertEquals(90f, d.graus());
        d.registrar(Optional.of(Acao.BAIXO));
        assertEquals(180f, d.graus());
        d.registrar(Optional.of(Acao.DIREITA));
        assertEquals(270f, d.graus());
        d.registrar(Optional.of(Acao.CIMA));
        assertEquals(0f, d.graus());
    }

    @Test
    @DisplayName("R1.4 embarcar, tecla ignorada e sair não mudam a direção")
    void r1_4_outrasAcoesNaoMudam() {
        DirecaoVisual d = new DirecaoVisual();
        d.registrar(Optional.of(Acao.BAIXO));

        d.registrar(Optional.of(Acao.EMBARCAR));
        d.registrar(Optional.empty());
        d.registrar(Optional.of(Acao.SAIR));
        d.registrar(Optional.of(Acao.INVALIDA));

        assertEquals(180f, d.graus());
    }

    @Test
    @DisplayName("A rotação de uma direção qualquer serve para o patrulheiro")
    void grausDeUmaDirecao() {
        assertEquals(0f, DirecaoVisual.graus(Direcao.CIMA));
        assertEquals(90f, DirecaoVisual.graus(Direcao.ESQUERDA));
        assertEquals(180f, DirecaoVisual.graus(Direcao.BAIXO));
        assertEquals(270f, DirecaoVisual.graus(Direcao.DIREITA));
    }
}
