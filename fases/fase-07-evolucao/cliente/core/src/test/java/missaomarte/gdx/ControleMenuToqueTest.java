package missaomarte.gdx;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.servidor.Sessao;
import missaomarte.gdx.toque.AreasLista;
import missaomarte.gdx.toque.Retangulo;

class ControleMenuToqueTest {

    private static ComandoMenu tocar(ControleMenu menu, int i) {
        AreasLista areas = new AreasLista(240, 425, 400, 44, 6, menu.opcoes().size());
        Retangulo r = areas.retangulo(i);
        OptionalInt tocada = areas.indiceEm(r.x() + 5, r.y() + 5);
        return menu.caractere((char) ('1' + tocada.getAsInt()));
    }

    @Test
    @DisplayName("R6.1 convidado: tocar na opção faz o mesmo que a tecla do número")
    void r6_1_convidadoToqueNaOpcao() {
        ControleMenu menu = new ControleMenu(Dubles.servico(new Dubles.RankingEmMemoria()));
        assertEquals(ComandoMenu.NOVA_PARTIDA, tocar(menu, 0));
        assertEquals(ComandoMenu.RANKING, tocar(menu, 1));
        assertEquals(ComandoMenu.ENTRAR_CONTA, tocar(menu, 3));
        assertEquals(ComandoMenu.SAIR, tocar(menu, 4));
    }

    @Test
    @DisplayName("R6.1 logado: tocar na opção faz o mesmo que a tecla do número")
    void r6_1_logadoToqueNaOpcao() {
        ContaAtual conta = new ContaAtual();
        conta.entrar(new Sessao("Ana", "tok"));
        ControleMenu menu = new ControleMenu(Dubles.servico(new Dubles.RankingEmMemoria()), conta);
        assertEquals(ComandoMenu.NOVA_PARTIDA, tocar(menu, 0));
        assertEquals(ComandoMenu.RANKING_GLOBAL, tocar(menu, 1));
        assertEquals(ComandoMenu.SAIR, tocar(menu, 3));
    }

    @Test
    @DisplayName("R6.2 Sim e Não da confirmação valem S e N")
    void r6_2_simENaoValemSeN() {
        Dubles.RankingEmMemoria repo = new Dubles.RankingEmMemoria();
        ControleMenu menu = new ControleMenu(Dubles.servico(repo));
        tocar(menu, 2);
        assertTrue(menu.confirmando());
        menu.caractere('N');
        assertFalse(menu.confirmando());
        assertEquals(ControleMenu.CANCELADO, menu.mensagem().orElseThrow());
        tocar(menu, 2);
        menu.caractere('S');
        assertFalse(menu.confirmando());
        assertEquals(ControleMenu.RANKING_LIMPO, menu.mensagem().orElseThrow());
    }
}
