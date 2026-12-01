package missaomarte.gdx.visual;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import missaomarte.application.GameSession;
import missaomarte.domain.Missao;

/** Textos e contagens do HUD, lidos da sessão; sem libGDX e sem alterar a sessão. */
public final class TextoHud {

    public static final String RODAPE = "WASD/setas: mover · E: embarcar · Q/Esc: sair";
    public static final int VIDAS_TOTAIS = 3;

    private TextoHud() {
    }

    /** "Pontos: n" e "Tempo: mm:ss". */
    public static List<String> barra(GameSession sessao) {
        return Collections.unmodifiableList(Arrays.asList(
                "Pontos: " + sessao.getPontos(),
                "Tempo: " + tempo(sessao.getDuracaoSegundos())));
    }

    public static int vidasCheias(GameSession sessao) {
        return sessao.getVidas();
    }

    public static int vidasVazias(GameSession sessao) {
        return VIDAS_TOTAIS - sessao.getVidas();
    }

    public static List<String> painel(GameSession sessao) {
        Missao missao = sessao.getMissao();
        return Collections.unmodifiableList(Arrays.asList(
                "Piloto: " + sessao.getPiloto(),
                "Dificuldade: " + sessao.getDificuldade(),
                "Entregues: " + missao.getEntregues() + "/" + missao.getTotal(),
                "Restantes: " + missao.getRestantes(),
                "Movimentos: " + sessao.getMovimentos(),
                "Escudo: " + (sessao.isEscudoCarregado() ? "carregado" : "sem carga")));
    }

    public static int vagasOcupadas(GameSession sessao) {
        return sessao.getMissao().getABordo();
    }

    public static int vagasLivres(GameSession sessao) {
        return sessao.getMissao().getNave().getCapacidade() - vagasOcupadas(sessao);
    }

    public static String tempo(long segundos) {
        return String.format("%02d:%02d", segundos / 60, segundos % 60);
    }
}
