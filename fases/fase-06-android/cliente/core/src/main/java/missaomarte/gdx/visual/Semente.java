package missaomarte.gdx.visual;

import java.util.Random;
import java.util.function.Consumer;

/** Cria o gerador de números aleatórios a partir da semente opcional. */
public final class Semente {

    private Semente() {
    }

    public static Random random(String valor, Consumer<String> aviso) {
        if (valor == null) {
            return new Random();
        }
        try {
            return new Random(Long.parseLong(valor.trim()));
        } catch (NumberFormatException e) {
            aviso.accept("Semente inválida: " + valor + "; usando sorteio");
            return new Random();
        }
    }
}
