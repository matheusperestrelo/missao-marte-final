package missaomarte.gdx.rede;

/**
 * Textos padrão mostrados ao jogador quando o servidor não manda um
 * {@code ProblemDetail} legível. O corpo bruto da resposta nunca aparece na tela.
 */
public final class MensagensErro {

    public static final String SEM_CONEXAO = "Não foi possível conectar ao servidor.";
    public static final String TEMPO_ESGOTADO = "O servidor não respondeu a tempo.";
    public static final String DADOS_INVALIDOS = "Dados inválidos.";
    public static final String SESSAO_EXPIRADA = "Sessão expirada. Entre novamente.";
    public static final String NOME_EXISTE = "Esse nome já está em uso.";
    public static final String ERRO_SERVIDOR = "O servidor encontrou um erro. Tente mais tarde.";
    public static final String RESPOSTA_INVALIDA = "Resposta inesperada do servidor.";

    private MensagensErro() {
    }

    /** Texto padrão para um código HTTP de erro. */
    public static String paraCodigo(int status) {
        if (status == 400 || status == 422) {
            return DADOS_INVALIDOS;
        }
        if (status == 401 || status == 403) {
            return SESSAO_EXPIRADA;
        }
        if (status == 404) {
            return "Endereço não encontrado no servidor (HTTP 404).";
        }
        if (status == 409) {
            return NOME_EXISTE;
        }
        if (status >= 500) {
            return ERRO_SERVIDOR;
        }
        return "Erro inesperado do servidor (HTTP " + status + ").";
    }
}
