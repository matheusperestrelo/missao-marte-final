package missaomarte.domain;

public abstract class Passageiro implements ElementoMapa {

    private final String nome;
    private Posicao posicao;

    protected Passageiro(String nome, Posicao posicao) {
        this.nome = nome;
        this.posicao = posicao;
    }

    public String getNome() {
        return nome;
    }

    @Override
    public Posicao posicao() {
        return posicao;
    }

    /** Volta ao mapa em outra célula (depois de ser levado pelo pirata). */
    void reposicionar(Posicao nova) {
        this.posicao = nova;
    }

    public abstract int pontuacao();

    @Override
    public abstract TipoElemento tipo();
}
