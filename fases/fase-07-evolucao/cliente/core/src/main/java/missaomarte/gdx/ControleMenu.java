package missaomarte.gdx;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import missaomarte.application.ranking.RankingException;
import missaomarte.application.ranking.RankingService;

/**
 * Navegação do Menu, sem libGDX. As opções dependem do modo:
 * <ul>
 *   <li>convidado: 1 Jogar, 2 Ranking local, 3 Limpar local (com confirmação),
 *       4 Entrar/criar conta, 5 Sair;</li>
 *   <li>logado: 1 Jogar, 2 Ranking global, 3 Sair da conta, 4 Sair.</li>
 * </ul>
 * A tela só converte o evento do teclado em chamada e executa o comando devolvido.
 */
public class ControleMenu {

    public static final String PERGUNTA_LIMPAR = "Limpar o ranking? S confirma, N ou Esc cancela";
    public static final String RANKING_LIMPO = "Ranking limpo.";
    public static final String CANCELADO = "Operação cancelada.";
    public static final String ERRO_AO_LIMPAR = "Não foi possível limpar o ranking: ";
    public static final String SAIU_DA_CONTA = "Você saiu da conta. Modo convidado.";

    public static final List<String> OPCOES_CONVIDADO = Collections.unmodifiableList(Arrays.asList(
            "1 - Jogar", "2 - Ranking local", "3 - Limpar ranking local", "4 - Entrar / criar conta", "5 - Sair"));
    public static final List<String> OPCOES_LOGADO = Collections.unmodifiableList(Arrays.asList(
            "1 - Jogar", "2 - Ranking global", "3 - Sair da conta", "4 - Sair"));

    private enum Estado { NORMAL, CONFIRMANDO_LIMPEZA }

    private final RankingService ranking;
    private final ContaAtual conta;
    private Estado estado = Estado.NORMAL;
    private String mensagem;
    private int selecionada;

    /** Menu sempre em modo convidado. */
    public ControleMenu(RankingService ranking) {
        this(ranking, new ContaAtual());
    }

    public ControleMenu(RankingService ranking, ContaAtual conta) {
        this.ranking = ranking;
        this.conta = conta;
    }

    /** Tecla de caractere (letra, número). Devolve o comando que o jogo deve executar. */
    public ComandoMenu caractere(char c) {
        // Qualquer tecla apaga a mensagem anterior e depois conta como tecla normal.
        mensagem = null;
        if (estado == Estado.CONFIRMANDO_LIMPEZA) {
            tratarConfirmacao(c);
            return ComandoMenu.NADA;
        }
        if (c >= '1' && c <= ultimaOpcao()) {
            selecionada = c - '1';
        }
        return conta.logado() ? logado(c) : convidado(c);
    }

    private ComandoMenu convidado(char c) {
        switch (c) {
            case '1':
                return ComandoMenu.NOVA_PARTIDA;
            case '2':
                return ComandoMenu.RANKING;
            case '3':
                estado = Estado.CONFIRMANDO_LIMPEZA;
                return ComandoMenu.NADA;
            case '4':
                return ComandoMenu.ENTRAR_CONTA;
            case '5':
                return ComandoMenu.SAIR;
            default:
                return ComandoMenu.NADA;
        }
    }

    private ComandoMenu logado(char c) {
        switch (c) {
            case '1':
                return ComandoMenu.NOVA_PARTIDA;
            case '2':
                return ComandoMenu.RANKING_GLOBAL;
            case '3':
                conta.sair();
                mensagem = SAIU_DA_CONTA;
                return ComandoMenu.NADA;
            case '4':
                return ComandoMenu.SAIR;
            default:
                return ComandoMenu.NADA;
        }
    }

    /** Tecla Esc: cancela a confirmação; fora dela só apaga a mensagem. */
    public ComandoMenu esc() {
        mensagem = null;
        if (estado == Estado.CONFIRMANDO_LIMPEZA) {
            cancelar();
        }
        return ComandoMenu.NADA;
    }

    /**
     * Botão Voltar do Android: na confirmação cancela (como o Esc); fora dela pede para sair.
     * O {@link #esc()} do teclado não muda.
     */
    public ComandoMenu voltar() {
        if (estado == Estado.CONFIRMANDO_LIMPEZA) {
            return esc();
        }
        mensagem = null;
        return ComandoMenu.SAIR;
    }

    /** Seta para cima: opção anterior, dando a volta. Parada durante a confirmação. */
    public void cima() {
        if (!confirmando()) {
            int n = opcoes().size();
            selecionada = (selecionada() + n - 1) % n;
        }
    }

    /** Seta para baixo: próxima opção, dando a volta. Parada durante a confirmação. */
    public void baixo() {
        if (!confirmando()) {
            selecionada = (selecionada() + 1) % opcoes().size();
        }
    }

    /** Enter: executa a opção destacada, como a tecla do número. Na confirmação, não faz nada. */
    public ComandoMenu confirmar() {
        if (confirmando()) {
            return ComandoMenu.NADA;
        }
        return caractere((char) ('1' + selecionada()));
    }

    /** Índice da opção destacada (0 = primeira); se a lista encolheu, fica na última. */
    public int selecionada() {
        return Math.min(selecionada, opcoes().size() - 1);
    }

    /** Opções do modo atual, na ordem das teclas. */
    public List<String> opcoes() {
        return conta.logado() ? OPCOES_LOGADO : OPCOES_CONVIDADO;
    }

    /** Linha de status do modo: "Logado como X" ou "Modo convidado". */
    public String modo() {
        return conta.nome().map(n -> "Logado como " + n).orElse("Modo convidado");
    }

    /** Maior tecla de opção válida no modo atual ('5' convidado, '4' logado). */
    public char ultimaOpcao() {
        return (char) ('0' + opcoes().size());
    }

    public boolean confirmando() {
        return estado == Estado.CONFIRMANDO_LIMPEZA;
    }

    public Optional<String> mensagem() {
        return Optional.ofNullable(mensagem);
    }

    private void tratarConfirmacao(char c) {
        char minuscula = Character.toLowerCase(c);
        if (minuscula == 's') {
            estado = Estado.NORMAL;
            try {
                ranking.limpar();
                mensagem = RANKING_LIMPO;
            } catch (RankingException e) {
                mensagem = ERRO_AO_LIMPAR + e.getMessage();
            }
        } else if (minuscula == 'n') {
            cancelar();
        }
        // Qualquer outra tecla é ignorada enquanto a pergunta está aberta.
    }

    private void cancelar() {
        estado = Estado.NORMAL;
        mensagem = CANCELADO;
    }
}
