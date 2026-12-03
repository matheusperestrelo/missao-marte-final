package missaomarte.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;

public class Missao {

    private final Mapa mapa;
    private final Nave nave;
    private final Cenario cenario;
    private final Base base = new Base();
    private final List<Passageiro> passageirosNoMapa = new ArrayList<>();
    private final List<Passageiro> entregues = new ArrayList<>();
    // Todos os perigos, na ordem em que entraram (é a ordem em que agem no turno).
    private final List<Perigo> perigos = new ArrayList<>();
    private Escudo escudo;
    private int total;

    public Missao(Mapa mapa, Nave nave) {
        this(mapa, nave, Cenario.MARTE);
    }

    public Missao(Mapa mapa, Nave nave, Cenario cenario) {
        this.mapa = mapa;
        this.nave = nave;
        this.cenario = cenario == null ? Cenario.MARTE : cenario;
    }

    public Cenario getCenario() {
        return cenario;
    }

    /**
     * Move a nave pela regra do cenário: uma casa e, no gelo, mais uma deslizando
     * se der. Só a célula final conta (embarque, escudo e colisão). Devolve as
     * casas andadas (0 quando bateu na borda ou num pilar).
     */
    public int moverNave(Direcao direcao) {
        if (!nave.mover(direcao, mapa)) {
            return 0;
        }
        if (cenario.escorregadio() && nave.mover(direcao, mapa)) {
            return 2;
        }
        return 1;
    }

    /** Ventania: empurra a nave uma casa no sentido do vento, se der. */
    public boolean empurrarNave() {
        return nave.mover(Cenario.DIRECAO_VENTANIA, mapa);
    }

    public Mapa getMapa() {
        return mapa;
    }

    public Nave getNave() {
        return nave;
    }

    public void adicionarPassageiro(Passageiro passageiro) {
        passageirosNoMapa.add(passageiro);
        total++;
    }

    public void adicionarAsteroide(Asteroide asteroide) {
        adicionarPerigo(asteroide);
    }

    public void adicionarInimigo(Inimigo inimigo) {
        adicionarPerigo(inimigo);
    }

    public void adicionarPerigo(Perigo perigo) {
        if (perigo == null) throw new IllegalArgumentException("perigo não pode ser nulo");
        perigos.add(perigo);
    }

    /** Adiciona o único escudo da missão em uma célula livre do mapa. */
    public void adicionarEscudo(Escudo escudo) {
        if (escudo == null) throw new IllegalArgumentException("escudo não pode ser nulo");
        if (!mapa.transitavel(escudo.posicao()) || estaOcupada(escudo.posicao())) {
            throw new IllegalArgumentException("posição do escudo inválida ou ocupada");
        }
        if (this.escudo != null) throw new IllegalStateException("a missão já possui um escudo");
        this.escudo = escudo;
    }

    /** Coleta e remove o escudo quando a nave ocupa a mesma célula. */
    public boolean coletarEscudoNaPosicaoDaNave() {
        if (escudo == null || !escudo.posicao().equals(nave.posicao())) return false;
        escudo = null;
        return true;
    }

    public boolean estaOcupada(Posicao posicao) {
        return elementos().stream()
                .anyMatch(e -> e != base && e.posicao().equals(posicao));
    }

    public Passageiro passageiroNaPosicaoDaNave() {
        for (Passageiro passageiro : passageirosNoMapa) {
            if (passageiro.posicao().equals(nave.posicao())) {
                return passageiro;
            }
        }
        return null;
    }

    public boolean embarcar(Passageiro passageiro) {
        if (!passageirosNoMapa.contains(passageiro) || !nave.embarcar(passageiro)) {
            return false;
        }
        passageirosNoMapa.remove(passageiro);
        return true;
    }

    public int desembarcarNaBase() {
        if (!nave.posicao().equals(base.posicao())) {
            return 0;
        }
        List<Passageiro> desembarcados = nave.desembarcarTodos();
        entregues.addAll(desembarcados);
        return desembarcados.size();
    }

    /**
     * Cada perigo age uma vez, na ordem em que entrou na missão. Só quem anda ao
     * acaso consome o sorteio, então asteroides não mudam a sequência aleatória.
     */
    public void moverInimigos(Supplier<Direcao> direcoes) {
        for (Perigo perigo : perigos) {
            perigo.agir(new ContextoTurno(mapa, nave.posicao(), direcoes));
        }
    }

    public boolean haColisao() {
        return !perigosNaPosicaoDaNave().isEmpty();
    }

    /** Perigos na célula da nave, na ordem da missão. */
    public List<Perigo> perigosNaPosicaoDaNave() {
        List<Perigo> encontrados = new ArrayList<>();
        for (Perigo perigo : perigos) {
            if (perigo.colideCom(nave.posicao())) {
                encontrados.add(perigo);
            }
        }
        return Collections.unmodifiableList(encontrados);
    }

    /** Há na célula da nave algum perigo cujo efeito é o pedido. */
    public boolean haColisao(EfeitoColisao efeito) {
        return perigosNaPosicaoDaNave().stream().anyMatch(p -> p.efeito() == efeito);
    }

    /**
     * O pirata da célula da nave leva o último passageiro embarcado: o passageiro
     * volta ao mapa numa célula livre e o pirata foge para outra. Vazio quando não
     * há pirata, a nave está vazia ou não sobra célula livre. {@code sorteio} recebe
     * a quantidade de opções e devolve um índice (por exemplo, {@code random::nextInt}).
     */
    public Optional<Passageiro> sofrerRoubo(IntUnaryOperator sorteio) {
        Optional<Pirata> pirata = piratasNaPosicaoDaNave().stream().findFirst();
        if (pirata.isEmpty() || nave.getABordo().isEmpty()) {
            return Optional.empty();
        }
        List<Posicao> livres = celulasLivres();
        if (livres.size() < 2) {
            return Optional.empty();
        }
        Passageiro roubado = nave.perderUltimoPassageiro();
        roubado.reposicionar(livres.remove(sorteio.applyAsInt(livres.size())));
        passageirosNoMapa.add(roubado);
        pirata.get().fugirPara(livres.get(sorteio.applyAsInt(livres.size())));
        return Optional.of(roubado);
    }

    /** O pirata da célula da nave foge sem levar ninguém (o escudo o repeliu). */
    public void repelirPirata(IntUnaryOperator sorteio) {
        Optional<Pirata> pirata = piratasNaPosicaoDaNave().stream().findFirst();
        List<Posicao> livres = celulasLivres();
        if (pirata.isPresent() && !livres.isEmpty()) {
            pirata.get().fugirPara(livres.get(sorteio.applyAsInt(livres.size())));
        }
    }

    private List<Pirata> piratasNaPosicaoDaNave() {
        List<Pirata> piratas = new ArrayList<>();
        for (Perigo perigo : perigosNaPosicaoDaNave()) {
            if (perigo instanceof Pirata pirata) {
                piratas.add(pirata);
            }
        }
        return piratas;
    }

    /** Células do mapa fora da base e sem nenhum elemento, em ordem de linha e coluna. */
    public List<Posicao> celulasLivres() {
        List<Posicao> livres = new ArrayList<>();
        for (int y = mapa.getMin(); y <= mapa.getMax(); y++) {
            for (int x = mapa.getMin(); x <= mapa.getMax(); x++) {
                Posicao candidata = new Posicao(x, y);
                if (!candidata.equals(base.posicao()) && !candidata.equals(nave.posicao())
                        && !mapa.bloqueada(candidata) && !estaOcupada(candidata)) {
                    livres.add(candidata);
                }
            }
        }
        return livres;
    }

    /** Distância em casas do caçador mais próximo até a nave; vazio se não há caçador. */
    public OptionalInt distanciaDoCacadorMaisProximo() {
        return perigos.stream()
                .filter(p -> p instanceof Cacador)
                .mapToInt(p -> ((Cacador) p).distanciaAte(nave.posicao()))
                .min();
    }

    public int getABordo() {
        return nave.getABordo().size();
    }

    public int getEntregues() {
        return entregues.size();
    }

    public int getRestantes() {
        return passageirosNoMapa.size();
    }

    public int getTotal() {
        return total;
    }

    public boolean todosEntregues() {
        return entregues.size() == total;
    }

    public List<Passageiro> getPassageirosNoMapa() {
        return Collections.unmodifiableList(new ArrayList<>(passageirosNoMapa));
    }

    public List<ElementoMapa> elementos() {
        List<ElementoMapa> elementos = new ArrayList<>();
        elementos.add(nave);
        elementos.addAll(passageirosNoMapa);
        elementos.addAll(perigos);
        if (escudo != null) elementos.add(escudo);
        elementos.add(base);
        return Collections.unmodifiableList(new ArrayList<>(elementos));
    }
}
