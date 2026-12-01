package missaomarte.gdx.visual;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import missaomarte.application.Acao;
import missaomarte.application.Dificuldade;
import missaomarte.application.GameSession;
import missaomarte.application.MissaoFactory;
import missaomarte.domain.ElementoMapa;

class SementeTest {

    /** Joga uma partida fixa e devolve o mapa inicial e as posições após cada turno. */
    private static List<String> jogar(Random random) {
        GameSession sessao = new GameSession(new MissaoFactory(random), random, Clock.systemUTC());
        sessao.iniciar("Ana", Dificuldade.MEDIO, 8);
        List<String> registro = new ArrayList<>();
        registro.add(foto(sessao));
        Acao[] teclas = {Acao.DIREITA, Acao.CIMA, Acao.ESQUERDA, Acao.BAIXO, Acao.DIREITA};
        for (Acao acao : teclas) {
            sessao.jogar(acao);
            registro.add(foto(sessao));
        }
        return registro;
    }

    private static String foto(GameSession sessao) {
        StringBuilder texto = new StringBuilder();
        for (ElementoMapa elemento : sessao.getMissao().elementos()) {
            texto.append(elemento.simbolo()).append(elemento.posicao()).append(';');
        }
        return texto.toString();
    }

    @Test
    @DisplayName("Fase 4 R8.1 - a mesma semente reproduz o mapa e os movimentos dos inimigos")
    void r8_1_mesmaSementeMesmoJogo() {
        List<String> primeira = jogar(Semente.random("42", msg -> { }));
        List<String> segunda = jogar(Semente.random("42", msg -> { }));

        assertEquals(primeira, segunda);
    }

    @Test
    @DisplayName("Fase 4 R8.1 - a semente é o número informado")
    void r8_1_usaONumeroComoSemente() {
        assertEquals(new Random(42L).nextLong(), Semente.random("42", msg -> { }).nextLong());
    }

    @Test
    @DisplayName("Fase 4 R8.2 - sem propriedade sorteia sem aviso")
    void r8_2_ausenteSorteiaSemAviso() {
        List<String> avisos = new ArrayList<>();

        Random random = Semente.random(null, avisos::add);

        assertNotNull(random);
        assertTrue(avisos.isEmpty());
    }

    @Test
    @DisplayName("Fase 4 R8.3 - valor inválido avisa com o valor e sorteia")
    void r8_3_invalidoAvisaESorteia() {
        List<String> avisos = new ArrayList<>();

        Random random = Semente.random("abc", avisos::add);

        assertNotNull(random);
        assertEquals(List.of("Semente inválida: abc; usando sorteio"), avisos);
    }
}
