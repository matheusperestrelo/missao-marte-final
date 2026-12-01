package missaomarte.android;

import java.io.File;
import java.time.Clock;
import java.util.Random;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;

import missaomarte.application.MissaoFactory;
import missaomarte.application.ranking.RankingService;
import missaomarte.application.servidor.ServidorDoJogo;
import missaomarte.gdx.MissaoMarteGame;
import missaomarte.gdx.ModoEntrada;
import missaomarte.gdx.rede.ServidorHttp;
import missaomarte.gdx.visual.Semente;
import missaomarte.infrastructure.ranking.FileRankingRepository;

/** Raiz de composição do Android: monta as mesmas dependências do desktop. */
public class AndroidLauncher extends AndroidApplication {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Random random = Semente.random(null, msg -> { });
        Clock clock = Clock.systemDefaultZone();
        MissaoFactory fabrica = new MissaoFactory(random);
        RankingService ranking = new RankingService(
                new FileRankingRepository(new File(getFilesDir(), "ranking.json").toPath()), clock);
        ServidorDoJogo servidor = new ServidorHttp(BuildConfig.SERVIDOR_PADRAO);

        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;

        initialize(new MissaoMarteGame(fabrica, random, clock, ranking, servidor, ModoEntrada.TOQUE), config);
    }
}
