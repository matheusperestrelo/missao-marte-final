# Design: fase6-android-build

## Abordagem

A Fase 6 é uma cópia da Fase 5 com quatro acréscimos:

1. **Um módulo `android` opcional.** Ele só entra no `settings.gradle` se
   houver SDK. O `AndroidLauncher` monta as mesmas dependências do
   `Lwjgl3Launcher`.
2. **Um modo toque no `core`,** desligado por padrão. Só o
   `AndroidLauncher` o liga. Ele troca o viewport por um `ExtendViewport`,
   desenha os botões e traduz os toques nas mesmas chamadas que as teclas
   já fazem nos controles sem libGDX (`ControlePartida.tecla`,
   `ControleMenu.caractere`, `FormularioNovaPartida`).
3. **A troca das APIs ausentes na API 26** no `core`.
4. **Três ajustes de configuração no servidor.**

Toda decisão de layout e de tradução fica em classes sem libGDX, com teste.
As telas só convertem as coordenadas do toque e chamam essas classes.

## Componentes afetados

Caminhos relativos a `fases/fase-06-android/`. Sem prefixo, o caminho é
de `cliente/`. `gdx/` é `core/src/main/java/missaomarte/gdx/`.

| Arquivo / módulo | Mudança |
|---|---|
| `cliente/` e `servidor/` | Cópia do que é versionado na Fase 5 (sem `build/`, `bin/`, `.gradle/`, `ranking.json`, `dados/`) |
| `settings.gradle` | Inclui `android` só se `ANDROID_HOME`/`ANDROID_SDK_ROOT` estiver definido ou se o `local.properties` tiver `sdk.dir`. Sem SDK, mostra um aviso (`logger.lifecycle`). Ganha o `pluginManagement` com `google()` |
| `build.gradle` (raiz) | `subprojects { apply plugin: 'java' ... }` passa a ser `configure(subprojects.findAll { it.name != 'android' })`. O plugin `com.android.application` 8.6.x é declarado no `buildscript` ou em `plugins { ... apply false }` |
| `android/build.gradle` (novo) | `namespace`/`applicationId` `missaomarte.android`, `compileSdk`/`targetSdk` 35, `minSdk` 26, Java 17. `sourceSets.main.assets.srcDirs = ['../core/assets']`. Configuração `natives` com `gdx-platform:natives-{armeabi-v7a,arm64-v8a,x86,x86_64}` e a task `copyAndroidNatives` do template do libGDX para `jniLibs`. `buildConfigField "String", "SERVIDOR_PADRAO"` vindo de `-PservidorPadrao` (padrão `http://10.0.2.2:8080`). `lint { abortOnError false; checkReleaseBuilds false }` |
| `android/src/main/AndroidManifest.xml` (novo) | Só `INTERNET`, `screenOrientation="sensorLandscape"`, `configChanges` do template do libGDX e `icon="@mipmap/ic_launcher"` |
| `android/src/debug/AndroidManifest.xml` (novo) | `android:usesCleartextTraffic="true"`, que só vale no debug. O manifesto principal não libera HTTP |
| `android/src/main/java/missaomarte/android/AndroidLauncher.java` (novo) | `AndroidApplication`. Monta `Semente.random(null, …)`, `MissaoFactory`, `RankingService(new FileRankingRepository(new File(getFilesDir(), "ranking.json").toPath()), clock)` e `ServidorHttp(BuildConfig.SERVIDOR_PADRAO)`. Cria o `MissaoMarteGame` com `ModoEntrada.TOQUE` |
| `android/res/mipmap-*/ic_launcher.png` | Gerados pelo `tools` e commitados (mdpi 48, hdpi 72, xhdpi 96, xxhdpi 144, xxxhdpi 192) |
| `tools/…/GeradorIcone.java` (novo) e `GeradorAssets` | Desenham o ícone (a nave sobre fundo escuro) e gravam nas cinco densidades. Teste de existência e dimensões, no padrão de `ImagensAssetsTest` |
| `gdx/ModoEntrada.java` (novo, sem libGDX) | `enum { TECLADO, TOQUE }` |
| `gdx/MissaoMarteGame.java` | Novo construtor com `ModoEntrada`. O de 5 argumentos delega com `TECLADO`, e o `Lwjgl3Launcher` não muda. No `TOQUE`: `ExtendViewport(800, 600)`, `Gdx.input.setCatchKey(Keys.BACK, true)` e `getModo()` |
| `gdx/TelaBase.java` | `resize`: no `TOQUE`, `viewport.update(l, a, false)` seguido da câmera centrada em (400, 300), para o conteúdo de 800×600 ficar no meio e as faixas extras nas laterais. `show()` embrulha o `entrada()` da tela num `ProcessadorToque` quando o modo é `TOQUE`. Helper `paraMundo(screenX, screenY)` via `viewport.unproject` |
| `gdx/toque/LayoutBotoes.java` (novo, sem libGDX) | `calcular(larguraMundo, alturaMundo)` devolve um `Map<BotaoToque, Retangulo>`. O `Retangulo` é um record próprio (x, y, largura, altura, `contem`, `intersecta`). Faixa por lado = `(larguraMundo − 800) / 2`. Se a faixa for ≥ 150, setas em cruz na esquerda e Embarcar/Abortar na direita. Senão, setas no canto inferior esquerdo e Embarcar/Abortar no canto inferior direito, sobre a área do jogo. `botaoEm(x, y)` devolve `Optional<BotaoToque>` |
| `gdx/toque/BotaoToque.java` (novo, sem libGDX) | `enum { CIMA, BAIXO, ESQUERDA, DIREITA, EMBARCAR, ABORTAR }` com `acao()` → `Acao.CIMA`, …, `EMBARCAR`, `SAIR`, e `rotulo()` |
| `gdx/toque/AreasLista.java` (novo, sem libGDX) | Retângulos das linhas de uma lista vertical (x, y do topo, largura, altura da linha, espaçamento) e `indiceEm(x, y)`. É usada pelo desenho e pelo toque do Menu, para que as duas coisas usem as mesmas posições |
| `gdx/toque/ProcessadorToque.java` (novo) | `InputProcessor` que repassa tudo à entrada da tela, inclusive `touchDown`. No `keyDown(BACK)`: se a tela implementa `ReageAoVoltar` (interface nova em `gdx/toque/`), chama `aoVoltar()`; senão, entrega `keyDown(ESCAPE)` |
| `gdx/telas/TelaPartida.java` | No `TOQUE`: desenha os botões (`ShapeRenderer` + rótulo). No `touchDown`, `layout.botaoEm(mundo)` vira `controle.tecla(Optional.of(botao.acao()))`, pelo mesmo caminho do `keyDown` (registrar direção, reagir, abandonar). Com a caixa final visível, o toque vale `Enter` e os botões são ignorados |
| `gdx/telas/TelaMenu.java` | As posições das opções vêm de `AreasLista`. No `touchDown`, o índice tocado vira `controle.caractere((char) ('1' + i))`. Na confirmação, mostra "Sim" e "Não" tocáveis, que viram `caractere('S')` e `caractere('N')`. Implementa `ReageAoVoltar` com `executar(controle.voltar())` |
| `gdx/ControleMenu.java` | Novo `voltar()`: na confirmação, cancela (igual ao `esc()`). Fora dela, devolve `ComandoMenu.SAIR`. O `esc()` atual não muda: a `TelaMenu` implementa `ReageAoVoltar` e chama `voltar()` só no Voltar do Android. O `Esc` do teclado continua no `esc()` |
| `gdx/FormularioNovaPartida.java` | Novos `definirNome(String)`, que aplica as regras de `caractere` a cada char e corta em 20 (e não faz nada se o nome vier da conta), `proximaDificuldade()`, que avança em ciclo, e `comecar()`, que devolve `INICIAR` em qualquer etapa |
| `gdx/telas/TelaNovaPartida.java` | No `TOQUE`: áreas tocáveis para o nome (abre `Gdx.input.getTextInput`, com o resultado passado por `Gdx.app.postRunnable` e descartado se `!ativa()`), para a dificuldade e para o botão Começar |
| `gdx/telas/TelaRanking.java` | No `TOQUE`, o `touchDown` vale `Enter` |
| `core` (vários) | Troca das APIs da API 26 (R2): `List.of(...)` → `Collections.unmodifiableList(Arrays.asList(...))` ou `Collections.emptyList()`; `List.copyOf(x)` → `Collections.unmodifiableList(new ArrayList<>(x))`; `Map.of` → `Collections.unmodifiableMap` de um `EnumMap`/`HashMap`; `isBlank()` → `trim().isEmpty()`; `repeat(n)` → laço com `StringBuilder`; `Optional.isEmpty()` → `!isPresent()`. Os `record` ficam (o D8 do AGP 8 dá suporte a eles) |
| `servidor/src/main/resources/application.properties` | `server.address=${SERVER_ADDRESS:127.0.0.1}`, `server.port=${SERVER_PORT:8080}`, `server.shutdown=graceful`, `spring.lifecycle.timeout-per-shutdown-phase=20s` |
| `servidor/build.gradle` | `bootJar { archiveFileName = 'missao-marte-servidor.jar' }` e `jar { enabled = false }` (sem o `-plain.jar`) |
| `servidor/src/test/…/ConfiguracaoServidorTest.java` (novo) | `@SpringBootTest`. Confere no `Environment` que o padrão de `server.address` é `127.0.0.1`, o de `server.port` é `8080` e `server.shutdown` é `graceful` |
| `README.md` da fase, `docs/fase-06-tutorial.md` e `README.md` da raiz | Documentação (R9) |

## Fluxo

**Toque numa seta na partida:**

```
dedo → Android → ProcessadorToque.touchDown(sx, sy)
     → TelaPartida: mundo = viewport.unproject(sx, sy)
     → LayoutBotoes.botaoEm(mundo) = Optional[CIMA]
     → controle.tecla(Optional.of(Acao.CIMA))   ← o mesmo do keyDown(W)
     → GameSession.jogar(CIMA) → eventos → reagir (som, explosão…)
```

**Voltar do Android:**

```
BACK → ProcessadorToque → tela é ReageAoVoltar? aoVoltar() : keyDown(ESCAPE)
     (Menu: aoVoltar → ControleMenu.voltar() → SAIR fora da confirmação)
```

**Nome por toque:**

```
toque no campo → Gdx.input.getTextInput(listener, "Nome do piloto", nomeAtual, "")
listener.input(texto) → postRunnable → se ativa(): formulario.definirNome(texto)
listener.canceled()   → nada muda
```

**APK:** `./gradlew :android:assembleDebug` gera o
`android/build/outputs/apk/debug/android-debug.apk`. Para instalar:
`adb install -r …`.

## Decisões e alternativas descartadas

- **Decisão:** o modo toque fica no `core` e só o `AndroidLauncher` o liga.
  **Alternativa descartada:** a propriedade `-Dmissaomarte.toque` no
  desktop. O usuário decidiu no alinhamento manter o desktop igual.
- **Decisão:** trocar as APIs da API 26 no código, como pede o escopo, e
  manter os `record`.
  **Alternativa descartada:** confiar só no backport do D8, ou ligar o
  `coreLibraryDesugaring`. O escopo pede a troca explicada, e um código
  sem essas APIs não depende do comportamento do desugaring.
- **Decisão:** `ExtendViewport(800, 600)` com a câmera fixa em (400, 300).
  **Alternativa descartada:** botões sobre o mapa com `FitViewport`. Eles
  cobririam o mapa na maioria dos celulares, e o escopo pede a área extra.
- **Decisão:** faixa mínima de 150 unidades de mundo por lado para tirar os
  botões de cima do jogo. Em 16:9 sobra cerca de 133 e o layout cai nos
  cantos. Em 18:9 sobram 200 e em 19,5:9, 250. Se o implementador achar
  que 16:9 merece faixa, pode baixar o limite para 120 com setas menores,
  registrando nas notas. O teste do R5 precisa cobrir os dois lados do
  limite.
- **Decisão:** `-PservidorPadrao` vira um `BuildConfig`, com padrão
  `http://10.0.2.2:8080`.
  **Alternativa descartada:** tela de configuração com Preferences.
  Cortada por prazo.
- **Decisão:** HTTP sem criptografia por um manifesto em `src/debug`.
  **Alternativa descartada:** `network_security_config` com domínios. É
  mais fino, mas o endereço muda por build e o debug já basta.
- **Decisão:** o Voltar no Menu fecha o jogo por um `ControleMenu.voltar()`
  separado do `esc()`.
  **Alternativa descartada:** mudar o `esc()` para sair. Mudaria o desktop,
  onde o `Esc` no Menu hoje não fecha o jogo.
- **Decisão:** o módulo `android` é excluído pelo `settings.gradle` quando
  não há SDK.
  **Alternativa descartada:** um build separado só para o Android. Ele
  duplicaria a configuração do `core`.

## Riscos e impactos

- **Gate com SDK:** nesta máquina, o `check.sh` roda `clean build` no
  `cliente/` e o módulo `android` entra. Isso deixa o gate mais lento
  (`assembleDebug` e `assembleRelease`, sem lint bloqueante). Se o
  `ANDROID_HOME` não chegar ao shell do gate, o módulo fica de fora sem
  quebrar nada, só com o aviso.
- **Root `subprojects`:** sem o filtro, o `apply plugin: 'java'` conflita
  com o `com.android.application` e o build falha na configuração.
- **Mudança no `domain`:** pela troca de APIs, `Nave` e `Missao` mudam (as
  listas devolvidas). A imutabilidade precisa continuar igual. Se algum
  teste confere `UnsupportedOperationException`, ele tem que continuar
  passando.
- **`TelaBase.resize`:** a câmera centrada em (400, 300) precisa ser
  reaplicada a cada `resize`. Senão, o `ExtendViewport` centraliza na
  metade do mundo estendido e o jogo aparece deslocado.
- **`getTextInput` no Android:** o listener roda fora do ciclo de render.
  Sem o `postRunnable`, ele altera o formulário no meio de um quadro.
- **Assets por `srcDirs`:** o Android lê de `../core/assets` sem cópia, e o
  `tools` não pode gravar nada fora de `core/assets` além do ícone.
- **Ciclo de vida:** o Android chama `pause`/`dispose` ao ir para segundo
  plano. O `Recursos` e a música já tratam isso desde a Fase 4. O ranking
  é gravado a cada vitória, então não há nada pendente na pausa.

## Estratégia de testes

| Requisito | Como prova |
|---|---|
| R1 | `check.sh` (build, testes e camadas da Fase 6); `git diff` da Fase 5 vazio; build com `ANDROID_HOME=` mostrando o aviso; `diff` de `domain`/`application`/`infrastructure` com a Fase 5 só com as trocas do R2 |
| R2 | Busca (`grep`) pelas APIs listadas sem resultado em `core/src/main` e `lwjgl3/src/main`; testes existentes com os asserts sem alteração |
| R3 | Manual: saída do `assembleDebug`, `unzip -l` do APK mostrando `lib/<4 ABIs>/libgdx.so`, instalação e abertura no emulador, ranking local sobrevivendo ao reabrir o app. Teste no `tools`: `IconeAssetsTest` (existência e 5 dimensões) |
| R4 | `BotaoToqueTest` (botão → `Acao`); `ControlePartida` já cobre `tecla()` com a caixa final; teste de `LayoutBotoes.botaoEm` fora dos botões → vazio |
| R5 | `LayoutBotoesTest`: em 4:3, 16:9, 18:9 e 19,5:9, nenhum par de botões se intersecta; com faixa ≥ limite, nenhum botão intersecta (0, 0, 800, 600); abaixo do limite, os botões ficam nos cantos de baixo; tamanhos diferentes dão layouts diferentes |
| R6 | `AreasListaTest` (índice tocado); `ControleMenuTest`: `voltar()` dentro e fora da confirmação, e `caractere('S'/'N')` já coberto; `FormularioNovaPartidaTest`: `definirNome` (corte em 20, caracteres de controle, nome da conta fixo), `proximaDificuldade` em ciclo, `comecar()` nas duas etapas. Manual no emulador: caixa nativa, toque na caixa final e no Ranking, Voltar |
| R7 | Revisão do `android/build.gradle` e dos manifestos (`src/debug` com cleartext, `src/main` sem). Manual: emulador entra na conta com o servidor no Mac e mostra "não foi possível conectar" com o servidor desligado |
| R8 | `ConfiguracaoServidorTest`; build gerando `build/libs/missao-marte-servidor.jar`; manual com `SERVER_ADDRESS=0.0.0.0`; testes do servidor da Fase 5 passando sem alteração |
| R9 | Revisão; seguir o README do zero no QA |

Nenhum teste abre janela, usa OpenGL, rede ou o Android SDK. O módulo
`android` não tem testes automáticos: a prova dele é manual, com evidência.
