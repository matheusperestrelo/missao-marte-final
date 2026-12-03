package missaomarte.gdx.visual;

import missaomarte.domain.Cenario;
import missaomarte.gdx.catalogo.Imagem;

/** Aparência de cada cenário: o fundo da tela e o piso das células. Sem libGDX. */
public final class VisualCenario {

    private VisualCenario() {
    }

    public static Imagem fundo(Cenario cenario) {
        switch (cenario) {
            case DESERTO:
                return Imagem.FUNDO_DESERTO;
            case GELO:
                return Imagem.FUNDO_GELO;
            case FORTALEZA:
                return Imagem.FUNDO_FORTALEZA;
            case MARTE:
            default:
                return Imagem.FUNDO;
        }
    }

    public static Imagem terreno(Cenario cenario) {
        switch (cenario) {
            case DESERTO:
                return Imagem.TERRENO_DESERTO;
            case GELO:
                return Imagem.TERRENO_GELO;
            case FORTALEZA:
                return Imagem.TERRENO_FORTALEZA;
            case MARTE:
            default:
                return Imagem.TERRENO;
        }
    }
}
