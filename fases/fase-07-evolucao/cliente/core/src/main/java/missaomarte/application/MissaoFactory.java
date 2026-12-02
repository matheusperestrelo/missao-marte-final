package missaomarte.application;

import java.util.Random;

import missaomarte.domain.Asteroide;
import missaomarte.domain.Astronauta;
import missaomarte.domain.Cacador;
import missaomarte.domain.Cenario;
import missaomarte.domain.Direcao;
import missaomarte.domain.Engenheiro;
import missaomarte.domain.Escudo;
import missaomarte.domain.Inimigo;
import missaomarte.domain.Mapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Nave;
import missaomarte.domain.Passageiro;
import missaomarte.domain.Patrulheiro;
import missaomarte.domain.Pirata;
import missaomarte.domain.Posicao;
import missaomarte.domain.Professor;

public class MissaoFactory {

    private final Random random;

    public MissaoFactory(Random random) {
        this.random = random;
    }

    /** Missão no cenário clássico (Marte). */
    public Missao criar(Dificuldade dificuldade, int tamanho) {
        return criar(dificuldade, tamanho, Cenario.MARTE);
    }

    public Missao criar(Dificuldade dificuldade, int tamanho, Cenario cenario) {
        Mapa mapa = cenario.criarMapa(tamanho);
        Missao missao = new Missao(mapa, new Nave(dificuldade.capacidadeNave()), cenario);

        for (int i = 0; i < dificuldade.passageiros(); i++) {
            missao.adicionarPassageiro(criarPassageiro(i, sortearCelulaLivre(missao, mapa)));
        }
        for (int i = 0; i < dificuldade.asteroides(); i++) {
            missao.adicionarAsteroide(new Asteroide(sortearCelulaLivre(missao, mapa)));
        }
        for (int i = 0; i < dificuldade.inimigos(); i++) {
            missao.adicionarInimigo(new Inimigo(sortearCelulaLivre(missao, mapa)));
        }
        // Sortear por último preserva toda a sequência aleatória antiga.
        missao.adicionarEscudo(new Escudo(sortearCelulaLivre(missao, mapa)));
        // Os perigos novos vêm depois do escudo pelo mesmo motivo.
        for (int i = 0; i < dificuldade.patrulheiros(); i++) {
            Posicao posicao = sortearCelulaLivre(missao, mapa);
            missao.adicionarPerigo(new Patrulheiro(posicao, direcaoSorteada(random.nextInt(4))));
        }
        for (int i = 0; i < dificuldade.cacadores(); i++) {
            missao.adicionarPerigo(new Cacador(sortearCelulaLivre(missao, mapa)));
        }
        for (int i = 0; i < dificuldade.piratas(); i++) {
            missao.adicionarPerigo(new Pirata(sortearCelulaLivre(missao, mapa)));
        }
        return missao;
    }

    // Mapeamento da Fase 0: 0 direita, 1 esquerda, 2 baixo, 3 cima.
    static Direcao direcaoSorteada(int sorteio) {
        switch (sorteio) {
            case 0: return Direcao.DIREITA;
            case 1: return Direcao.ESQUERDA;
            case 2: return Direcao.BAIXO;
            default: return Direcao.CIMA;
        }
    }

    // Sorteia x e depois y, como na Fase 0; repete enquanto a célula não for livre.
    // Com tamanho 1 no Médio/Difícil não há células livres suficientes e o laço
    // não termina (ponto d da Fase 0, limitação conhecida).
    private Posicao sortearCelulaLivre(Missao missao, Mapa mapa) {
        int faixa = mapa.getMax() - mapa.getMin() + 1;
        while (true) {
            int x = random.nextInt(faixa) + mapa.getMin();
            int y = random.nextInt(faixa) + mapa.getMin();
            Posicao candidata = new Posicao(x, y);
            // Pilar não é célula livre; em Marte não há pilares e a sequência não muda.
            if (!candidata.equals(Posicao.ORIGEM) && !mapa.bloqueada(candidata)
                    && !missao.estaOcupada(candidata)) {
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
}
