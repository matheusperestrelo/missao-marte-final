package missaomarte.domain;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Onde a missão acontece. Cada cenário muda uma regra do movimento; Marte é o
 * clássico, sem nenhuma mudança. As regras ficam aqui e na {@link Missao}; a
 * aparência (fundo e terreno) é decidida na camada de apresentação.
 */
public enum Cenario {

    MARTE("Marte", "O clássico: terreno vermelho, sem surpresas.", 0, false, false),
    DESERTO("Deserto de Sóis Gêmeos",
            "A cada 4 turnos uma ventania empurra a nave uma casa para leste.", 4, false, false),
    GELO("Planeta Gelado",
            "Gelo escorregadio: a cada movimento a nave desliza uma casa a mais.", 0, true, false),
    FORTALEZA("Fortaleza Orbital",
            "Corredores entre pilares de aço: nada atravessa os pilares.", 0, false, true);

    /** Para onde a ventania do deserto empurra. */
    public static final Direcao DIRECAO_VENTANIA = Direcao.DIREITA;

    private final String nome;
    private final String descricao;
    private final int ventaniaACada;
    private final boolean escorregadio;
    private final boolean pilares;

    Cenario(String nome, String descricao, int ventaniaACada, boolean escorregadio, boolean pilares) {
        this.nome = nome;
        this.descricao = descricao;
        this.ventaniaACada = ventaniaACada;
        this.escorregadio = escorregadio;
        this.pilares = pilares;
    }

    public String nome() {
        return nome;
    }

    public String descricao() {
        return descricao;
    }

    /** Intervalo da ventania em turnos; 0 quando o cenário não tem vento. */
    public int ventaniaACada() {
        return ventaniaACada;
    }

    public boolean escorregadio() {
        return escorregadio;
    }

    /**
     * Pilares do mapa: as células em que x e y são pares e diferentes de zero. As
     * linhas e colunas ímpares (e as do zero) ficam livres, então todo o mapa
     * continua alcançável. Vazio nos cenários sem pilares.
     */
    public Set<Posicao> pilares(int tamanho) {
        if (!pilares) {
            return Collections.emptySet();
        }
        Set<Posicao> resultado = new LinkedHashSet<>();
        for (int y = -tamanho; y <= tamanho; y++) {
            for (int x = -tamanho; x <= tamanho; x++) {
                if (x != 0 && y != 0 && x % 2 == 0 && y % 2 == 0) {
                    resultado.add(new Posicao(x, y));
                }
            }
        }
        return Collections.unmodifiableSet(resultado);
    }

    /** Mapa do tamanho dado, já com os pilares do cenário. */
    public Mapa criarMapa(int tamanho) {
        return new Mapa(tamanho, pilares(tamanho));
    }

    @Override
    public String toString() {
        return nome;
    }
}
