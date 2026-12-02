package missaomarte.gdx.visual;

import java.util.Optional;

import missaomarte.application.Acao;
import missaomarte.domain.Direcao;

/**
 * Para onde a nave aparece virada. Fica na camada {@code gdx}: só o desenho precisa
 * disso, então o {@code domain} não muda. Começa para cima.
 */
public class DirecaoVisual {

    private Direcao direcao = Direcao.CIMA;

    /** Só ações de movimento mudam a direção; embarque, sair e tecla ignorada não. */
    public void registrar(Optional<Acao> acao) {
        if (acao.isPresent() && acao.get().ehMovimento()) {
            direcao = acao.get().direcao();
        }
    }

    /** Rotação anti-horária, em graus, como o {@code SpriteBatch.draw} espera. */
    public float graus() {
        return graus(direcao);
    }

    /** Rotação de um desenho que, sem girar, aponta para cima. */
    public static float graus(Direcao direcao) {
        switch (direcao) {
            case ESQUERDA:
                return 90f;
            case BAIXO:
                return 180f;
            case DIREITA:
                return 270f;
            case CIMA:
            default:
                return 0f;
        }
    }
}
