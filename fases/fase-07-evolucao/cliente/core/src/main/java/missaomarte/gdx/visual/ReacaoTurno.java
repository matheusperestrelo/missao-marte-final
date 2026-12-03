package missaomarte.gdx.visual;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import missaomarte.application.EventoJogo;
import missaomarte.application.ResultadoTurno;
import missaomarte.application.TipoEvento;
import missaomarte.domain.Posicao;
import missaomarte.gdx.catalogo.Som;

/**
 * O que o jogo deve mostrar e tocar por causa de um turno. Sem libGDX: só traduz os
 * eventos do turno em escolhas (som do turno, explosão, som final, causa da derrota).
 */
public final class ReacaoTurno {

    private final Set<TipoEvento> tipos;
    private final Posicao posicaoNave;

    private ReacaoTurno(Set<TipoEvento> tipos, Posicao posicaoNave) {
        this.tipos = tipos;
        this.posicaoNave = posicaoNave;
    }

    public static ReacaoTurno de(ResultadoTurno resultado, Posicao posicaoNave) {
        Set<TipoEvento> tipos = resultado.eventos().stream()
                .map(EventoJogo::tipo).collect(Collectors.toSet());
        return new ReacaoTurno(tipos, posicaoNave);
    }

    /** Efeito do evento mais importante: colisão, entrega, embarque, movimento. Recusas não tocam. */
    public Optional<Som> efeito() {
        if (tipos.contains(TipoEvento.COLISAO) || tipos.contains(TipoEvento.ROUBO)) {
            return Optional.of(Som.COLISAO);
        }
        if (tipos.contains(TipoEvento.ENTREGA)) {
            return Optional.of(Som.ENTREGAR);
        }
        if (tipos.contains(TipoEvento.EMBARQUE)) {
            return Optional.of(Som.EMBARCAR);
        }
        if (tipos.contains(TipoEvento.MOVIMENTO)) {
            return Optional.of(Som.MOVER);
        }
        return Optional.empty();
    }

    /** Célula da explosão: a posição da nave no turno com colisão. */
    public Optional<Posicao> explosao() {
        return tipos.contains(TipoEvento.COLISAO) ? Optional.of(posicaoNave) : Optional.empty();
    }

    public boolean naveDestruida() {
        return tipos.contains(TipoEvento.DERROTA_NAVE_DESTRUIDA);
    }

    /** Som que toca quando a caixa final aparece; vazio se a partida não terminou neste turno. */
    public Optional<Som> somFinal() {
        if (tipos.contains(TipoEvento.VITORIA)) {
            return Optional.of(Som.VITORIA);
        }
        if (tipos.contains(TipoEvento.DERROTA_NAVE_DESTRUIDA)
                || tipos.contains(TipoEvento.DERROTA_PONTUACAO_ZERADA)) {
            return Optional.of(Som.DERROTA);
        }
        return Optional.empty();
    }

    /** Causa da derrota, para a caixa final. */
    public Optional<String> causa() {
        if (tipos.contains(TipoEvento.DERROTA_NAVE_DESTRUIDA)) {
            return Optional.of("Nave destruída");
        }
        if (tipos.contains(TipoEvento.DERROTA_PONTUACAO_ZERADA)) {
            return Optional.of("Pontuação zerada");
        }
        return Optional.empty();
    }
}
