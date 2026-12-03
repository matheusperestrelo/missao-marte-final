package missaomarte.gdx;

/** Formata as opções do menu ("1 - Jogar") para a tela inicial. Sem libGDX. */
public final class TextoMenu {

    private static final String SEPARADOR = " - ";

    private TextoMenu() {
    }

    /** A tecla de atalho: o que vem antes de " - " ("1"). */
    public static String atalho(String opcao) {
        int i = opcao.indexOf(SEPARADOR);
        return i < 0 ? "" : opcao.substring(0, i).trim();
    }

    /** O nome da opção em maiúsculas, sem o atalho ("JOGAR"). */
    public static String rotulo(String opcao) {
        int i = opcao.indexOf(SEPARADOR);
        String nome = i < 0 ? opcao : opcao.substring(i + SEPARADOR.length());
        return nome.trim().toUpperCase(java.util.Locale.ROOT);
    }
}
