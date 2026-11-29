package missaomarte.gdx.telas;

import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

import missaomarte.application.ResumoPartida;
import missaomarte.gdx.ControleRankingGlobal;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.TelaBase;
import missaomarte.gdx.TextosRanking;
import missaomarte.gdx.TextosRankingGlobal;

/**
 * Top 10 global, carregado do servidor. Mostra carregando, pronto ou erro;
 * depois de uma vitória logada, mostra também o resumo e se entrou no Top 10.
 * R tenta de novo depois de um erro; Enter ou Esc voltam ao Menu.
 */
public class TelaRankingGlobal extends TelaBase {

    private final ControleRankingGlobal controle;
    private final Optional<ResumoPartida> resumo;
    private final Optional<Integer> posicao;

    public TelaRankingGlobal(MissaoMarteGame game, Optional<ResumoPartida> resumo, Optional<Integer> posicao) {
        super(game);
        this.controle = new ControleRankingGlobal(game.getServidor(), game.getConta());
        this.resumo = resumo;
        this.posicao = posicao;
    }

    @Override
    public void show() {
        super.show();
        controle.carregar();
    }

    @Override
    protected InputProcessor entrada() {
        return new InputAdapter() {
            @Override
            public boolean keyDown(int keycode) {
                if (!ativa()) {
                    return false;
                }
                if (keycode == Keys.ENTER || keycode == Keys.NUMPAD_ENTER || keycode == Keys.ESCAPE) {
                    game.irParaMenu();
                    return true;
                }
                if (keycode == Keys.R) {
                    controle.tentarDeNovo();
                    return true;
                }
                return false;
            }
        };
    }

    @Override
    protected void desenhar(float delta) {
        desenharFundo();
        game.getBatch().begin();
        float y = 570;
        if (resumo.isPresent()) {
            List<String> linhas = TextosRanking.resumo(resumo.get(), posicao.isPresent());
            for (String linha : linhas.subList(0, linhas.size() - 1)) {
                y -= escrever(linha, 20, y, 760, Align.left, Color.WHITE, 1.1f) + 6;
            }
            String top = posicao.map(p -> "Parabéns! Você está em " + p + "º no Top 10 global!")
                    .orElse("Sua pontuação não entrou no Top 10 global.");
            y -= escrever(top, 20, y, 760, Align.left, posicao.isPresent() ? Color.GREEN : Color.ORANGE, 1.1f) + 16;
        }
        y -= escrever("Ranking global (Top 10)", 20, y, 760, Align.left, Color.WHITE, 1.8f) + 14;

        switch (controle.estado()) {
            case CARREGANDO:
                escrever(ControleRankingGlobal.CARREGANDO, 20, y, 760, Align.left, Color.CYAN, 1.1f);
                break;
            case PRONTO:
                for (String linha : TextosRankingGlobal.linhas(controle.linhas(), ZoneId.systemDefault())) {
                    y -= escrever(linha, 20, y, 760, Align.left, Color.LIGHT_GRAY, 1f) + 8;
                }
                break;
            case ERRO:
                y -= escrever(controle.erro().orElse(""), 20, y, 760, Align.left, Color.ORANGE, 1.1f) + 10;
                escrever("R tenta de novo", 20, y, 760, Align.left, Color.GRAY, 1f);
                break;
            case SESSAO_EXPIRADA:
            default:
                escrever(ControleRankingGlobal.SESSAO_EXPIRADA, 20, y, 760, Align.left, Color.ORANGE, 1.1f);
                break;
        }
        escrever("Enter ou Esc volta ao Menu", 20, 30, 760, Align.left, Color.GRAY, 1f);
        game.getBatch().end();
    }
}
