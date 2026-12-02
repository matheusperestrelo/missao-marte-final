package missaomarte.gdx;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import missaomarte.application.Dificuldade;
import missaomarte.domain.Cenario;

/**
 * Formulário da tela Nova partida, sem libGDX: primeiro o nome do piloto
 * (até 20 caracteres) e depois a dificuldade (setas cima/baixo) e o cenário
 * (setas esquerda/direita), escolhidos na mesma etapa.
 * O nome vazio vira "Piloto Anônimo" na {@code GameSession}, não aqui.
 *
 * No modo logado o nome é o da conta: o formulário começa direto na
 * dificuldade e o nome não pode ser editado.
 */
public class FormularioNovaPartida {

    public static final int MAX_NOME = 20;

    public enum Etapa { NOME, DIFICULDADE }

    private static final List<Dificuldade> OPCOES = Collections.unmodifiableList(Arrays.asList(Dificuldade.values()));
    private static final List<Cenario> CENARIOS = Collections.unmodifiableList(Arrays.asList(Cenario.values()));

    private final StringBuilder nome = new StringBuilder();
    private final boolean nomeDaConta;
    private Etapa etapa = Etapa.NOME;
    private int selecionada = 0; // começa em FACIL
    private int cenario = 0; // começa em MARTE, o clássico

    /** Modo convidado: o jogador digita o nome. */
    public FormularioNovaPartida() {
        this(Optional.empty());
    }

    /** Com o nome da conta, pula a etapa do nome. */
    public FormularioNovaPartida(Optional<String> nomeConta) {
        this.nomeDaConta = nomeConta.isPresent();
        nomeConta.ifPresent(n -> {
            nome.append(n);
            etapa = Etapa.DIFICULDADE;
        });
    }

    /** Caractere digitado; só vale na etapa do nome, e ignora controle e o que passar de 20. */
    public void caractere(char c) {
        if (etapa != Etapa.NOME || nome.length() >= MAX_NOME) {
            return;
        }
        if (Character.isISOControl(c) || Character.isSurrogate(c)) {
            return;
        }
        nome.append(c);
    }

    /**
     * Texto vindo da caixa nativa: substitui o nome aplicando as regras de {@link #caractere(char)}
     * a cada char (sem controle, até 20). Sem efeito quando o nome é o da conta.
     */
    public void definirNome(String texto) {
        if (nomeDaConta) {
            return;
        }
        nome.setLength(0);
        if (texto == null) {
            return;
        }
        for (char c : texto.toCharArray()) {
            if (nome.length() >= MAX_NOME) {
                break;
            }
            if (Character.isISOControl(c) || Character.isSurrogate(c)) {
                continue;
            }
            nome.append(c);
        }
    }

    /** Toque na dificuldade: passa para a próxima, voltando à primeira depois da última. */
    public void proximaDificuldade() {
        selecionada = (selecionada + 1) % OPCOES.size();
    }

    /** Seta para a direita (ou toque no cenário): próximo cenário, voltando ao primeiro. */
    public void proximoCenario() {
        if (etapa == Etapa.DIFICULDADE) {
            cenario = (cenario + 1) % CENARIOS.size();
        }
    }

    /** Seta para a esquerda: cenário anterior, indo ao último a partir do primeiro. */
    public void cenarioAnterior() {
        if (etapa == Etapa.DIFICULDADE) {
            cenario = (cenario + CENARIOS.size() - 1) % CENARIOS.size();
        }
    }

    /** Toque em Começar: o mesmo resultado do Enter na etapa da dificuldade, em qualquer etapa. */
    public ResultadoFormulario comecar() {
        return ResultadoFormulario.INICIAR;
    }

    /** Backspace: apaga o último caractere do nome, se houver. */
    public void apagar() {
        if (etapa == Etapa.NOME && nome.length() > 0) {
            nome.setLength(nome.length() - 1);
        }
    }

    public void cima() {
        if (etapa == Etapa.DIFICULDADE && selecionada > 0) {
            selecionada--;
        }
    }

    public void baixo() {
        if (etapa == Etapa.DIFICULDADE && selecionada < OPCOES.size() - 1) {
            selecionada++;
        }
    }

    public ResultadoFormulario enter() {
        if (etapa == Etapa.NOME) {
            etapa = Etapa.DIFICULDADE;
            return ResultadoFormulario.CONTINUA;
        }
        return ResultadoFormulario.INICIAR;
    }

    public ResultadoFormulario esc() {
        if (etapa == Etapa.DIFICULDADE && !nomeDaConta) {
            etapa = Etapa.NOME;
            return ResultadoFormulario.CONTINUA;
        }
        return ResultadoFormulario.VOLTAR_MENU;
    }

    /** Verdadeiro quando o nome é o da conta logada (não editável). */
    public boolean nomeDaConta() {
        return nomeDaConta;
    }

    public Etapa etapa() {
        return etapa;
    }

    public String nome() {
        return nome.toString();
    }

    public List<Dificuldade> opcoes() {
        return OPCOES;
    }

    public Dificuldade selecionada() {
        return OPCOES.get(selecionada);
    }

    public List<Cenario> cenarios() {
        return CENARIOS;
    }

    public Cenario cenario() {
        return CENARIOS.get(cenario);
    }
}
