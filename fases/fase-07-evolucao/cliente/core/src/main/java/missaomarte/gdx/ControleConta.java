package missaomarte.gdx;

import java.util.Optional;

import missaomarte.application.servidor.Resposta;
import missaomarte.application.servidor.ServidorDoJogo;
import missaomarte.application.servidor.Sessao;
import missaomarte.gdx.FormularioConta.Modo;

/**
 * Controle da tela Entrar/Criar conta, sem libGDX. Envia o formulário pela
 * porta {@link ServidorDoJogo} e, quando dá certo, guarda a sessão na
 * {@link ContaAtual}. Criar conta já entra: cadastro seguido de login.
 */
public class ControleConta {

    public static final String ENTRANDO = "Entrando...";
    public static final String CRIANDO = "Criando conta...";
    public static final String CONTA_CRIADA_SEM_ENTRAR = "Conta criada. Não foi possível entrar agora: ";

    public enum Estado { EDITANDO, ENVIANDO, CONCLUIDO }

    private final ServidorDoJogo servidor;
    private final ContaAtual conta;
    private final FormularioConta formulario = new FormularioConta();

    private Estado estado = Estado.EDITANDO;
    private String mensagem;

    public ControleConta(ServidorDoJogo servidor, ContaAtual conta) {
        this.servidor = servidor;
        this.conta = conta;
    }

    /** Enter: envia o formulário. Ignorado enquanto um envio está em andamento ou depois de concluir. */
    public void confirmar() {
        if (estado != Estado.EDITANDO) {
            return;
        }
        Optional<String> problema = formulario.problema();
        if (problema.isPresent()) {
            mensagem = problema.get();
            return;
        }
        String nome = formulario.nome();
        String senha = formulario.senha();
        estado = Estado.ENVIANDO;
        if (formulario.modo() == Modo.ENTRAR) {
            mensagem = ENTRANDO;
            servidor.entrar(nome, senha, this::aoEntrar);
        } else {
            mensagem = CRIANDO;
            servidor.cadastrar(nome, senha, criado -> {
                if (!criado.ok()) {
                    falhar(criado.erro().orElse(""));
                    return;
                }
                servidor.entrar(nome, senha, entrou -> {
                    if (entrou.ok()) {
                        concluir(entrou.valor());
                    } else {
                        // A conta existe: volta ao modo Entrar com o nome preenchido.
                        formulario.modo(Modo.ENTRAR);
                        falhar(CONTA_CRIADA_SEM_ENTRAR + entrou.erro().orElse(""));
                    }
                });
            });
        }
    }

    private void aoEntrar(Resposta<Sessao> resposta) {
        if (resposta.ok()) {
            concluir(resposta.valor());
        } else {
            falhar(resposta.erro().orElse(""));
        }
    }

    private void concluir(Sessao sessao) {
        conta.entrar(sessao);
        formulario.limparSenha();
        estado = Estado.CONCLUIDO;
        mensagem = null;
    }

    private void falhar(String motivo) {
        formulario.limparSenha();
        estado = Estado.EDITANDO;
        mensagem = motivo;
    }

    // ---------- Teclas repassadas ao formulário (ignoradas durante o envio) ----------

    public void caractere(char c) {
        if (estado == Estado.EDITANDO) {
            formulario.caractere(c);
        }
    }

    public void apagar() {
        if (estado == Estado.EDITANDO) {
            formulario.apagar();
        }
    }

    public void trocarCampo() {
        if (estado == Estado.EDITANDO) {
            formulario.trocarCampo();
        }
    }

    public void alternarModo() {
        if (estado == Estado.EDITANDO) {
            formulario.alternarModo();
            mensagem = null;
        }
    }

    /** Esc volta ao Menu, a menos que um envio esteja em andamento. */
    public boolean podeVoltar() {
        return estado != Estado.ENVIANDO;
    }

    public Estado estado() {
        return estado;
    }

    public Optional<String> mensagem() {
        return Optional.ofNullable(mensagem);
    }

    public FormularioConta formulario() {
        return formulario;
    }
}
