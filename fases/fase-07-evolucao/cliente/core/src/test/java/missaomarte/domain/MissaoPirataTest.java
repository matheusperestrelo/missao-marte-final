package missaomarte.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MissaoPirataTest {

    /** Missão 3x3 (tamanho 1) com a nave em (1,0), já com Dr. Silva a bordo. */
    private static Missao missaoComPassageiroABordo(Pirata pirata) {
        Missao missao = new Missao(new Mapa(1), new Nave(4));
        Professor silva = new Professor("Dr. Silva", new Posicao(1, 0));
        missao.adicionarPassageiro(silva);
        missao.getNave().mover(Direcao.DIREITA, missao.getMapa());
        assertTrue(missao.embarcar(silva));
        missao.adicionarPerigo(pirata);
        return missao;
    }

    @Test
    @DisplayName("Pirata é um perigo de roubo, não de dano")
    void efeitoDoPirata() {
        assertEquals(EfeitoColisao.ROUBO, new Pirata(new Posicao(1, 1)).efeito());
        assertEquals(EfeitoColisao.DANO, new Inimigo(new Posicao(1, 1)).efeito());
        assertEquals(EfeitoColisao.DANO, new Cacador(new Posicao(1, 1)).efeito());
    }

    @Test
    @DisplayName("Roubo devolve o último passageiro ao mapa e o pirata foge para outra célula livre")
    void rouboDevolvePassageiroEPirataFoge() {
        Pirata pirata = new Pirata(new Posicao(1, 0));
        Missao missao = missaoComPassageiroABordo(pirata);
        assertTrue(missao.haColisao(EfeitoColisao.ROUBO));
        assertFalse(missao.haColisao(EfeitoColisao.DANO));

        Optional<Passageiro> roubado = missao.sofrerRoubo(opcoes -> 0);

        assertEquals("Dr. Silva", roubado.orElseThrow().getNome());
        assertEquals(0, missao.getABordo());
        assertEquals(1, missao.getRestantes());
        assertEquals(1, missao.getTotal(), "o total não muda: o passageiro só voltou ao mapa");
        // Células livres em ordem de linha: (-1,-1) vai para o passageiro, (0,-1) para o pirata.
        assertEquals(new Posicao(-1, -1), roubado.get().posicao());
        assertEquals(new Posicao(0, -1), pirata.posicao());
        assertEquals(1, pirata.teletransportes(), "a fuga conta como teletransporte");
    }

    @Test
    @DisplayName("Sem passageiro a bordo, o pirata não leva nada")
    void naveVaziaNaoESaqueada() {
        Missao missao = new Missao(new Mapa(1), new Nave(4));
        missao.adicionarPerigo(new Pirata(Posicao.ORIGEM));

        assertTrue(missao.sofrerRoubo(opcoes -> 0).isEmpty());
    }

    @Test
    @DisplayName("Células livres ignoram base, nave e elementos")
    void celulasLivres() {
        Missao missao = new Missao(new Mapa(1), new Nave(4));
        missao.adicionarAsteroide(new Asteroide(new Posicao(-1, -1)));
        missao.adicionarPerigo(new Cacador(new Posicao(1, 1)));

        List<Posicao> livres = missao.celulasLivres();

        assertEquals(6, livres.size());
        assertFalse(livres.contains(Posicao.ORIGEM));
        assertFalse(livres.contains(new Posicao(-1, -1)));
        assertFalse(livres.contains(new Posicao(1, 1)));
    }

    @Test
    @DisplayName("Repelido pelo escudo, o pirata foge sem levar ninguém")
    void pirataRepelido() {
        Pirata pirata = new Pirata(new Posicao(1, 0));
        Missao missao = missaoComPassageiroABordo(pirata);

        missao.repelirPirata(opcoes -> 0);

        assertEquals(1, missao.getABordo());
        assertEquals(new Posicao(-1, -1), pirata.posicao());
    }

    @Test
    @DisplayName("Radar: distância do caçador mais próximo, vazio sem caçador")
    void radarDoCacador() {
        Missao missao = new Missao(new Mapa(5), new Nave(4));
        assertTrue(missao.distanciaDoCacadorMaisProximo().isEmpty());

        missao.adicionarPerigo(new Cacador(new Posicao(4, 4)));
        missao.adicionarPerigo(new Cacador(new Posicao(-2, 1)));

        assertEquals(3, missao.distanciaDoCacadorMaisProximo().getAsInt());
    }
}
