package missaomarte.application;

/**
 * Estado numérico da partida e carga defensiva. A sessão é a única responsável
 * por alterar o placar; os demais componentes consultam seus getters.
 */
public final class Placar {

    private int pontos;
    private int movimentos;
    private boolean escudoCarregado;

    public Placar(int pontosIniciais) {
        this.pontos = pontosIniciais;
    }

    void reduzirPonto() {
        pontos--;
    }

    void adicionarPontos(int quantidade) {
        pontos += quantidade;
    }

    void registrarMovimento() {
        movimentos++;
    }

    void carregarEscudo() {
        escudoCarregado = true;
    }

    /** Consome a carga uma única vez. Retorna false quando não há proteção. */
    boolean consumirEscudo() {
        if (!escudoCarregado) {
            return false;
        }
        escudoCarregado = false;
        return true;
    }

    public int getPontos() {
        return pontos;
    }

    public int getMovimentos() {
        return movimentos;
    }

    public boolean isEscudoCarregado() {
        return escudoCarregado;
    }
}
