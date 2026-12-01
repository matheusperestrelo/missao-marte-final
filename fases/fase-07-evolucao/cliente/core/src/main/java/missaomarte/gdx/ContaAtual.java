package missaomarte.gdx;

import java.util.Optional;

import missaomarte.application.servidor.Sessao;

/**
 * Modo do jogador: convidado (sem sessão) ou logado. A sessão fica só em
 * memória e some ao fechar o jogo, ao sair da conta ou quando o servidor
 * responde 401 (sessão expirada).
 */
public class ContaAtual {

    private Sessao sessao;

    public void entrar(Sessao nova) {
        this.sessao = nova;
    }

    public void sair() {
        this.sessao = null;
    }

    public boolean logado() {
        return sessao != null;
    }

    public Optional<Sessao> sessao() {
        return Optional.ofNullable(sessao);
    }

    /** Nome da conta, ou vazio no modo convidado. */
    public Optional<String> nome() {
        return sessao().map(Sessao::nome);
    }

    @Override
    public String toString() {
        return logado() ? "ContaAtual[" + sessao + "]" : "ContaAtual[convidado]";
    }
}
