package missaomarte.lwjgl3;

import java.nio.file.Paths;
import java.time.Clock;
import java.util.Random;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;

import missaomarte.application.MissaoFactory;
import missaomarte.application.ranking.RankingService;
import missaomarte.application.servidor.ServidorDoJogo;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.rede.ServidorHttp;
import missaomarte.gdx.visual.Semente;
import missaomarte.infrastructure.ranking.FileRankingRepository;

/** Raiz de composição do desktop: cria as dependências e abre a janela. */
public class Lwjgl3Launcher {

    static final String ENDERECO_PADRAO = "http://localhost:8080";

    public static void main(String[] args) {
        Random random = Semente.random(
                System.getProperty("missaomarte.semente"), msg -> System.err.println(msg));
        Clock clock = Clock.systemDefaultZone();
        MissaoFactory fabrica = new MissaoFactory(random);
        RankingService ranking = new RankingService(
                new FileRankingRepository(Paths.get("ranking.json")), clock);
        // Endereço do servidor: -Dmissaomarte.servidor=http://outro:8080 (padrão: localhost:8080).
        String endereco = System.getProperty("missaomarte.servidor", ENDERECO_PADRAO);
        ServidorDoJogo servidor = new ServidorHttp(endereco);

        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Missão Marte Unifor");
        config.setWindowedMode(MissaoMarteGame.LARGURA, MissaoMarteGame.ALTURA);
        config.useVsync(true);
        config.setForegroundFPS(60);

        new Lwjgl3Application(new MissaoMarteGame(fabrica, random, clock, ranking, servidor), config);
    }
}
