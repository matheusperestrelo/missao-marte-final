package missaomarte.application;

public enum Dificuldade {
    // rótulo, pontos, passageiros, asteroides, inimigos, capacidade, patrulheiros, caçadores, piratas
    FACIL("Fácil", 30, 4, 1, 1, 4, 1, 0, 0),
    MEDIO("Médio", 20, 5, 2, 2, 3, 1, 1, 0),
    DIFICIL("Difícil", 45, 5, 3, 3, 2, 1, 1, 1);

    private final String rotulo;
    private final int pontuacaoInicial;
    private final int passageiros;
    private final int asteroides;
    private final int inimigos;
    private final int capacidadeNave;
    private final int patrulheiros;
    private final int cacadores;
    private final int piratas;

    Dificuldade(String rotulo, int pontuacaoInicial, int passageiros,
                int asteroides, int inimigos, int capacidadeNave,
                int patrulheiros, int cacadores, int piratas) {
        this.rotulo = rotulo;
        this.pontuacaoInicial = pontuacaoInicial;
        this.passageiros = passageiros;
        this.asteroides = asteroides;
        this.inimigos = inimigos;
        this.capacidadeNave = capacidadeNave;
        this.patrulheiros = patrulheiros;
        this.cacadores = cacadores;
        this.piratas = piratas;
    }

    public int pontuacaoInicial() { return pontuacaoInicial; }
    public int passageiros() { return passageiros; }
    public int asteroides() { return asteroides; }
    public int inimigos() { return inimigos; }
    public int capacidadeNave() { return capacidadeNave; }
    public int patrulheiros() { return patrulheiros; }
    public int cacadores() { return cacadores; }
    public int piratas() { return piratas; }

    public static Dificuldade deString(String s) {
        if (s == null) return MEDIO;
        switch (s.trim().toLowerCase()) {
            case "facil":
            case "fácil":
                return FACIL;
            case "dificil":
            case "difícil":
                return DIFICIL;
            default:
                return MEDIO;
        }
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
