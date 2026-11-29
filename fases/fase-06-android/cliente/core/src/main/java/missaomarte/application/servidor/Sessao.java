package missaomarte.application.servidor;

import java.util.Objects;

/**
 * Conta logada: o nome (como foi cadastrado) e o token JWT. Fica só em
 * memória: nunca é gravada em arquivo, e o {@code toString} não mostra o token.
 */
public final class Sessao {

    private final String nome;
    private final String token;

    public Sessao(String nome, String token) {
        this.nome = Objects.requireNonNull(nome);
        this.token = Objects.requireNonNull(token);
    }

    public String nome() {
        return nome;
    }

    public String token() {
        return token;
    }

    @Override
    public String toString() {
        return "Sessao[nome=" + nome + ", token=***]";
    }
}
