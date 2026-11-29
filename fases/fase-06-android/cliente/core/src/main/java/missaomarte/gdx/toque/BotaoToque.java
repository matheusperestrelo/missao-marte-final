package missaomarte.gdx.toque;

import missaomarte.application.Acao;

/** Os seis botões da Partida no modo toque e a {@link Acao} de cada um. Sem libGDX. */
public enum BotaoToque {
    CIMA(Acao.CIMA, "Cima"),
    BAIXO(Acao.BAIXO, "Baixo"),
    ESQUERDA(Acao.ESQUERDA, "Esq."),
    DIREITA(Acao.DIREITA, "Dir."),
    EMBARCAR(Acao.EMBARCAR, "Embarcar"),
    ABORTAR(Acao.SAIR, "Abortar");

    private final Acao acao;
    private final String rotulo;

    BotaoToque(Acao acao, String rotulo) {
        this.acao = acao;
        this.rotulo = rotulo;
    }

    public Acao acao() {
        return acao;
    }

    public String rotulo() {
        return rotulo;
    }
}
