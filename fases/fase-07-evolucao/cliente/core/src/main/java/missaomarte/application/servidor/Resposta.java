package missaomarte.application.servidor;

import java.util.Objects;
import java.util.Optional;

/**
 * Resultado de uma chamada ao servidor: ou um valor, ou uma mensagem de erro
 * pronta para o jogador. {@code naoAutorizado} marca o 401 fora do login, que
 * significa sessão expirada ou inválida.
 */
public final class Resposta<T> {

    private final T valor;
    private final String erro;
    private final boolean naoAutorizado;

    private Resposta(T valor, String erro, boolean naoAutorizado) {
        this.valor = valor;
        this.erro = erro;
        this.naoAutorizado = naoAutorizado;
    }

    public static <T> Resposta<T> sucesso(T valor) {
        return new Resposta<>(valor, null, false);
    }

    public static <T> Resposta<T> falha(String mensagem) {
        return new Resposta<>(null, Objects.requireNonNull(mensagem), false);
    }

    public static <T> Resposta<T> naoAutorizada(String mensagem) {
        return new Resposta<>(null, Objects.requireNonNull(mensagem), true);
    }

    public boolean ok() {
        return erro == null;
    }

    /** O valor; só chame depois de conferir {@link #ok()}. */
    public T valor() {
        if (!ok()) {
            throw new IllegalStateException("resposta com erro não tem valor");
        }
        return valor;
    }

    public Optional<String> erro() {
        return Optional.ofNullable(erro);
    }

    public boolean naoAutorizado() {
        return naoAutorizado;
    }

    @Override
    public String toString() {
        return ok() ? "Resposta[ok]" : "Resposta[erro=" + erro + ", naoAutorizado=" + naoAutorizado + "]";
    }
}
