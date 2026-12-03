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

class ReacaoTurnoTest {

    private static final Posicao NAVE = new Posicao(2, 3);

    private static ReacaoTurno reacao(TipoEvento... tipos) {
        List<EventoJogo> eventos = Arrays.stream(tipos).map(t -> new EventoJogo(t, null, 0)).toList();
        return ReacaoTurno.de(new ResultadoTurno(eventos, false), NAVE);
    }

    @Test
    @DisplayName("R3.1 o efeito é o do evento mais importante: colisão > entrega > embarque > movimento")
    void r3_1_prioridadeDoEfeito() {
        assertEquals(Optional.of(Som.MOVER), reacao(TipoEvento.MOVIMENTO).efeito());
        assertEquals(Optional.of(Som.EMBARCAR), reacao(TipoEvento.MOVIMENTO, TipoEvento.EMBARQUE).efeito());
        assertEquals(Optional.of(Som.EMBARCAR), reacao(TipoEvento.EMBARQUE).efeito());
        assertEquals(Optional.of(Som.ENTREGAR),
                reacao(TipoEvento.MOVIMENTO, TipoEvento.EMBARQUE, TipoEvento.ENTREGA).efeito());
        assertEquals(Optional.of(Som.COLISAO),
                reacao(TipoEvento.MOVIMENTO, TipoEvento.ENTREGA, TipoEvento.COLISAO).efeito());
    }

    @Test
    @DisplayName("R3.1 vitória e derrota não tocam no turno; tocam com a caixa (somFinal)")
    void r3_1_somFinalSeparadoDoEfeito() {
        ReacaoTurno vitoria = reacao(TipoEvento.MOVIMENTO, TipoEvento.ENTREGA, TipoEvento.VITORIA);
        assertEquals(Optional.of(Som.ENTREGAR), vitoria.efeito());
        assertEquals(Optional.of(Som.VITORIA), vitoria.somFinal());

        ReacaoTurno derrota = reacao(TipoEvento.COLISAO, TipoEvento.DERROTA_NAVE_DESTRUIDA);
        assertEquals(Optional.of(Som.COLISAO), derrota.efeito());
        assertEquals(Optional.of(Som.DERROTA), derrota.somFinal());

        assertEquals(Optional.of(Som.DERROTA), reacao(TipoEvento.DERROTA_PONTUACAO_ZERADA).somFinal());
        assertEquals(Optional.empty(), reacao(TipoEvento.MOVIMENTO).somFinal());
    }

    @Test
    @DisplayName("R3.2 embarque recusado sozinho não tem efeito; com movimento, toca o movimento")
    void r3_2_recusaSemEfeito() {
        assertEquals(Optional.empty(), reacao(TipoEvento.EMBARQUE_RECUSADO_SEM_PASSAGEIRO).efeito());
        assertEquals(Optional.empty(), reacao(TipoEvento.EMBARQUE_RECUSADO_NAVE_CHEIA).efeito());
        assertEquals(Optional.of(Som.MOVER),
                reacao(TipoEvento.MOVIMENTO, TipoEvento.EMBARQUE_RECUSADO_NAVE_CHEIA).efeito());
    }

    @Test
    @DisplayName("R3.3 a explosão fica na posição da nave só quando há colisão")
    void r3_3_explosaoNaPosicaoDaColisao() {
        assertEquals(Optional.of(NAVE), reacao(TipoEvento.MOVIMENTO, TipoEvento.COLISAO).explosao());
        assertEquals(Optional.empty(), reacao(TipoEvento.MOVIMENTO).explosao());
    }

    @Test
    @DisplayName("R3.4 nave destruída só na derrota por nave destruída")
    void r3_4_naveDestruida() {
        assertTrue(reacao(TipoEvento.COLISAO, TipoEvento.DERROTA_NAVE_DESTRUIDA).naveDestruida());
        assertFalse(reacao(TipoEvento.COLISAO).naveDestruida());
        assertFalse(reacao(TipoEvento.DERROTA_PONTUACAO_ZERADA).naveDestruida());
    }

    @Test
    @DisplayName("R3.6 turno sem eventos não tem efeito, explosão nem som final")
    void r3_6_turnoSemEventos() {
        ReacaoTurno vazio = ReacaoTurno.de(new ResultadoTurno(List.of(), false), NAVE);
        assertEquals(Optional.empty(), vazio.efeito());
        assertEquals(Optional.empty(), vazio.explosao());
        assertEquals(Optional.empty(), vazio.somFinal());
        assertFalse(vazio.naveDestruida());
    }

    @Test
    @DisplayName("R5.4 causa da derrota: nave destruída ou pontuação zerada")
    void r5_4_causa() {
        assertEquals(Optional.of("Nave destruída"), reacao(TipoEvento.DERROTA_NAVE_DESTRUIDA).causa());
        assertEquals(Optional.of("Pontuação zerada"), reacao(TipoEvento.DERROTA_PONTUACAO_ZERADA).causa());
        assertEquals(Optional.empty(), reacao(TipoEvento.VITORIA).causa());
    }

    @Test
    @DisplayName("Roubo do pirata toca o som de colisão, mas sem explosão")
    void rouboSemExplosao() {
        ReacaoTurno roubo = reacao(TipoEvento.EMBARQUE, TipoEvento.ROUBO);

        assertEquals(Optional.of(Som.COLISAO), roubo.efeito());
        assertEquals(Optional.empty(), roubo.explosao());
    }
}
