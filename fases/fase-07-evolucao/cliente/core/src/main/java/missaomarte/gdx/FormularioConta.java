package missaomarte.gdx;

/**
 * Formulário da tela Entrar/Criar conta, sem libGDX: nome, senha mascarada,
 * campo ativo e modo (entrar ou criar conta). Não fala com o servidor; quem
 * envia é o {@link ControleConta}.
 */
public class FormularioConta {

    public static final int MAX_NOME = 20;
    /** Limite de caracteres digitáveis; o servidor ainda confere os 72 bytes do BCrypt. */
    public static final int MAX_SENHA = 72;

    public enum Campo { NOME, SENHA }

    public enum Modo { ENTRAR, CRIAR_CONTA }

    private final StringBuilder nome = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private Campo campo = Campo.NOME;
    private Modo modo = Modo.ENTRAR;

    /** Caractere digitado no campo ativo. Ignora controle (Tab, Enter, Backspace) e o que passar do limite. */
    public void caractere(char c) {
        if (Character.isISOControl(c) || Character.isSurrogate(c)) {
            return;
        }
        StringBuilder alvo = campo == Campo.NOME ? nome : senha;
        int limite = campo == Campo.NOME ? MAX_NOME : MAX_SENHA;
        if (alvo.length() < limite) {
            alvo.append(c);
        }
    }

    /** Backspace no campo ativo. */
    public void apagar() {
        StringBuilder alvo = campo == Campo.NOME ? nome : senha;
        if (alvo.length() > 0) {
            alvo.setLength(alvo.length() - 1);
        }
    }

    /** Tab ou setas: alterna entre nome e senha. */
    public void trocarCampo() {
        campo = campo == Campo.NOME ? Campo.SENHA : Campo.NOME;
    }

    /** F2: alterna entre entrar e criar conta, mantendo o que foi digitado. */
    public void alternarModo() {
        modo = modo == Modo.ENTRAR ? Modo.CRIAR_CONTA : Modo.ENTRAR;
    }

    public void modo(Modo novo) {
        this.modo = novo;
    }

    /** Apaga só a senha (por exemplo, depois de errar o login). */
    public void limparSenha() {
        senha.setLength(0);
    }

    /** Erro que impede o envio, ou vazio se dá para enviar. As regras completas ficam no servidor. */
    public java.util.Optional<String> problema() {
        if (nome.toString().trim().isEmpty()) {
            return java.util.Optional.of("Digite o nome.");
        }
        if (senha.length() == 0) {
            return java.util.Optional.of("Digite a senha.");
        }
        return java.util.Optional.empty();
    }

    public String nome() {
        return nome.toString().trim();
    }

    public String senha() {
        return senha.toString();
    }

    /** A senha como aparece na tela: um asterisco por caractere. */
    public String senhaMascarada() {
        StringBuilder asteriscos = new StringBuilder();
        for (int i = 0; i < senha.length(); i++) {
            asteriscos.append('*');
        }
        return asteriscos.toString();
    }

    public Campo campo() {
        return campo;
    }

    public Modo modo() {
        return modo;
    }

    @Override
    public String toString() {
        return "FormularioConta[nome=" + nome + ", senha=***, modo=" + modo + "]";
    }
}
