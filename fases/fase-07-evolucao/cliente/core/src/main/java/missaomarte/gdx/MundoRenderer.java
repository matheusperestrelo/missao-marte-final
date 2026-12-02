package missaomarte.gdx;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import missaomarte.domain.ElementoMapa;
import missaomarte.domain.Missao;
import missaomarte.domain.Orientado;
import missaomarte.domain.Posicao;
import missaomarte.domain.TipoElemento;
import missaomarte.gdx.catalogo.Imagem;
import missaomarte.gdx.visual.DirecaoVisual;
import missaomarte.gdx.visual.EfeitosPartida;
import missaomarte.gdx.visual.MovimentoSuave;
import missaomarte.gdx.visual.PosicaoVisual;
import missaomarte.gdx.visual.RelogioAnimacao;
import missaomarte.gdx.visual.VisualCenario;

/**
 * Desenha o mapa da partida: terreno, elementos e nave. Só desenha; a decisão de
 * quadro e de rotação vem do {@link RelogioAnimacao} e da {@link DirecaoVisual}.
 * O batch precisa estar entre {@code begin()} e {@code end()}.
 */
public class MundoRenderer {

    private final Recursos recursos;
    private final MapaGeometria geometria;

    public MundoRenderer(Recursos recursos, MapaGeometria geometria) {
        this.recursos = recursos;
        this.geometria = geometria;
    }

    public void desenhar(SpriteBatch batch, Missao missao, MovimentoSuave movimento,
                          RelogioAnimacao relogio, DirecaoVisual direcao, EfeitosPartida efeitos) {
        float lado = geometria.lado();
        int n = geometria.celulasPorLado();
        Imagem terreno = VisualCenario.terreno(missao.getCenario());
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                batch.draw(recursos.quadro(terreno, 0),
                        geometria.origemX() + i * lado, geometria.origemY() + j * lado, lado, lado);
            }
        }
        for (Posicao pilar : missao.getMapa().getBloqueios()) {
            batch.draw(recursos.quadro(Imagem.PILAR, 0), geometria.x(pilar.x()), geometria.y(pilar.y()), lado, lado);
        }
        ElementoMapa nave = null;
        for (ElementoMapa elemento : emOrdemDeDesenho(missao)) {
            if (elemento.tipo() == TipoElemento.NAVE) {
                nave = elemento;
            } else {
                // Quem tem sentido de deslocamento (patrulheiro) aparece virado para ele.
                float graus = elemento instanceof Orientado orientado ? DirecaoVisual.graus(orientado.direcao()) : 0f;
                desenharElemento(batch, Imagem.doSimbolo(elemento.simbolo()), elemento, movimento, relogio, graus);
            }
        }
        if (nave != null && efeitos.naveVisivel()) {
            // Propulsor atrás da nave, girando junto com ela.
            desenharElemento(batch, Imagem.PROPULSOR, nave, movimento, relogio, direcao.graus());
            desenharElemento(batch, Imagem.NAVE, nave, movimento, relogio, direcao.graus());
        }
        // Explosão por cima de tudo, na célula da colisão (não segue a nave).
        efeitos.explosao().ifPresent(celula -> batch.draw(
                recursos.quadro(Imagem.EXPLOSAO, efeitos.quadroExplosao()),
                geometria.x(celula.x()), geometria.y(celula.y()), lado, lado));
    }

    // Base primeiro; a nave é desenhada por último, fora deste laço.
    private static List<ElementoMapa> emOrdemDeDesenho(Missao missao) {
        List<ElementoMapa> ordem = new ArrayList<>(missao.elementos());
        ordem.sort((a, b) -> Integer.compare(camada(a.tipo()), camada(b.tipo())));
        return ordem;
    }

    private static int camada(TipoElemento tipo) {
        if (tipo == TipoElemento.BASE) {
            return 0;
        }
        return tipo == TipoElemento.NAVE ? 2 : 1;
    }

    private void desenharElemento(SpriteBatch batch, Imagem imagem, ElementoMapa elemento,
                                  MovimentoSuave movimento, RelogioAnimacao relogio, float graus) {
        int quadro = imagem.emLaco() ? relogio.quadroEmLaco(imagem.quadros(), RelogioAnimacao.LACO) : 0;
        TextureRegion regiao = recursos.quadro(imagem, quadro);
        float lado = geometria.lado();
        PosicaoVisual visual = movimento.posicao(elemento);
        float x = geometria.x(visual.x());
        float y = geometria.y(visual.y());
        batch.draw(regiao, x, y, lado / 2f, lado / 2f, lado, lado, 1f, 1f, graus);
    }
}
