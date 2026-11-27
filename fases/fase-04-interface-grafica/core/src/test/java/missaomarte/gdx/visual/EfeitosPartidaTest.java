package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.EventoJogo;
import missaomarte.application.ResultadoTurno;
import missaomarte.application.TipoEvento;
import missaomarte.domain.Posicao;
import missaomarte.gdx.catalogo.Som;

class EfeitosPartidaTest {

    private static final Posicao CELULA = new Posicao(1, 1);

    private static ReacaoTurno reacao(Posicao nave, TipoEvento... tipos) {
        List<EventoJogo> eventos = Arrays.stream(tipos).map(t -> new EventoJogo(t, null, 0)).toList();
        return ReacaoTurno.de(new ResultadoTurno(eventos, false), nave);
    }

    @Test
    @DisplayName("R3.3 a explosão começa no quadro 0 na célula da colisão e passa por 4 quadros de 0,08 s")
    void r3_3_explosaoTemQuatroQuadros() {
        EfeitosPartida efeitos = new EfeitosPartida();
        assertEquals(Optional.empty(), efeitos.explosao());

        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO));
        assertEquals(Optional.of(CELULA), efeitos.explosao());
        assertEquals(0, efeitos.quadroExplosao());

        efeitos.avancar(0.09f);
        assertEquals(1, efeitos.quadroExplosao());
        efeitos.avancar(0.08f);
        assertEquals(2, efeitos.quadroExplosao());
        efeitos.avancar(0.08f);
        assertEquals(3, efeitos.quadroExplosao());
        assertTrue(efeitos.explosao().isPresent());
    }

    @Test
    @DisplayName("R3.3 a explosão toca uma vez: some depois do quarto quadro")
    void r3_3_explosaoTocaUmaVez() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO));
        efeitos.avancar(0.33f);
        assertEquals(Optional.empty(), efeitos.explosao());
        efeitos.avancar(5f);
        assertEquals(Optional.empty(), efeitos.explosao());
    }

    @Test
    @DisplayName("R3.3 a nave segue visível durante a explosão de uma colisão comum")
    void r3_3_naveVisivelNaColisaoComum() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO));
        assertTrue(efeitos.naveVisivel());
        efeitos.avancar(1f);
        assertTrue(efeitos.naveVisivel());
    }

    @Test
    @DisplayName("R3.4 na destruição a nave só some ao fim da explosão")
    void r3_4_naveSomeAoFimDaExplosao() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO, TipoEvento.DERROTA_NAVE_DESTRUIDA));
        assertTrue(efeitos.naveVisivel());
        efeitos.avancar(0.2f);
        assertTrue(efeitos.naveVisivel());
        efeitos.avancar(0.2f);
        assertFalse(efeitos.naveVisivel());
        efeitos.avancar(1f);
        assertFalse(efeitos.naveVisivel());
    }

    @Test
    @DisplayName("R3.5 a explosão fica na célula da colisão mesmo que a nave saia dela")
    void r3_5_explosaoFicaNaCelula() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO));
        efeitos.avancar(0.1f);
        efeitos.receber(reacao(new Posicao(2, 1), TipoEvento.MOVIMENTO));
        assertEquals(Optional.of(CELULA), efeitos.explosao());
        assertEquals(1, efeitos.quadroExplosao());
    }

    @Test
    @DisplayName("R3.6 reação sem colisão não cria explosão")
    void r3_6_semColisaoSemExplosao() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.MOVIMENTO));
        assertEquals(Optional.empty(), efeitos.explosao());
        assertTrue(efeitos.naveVisivel());
    }

    @Test
    @DisplayName("R5.5 a caixa só aparece com a partida terminada, o movimento chegado e sem explosão")
    void r5_5_caixaEsperaMovimentoEExplosao() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO, TipoEvento.DERROTA_NAVE_DESTRUIDA));

        assertFalse(efeitos.caixaVisivel(true, true), "explosão ainda tocando");
        efeitos.avancar(0.4f);
        assertFalse(efeitos.caixaVisivel(true, false), "posição desenhada ainda não chegou");
        assertFalse(efeitos.caixaVisivel(false, true), "partida não terminou");
        assertTrue(efeitos.caixaVisivel(true, true));
    }

    @Test
    @DisplayName("R5.6 Enter só vale com a caixa visível: falso antes do fim, na explosão e com o movimento por chegar")
    void r5_6_enterSoComCaixaVisivel() {
        EfeitosPartida efeitos = new EfeitosPartida();
        assertFalse(efeitos.caixaVisivel(false, true), "antes do fim");
        efeitos.receber(reacao(CELULA, TipoEvento.COLISAO, TipoEvento.DERROTA_NAVE_DESTRUIDA));
        assertFalse(efeitos.caixaVisivel(true, true), "explosão tocando");
        efeitos.avancar(0.4f);
        assertFalse(efeitos.caixaVisivel(true, false), "movimento por chegar");
        assertTrue(efeitos.caixaVisivel(true, true), "caixa visível");
    }

    @Test
    @DisplayName("R5.5 sem explosão, a caixa aparece assim que o movimento chega")
    void r5_5_caixaSemExplosao() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.MOVIMENTO, TipoEvento.VITORIA));
        assertFalse(efeitos.caixaVisivel(true, false));
        assertTrue(efeitos.caixaVisivel(true, true));
    }

    @Test
    @DisplayName("R5.7 o som final toca uma única vez, só quando a caixa fica visível")
    void r5_7_somFinalUmaVez() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.MOVIMENTO, TipoEvento.VITORIA));

        assertEquals(Optional.empty(), efeitos.consumirSomFinal(), "caixa ainda não visível");
        efeitos.caixaVisivel(true, false);
        assertEquals(Optional.empty(), efeitos.consumirSomFinal());
        efeitos.caixaVisivel(true, true);
        assertEquals(Optional.of(Som.VITORIA), efeitos.consumirSomFinal());
        efeitos.caixaVisivel(true, true);
        assertEquals(Optional.empty(), efeitos.consumirSomFinal());
    }

    @Test
    @DisplayName("R5.7 a derrota toca o som de derrota")
    void r5_7_somDeDerrota() {
        EfeitosPartida efeitos = new EfeitosPartida();
        efeitos.receber(reacao(CELULA, TipoEvento.MOVIMENTO, TipoEvento.DERROTA_PONTUACAO_ZERADA));
        efeitos.caixaVisivel(true, true);
        assertEquals(Optional.of(Som.DERROTA), efeitos.consumirSomFinal());
    }
}
