package missaomarte.application.servidor;

import java.util.Optional;

/**
 * Resposta do envio da partida. {@code posicaoRanking} é a posição (1 a 10) no
 * ranking global logo depois do envio, ou vazia se a partida não entrou.
 */
public record PartidaRegistrada(long id, Optional<Integer> posicaoRanking) {

    public boolean entrouNoTop10() {
        return posicaoRanking.isPresent();
    }
}
