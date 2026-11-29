package missaomarte.application.servidor;

import java.util.Optional;

import missaomarte.application.Dificuldade;
import missaomarte.application.ResultadoPartida;
import missaomarte.application.ResumoPartida;

/** Partida terminada, no formato que o servidor recebe. Só vitória ou derrota. */
public record PartidaConcluida(Dificuldade dificuldade, boolean vitoria, int pontuacao,
                               long duracaoSegundos, int movimentos) {

    /**
     * Converte o resumo da sessão. Partida em andamento ou abortada não vira
     * partida concluída (abortar não é enviado ao servidor).
     */
    public static Optional<PartidaConcluida> de(ResumoPartida resumo, ResultadoPartida resultado) {
        if (resultado != ResultadoPartida.VITORIA && resultado != ResultadoPartida.DERROTA) {
            return Optional.empty();
        }
        return Optional.of(new PartidaConcluida(resumo.dificuldade(), resultado == ResultadoPartida.VITORIA,
                resumo.pontos(), resumo.duracaoSegundos(), resumo.movimentos()));
    }

    /** Valor do campo {@code resultado} no JSON. */
    public String resultado() {
        return vitoria ? "VITORIA" : "DERROTA";
    }
}
