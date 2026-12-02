package missaomarte.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.Random;
import java.util.stream.Collectors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.domain.Asteroide;
import missaomarte.domain.Astronauta;
import missaomarte.domain.Engenheiro;
import missaomarte.domain.Inimigo;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Passageiro;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;
import missaomarte.domain.TipoElemento;

/** Reproduz a ordem de sorteios da Fase 6 para provar que ela não mudou. */
class CompatibilidadeSementeTest {

    @Test
    @DisplayName("A Fase 7 preserva os elementos antigos para as mesmas sementes (escudo e inimigos novos vêm depois)")
    void elementosAntigosMantemAsMesmasPosicoes() {
        for (long semente : new long[] { 7, 42, 123, 2026 }) {
            for (Dificuldade dificuldade : Dificuldade.values()) {
                Missao antes = criarComoFase6(dificuldade, 5, new Random(semente));
                Missao depois = new MissaoFactory(new Random(semente)).criar(dificuldade, 5);

                assertEquals(descrever(antes), descreverSemEscudo(depois),
                        "a semente " + semente + " mudou o cenário em " + dificuldade);
                assertEquals(1, depois.elementos().stream()
                        .filter(e -> e.tipo() == TipoElemento.ESCUDO).count());
                assertEquals(dificuldade.patrulheiros() + dificuldade.cacadores() + dificuldade.piratas(),
                        depois.elementos().stream().filter(e -> NOVOS.contains(e.tipo())).count());
            }
        }
    }

    /** Cópia da sequência da MissaoFactory da Fase 6, sem o novo escudo. */
    private static Missao criarComoFase6(Dificuldade dificuldade, int tamanho, Random random) {
        Mapa mapa = new Mapa(tamanho);
        Missao missao = new Missao(mapa, new Nave(dificuldade.capacidadeNave()));

        for (int i = 0; i < dificuldade.passageiros(); i++) {
            missao.adicionarPassageiro(criarPassageiro(i, sortearCelulaLivre(missao, mapa, random)));
        }
        for (int i = 0; i < dificuldade.asteroides(); i++) {
            missao.adicionarAsteroide(new Asteroide(sortearCelulaLivre(missao, mapa, random)));
        }
        for (int i = 0; i < dificuldade.inimigos(); i++) {
            missao.adicionarInimigo(new Inimigo(sortearCelulaLivre(missao, mapa, random)));
        }
        return missao;
    }

    private static Posicao sortearCelulaLivre(Missao missao, Mapa mapa, Random random) {
        int faixa = mapa.getMax() - mapa.getMin() + 1;
        while (true) {
            int x = random.nextInt(faixa) + mapa.getMin();
            int y = random.nextInt(faixa) + mapa.getMin();
            Posicao candidata = new Posicao(x, y);
            if (!candidata.equals(Posicao.ORIGEM) && !missao.estaOcupada(candidata)) {
                return candidata;
            }
        }
    }

    private static Passageiro criarPassageiro(int indice, Posicao posicao) {
        switch (indice % 5) {
            case 0: return new Professor("Dr. Silva", posicao);
            case 1: return new Engenheiro("Eng. Rosa", posicao);
            case 2: return new Professor("Dr. Lima", posicao);
            case 3: return new Engenheiro("Eng. Carlos", posicao);
            default: return new Astronauta("Ast. Maria", posicao);
        }
    }

    private static List<String> descrever(Missao missao) {
        return missao.elementos().stream()
                .map(e -> e.tipo() + "@" + e.posicao())
                .collect(Collectors.toList());
    }

    private static final Set<TipoElemento> NOVOS =
            EnumSet.of(TipoElemento.PATRULHEIRO, TipoElemento.CACADOR, TipoElemento.PIRATA);

    private static List<String> descreverSemEscudo(Missao missao) {
        return missao.elementos().stream()
                .filter(e -> e.tipo() != TipoElemento.ESCUDO && !NOVOS.contains(e.tipo()))
                .map(e -> e.tipo() + "@" + e.posicao())
                .collect(Collectors.toList());
    }
}
