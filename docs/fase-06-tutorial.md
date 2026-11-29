# Fase 6: Android com toque mínimo

Código: [`fases/fase-06-android/`](../fases/fase-06-android/), com o [`servidor/`](../fases/fase-06-android/servidor/README.md) e o [`cliente/`](../fases/fase-06-android/cliente/README.md). Passo a passo de instalação: [README da fase](../fases/fase-06-android/README.md).

## 1. Visão geral

A Fase 6 nasce da cópia da Fase 5 (só o que é versionado, sem `build/`, `.gradle/`, `ranking.json` nem `dados/`). O `domain` e as regras não mudam; o cliente ganha um módulo `android`, que gera um APK de debug jogável só com o dedo como convidado, e o servidor ganha configuração para rodar fora do `127.0.0.1`. O desktop continua igual.

## 2. Reuso entre desktop e Android

O jogo inteiro está no módulo `core` (`domain`, `application`, `gdx`). Cada plataforma só tem um launcher, a raiz de composição que cria as dependências e entrega ao `MissaoMarteGame`:

| Dependência | `Lwjgl3Launcher` (desktop) | `AndroidLauncher` (celular) |
|---|---|---|
| `Random` | `Semente.random(propriedade, ...)` | `Semente.random(null, ...)` |
| `Clock` | `Clock.systemDefaultZone()` | igual |
| `MissaoFactory` | `new MissaoFactory(random)` | igual |
| `RankingService` | `ranking.json` na pasta atual | `ranking.json` em `getFilesDir()` |
| `ServidorDoJogo` | `ServidorHttp(-Dmissaomarte.servidor)` | `ServidorHttp(BuildConfig.SERVIDOR_PADRAO)` |
| Modo de entrada | `TECLADO` (construtor de 5 argumentos) | `ModoEntrada.TOQUE` |

O Android reaproveita o `FileRankingRepository` e o `ServidorHttp` sem alteração: o armazenamento em arquivo e o `HttpURLConnection` funcionam nos dois. No `AndroidLauncher`, `useImmersiveMode = true` esconde as barras do sistema (escolha do implementador, fora do texto da spec).

## 3. Troca das APIs ausentes na API 26

O `minSdk` é 26 (Android 8.0), que não tem várias APIs do Java 9+ (o build do app usa Java 17, mas as bibliotecas em tempo de execução são as do Android). Foram trocadas, em 15 arquivos de `cliente/core/src/main`, mantendo as listas imutáveis onde eram:

| Antes | Depois |
|---|---|
| `List.of(...)` | `Collections.unmodifiableList(Arrays.asList(...))` ou `Collections.emptyList()` |
| `List.copyOf(x)` | `Collections.unmodifiableList(new ArrayList<>(x))` |
| `Map.of(...)` (`Imagem.POR_SIMBOLO`) | método estático com `HashMap` + `Collections.unmodifiableMap` |
| `String.isBlank()` | `trim().isEmpty()` (`JsonServidor`, `FormularioConta`) |
| `"*".repeat(n)` | laço com `StringBuilder` |
| `Optional.isEmpty()` | `!isPresent()` |

Os `record` ficam (o desugaring do plugin do Android os cobre). Arquivos tocados (em `missaomarte/`): `application/GameSession`, `domain/Missao`, `domain/Nave`, `gdx/ControleMenu`, `gdx/ControlePartida`, `gdx/ControleRankingGlobal`, `gdx/EnvioPartida`, `gdx/FormularioConta`, `gdx/FormularioNovaPartida`, `gdx/HudRenderer`, `gdx/catalogo/Imagem`, `gdx/rede/JsonServidor`, `gdx/telas/TelaRanking`, `gdx/visual/TextoCaixaFinal`, `gdx/visual/TextoHud`.

Dois efeitos colaterais a conhecer:

- `trim().isEmpty()` não é idêntico a `isBlank()`: o `trim()` remove só caracteres de controle e espaço comum (até U+0020), enquanto `isBlank()` considera todos os espaços Unicode. Para nome e senha digitados no jogo, a diferença é irrelevante.
- As listas imutáveis de `Collections.unmodifiableList(Arrays.asList(...))` **aceitam `null`** como elemento, ao contrário de `List.of`, que lança `NullPointerException`. Nenhum código depende desse erro, e os testes existentes seguem verdes sem alteração.

Os testes não rodam no Android; se algum usar uma dessas APIs, ficou como estava.

## 4. O módulo `android` e o build

- **`settings.gradle`:** inclui o módulo `android` só se houver SDK (`ANDROID_HOME`, `ANDROID_SDK_ROOT` ou `sdk.dir` no `local.properties`). Sem SDK, mostra o aviso "SDK do Android não encontrado ... O módulo android foi ignorado" e `clean build` continua passando.
- **AGP no `pluginManagement`:** o plugin do Android (8.6.1) é declarado no `pluginManagement` do `settings.gradle`, e não no `buildscript` da raiz, como o design previa. Assim o plugin só é baixado quando há SDK. O `build.gradle` raiz usa `configure(subprojects.findAll { it.name != 'android' })`.
- **`android/build.gradle`:** `compileSdk`/`targetSdk` 35, `minSdk` 26, Java 17; assets lidos de `../core/assets` (sem cópia); ícone em `android/res`; as bibliotecas nativas do libGDX das 4 ABIs extraídas pela tarefa `copyAndroidNatives`; lint não bloqueante.
- **Manifestos:** `src/main` pede só `INTERNET`, fixa `sensorLandscape` e o ícone; `src/debug` liga `usesCleartextTraffic`, para o HTTP puro dos testes em rede local.
- **Ícone:** `GeradorIcone` (no módulo `tools`, em Java2D como as outras imagens) desenha a nave sobre o fundo escuro e grava `ic_launcher.png` em 5 densidades (48 a 192 px). O `IconeAssetsTest` confere existência e dimensões.

### Evidência do `assembleDebug`

```
./gradlew :android:assembleDebug
BUILD SUCCESSFUL in 2m 3s
38 actionable tasks
```

- APK: `android/build/outputs/apk/debug/android-debug.apk`, 2,4 MB.
- `unzip -l` lista `lib/{arm64-v8a,armeabi-v7a,x86,x86_64}/libgdx.so`, `AndroidManifest.xml`, `res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}-v4/ic_launcher.png` e `assets/imagens/*.png`.
- Aviso esperado do build: "Unable to strip the following libraries, packaging them as they are: libgdx.so."
- Sem SDK (`ANDROID_HOME= ANDROID_SDK_ROOT= ./gradlew clean build`): passa, mostra o aviso e `projects` lista só `core`, `lwjgl3` e `tools`.

## 5. Modo toque e layout

`ModoEntrada` (`TECLADO` ou `TOQUE`) é passado ao `MissaoMarteGame` (o construtor de 5 argumentos delega com `TECLADO`). No `TOQUE`:

- **Viewport:** `ExtendViewport(800, 600)` com a câmera centrada em (400, 300) no `TelaBase.resize`. O mundo é sempre 800x600; o que sobra de largura em telas compridas vira faixa lateral.
- **`ProcessadorToque`:** embrulha a entrada de cada tela; repassa os toques e trata o `BACK`. `paraMundo` converte o toque para coordenadas do mundo.
- **Botões da partida:** `BotaoToque` mapeia botão -> `Acao`, e `LayoutBotoes.calcular(largura, altura)` devolve os retângulos. Se cada faixa lateral tem 150 ou mais, as setas ficam em cruz à esquerda e Embarcar e Abortar à direita, fora do mapa; senão, vão para os cantos de baixo, sobre o mapa. A altura é ignorada (o jogo é fixo em 600). Não há sobreposição em 4:3, 16:9, 18:9 e 19,5:9 (testado nos dois lados do limite 150). Cada toque é um turno, igual a cada tecla; não há repetição ao segurar. Com a caixa final visível, o toque vale `Enter`.
- **Menu e Ranking:** `AreasLista` calcula as linhas do Menu (opção -> `caractere('1'+i)`; na confirmação, Sim e Não). O Ranking local volta por toque (vale `Enter`).
- **Voltar do Android:** `ReageAoVoltar` e o `BACK` no `ProcessadorToque`. As telas que não tratam o `BACK` recebem `ESCAPE`; no Menu, `ControleMenu.voltar()` cancela a confirmação ou, fora dela, fecha o jogo (`SAIR`). O `setCatchKey(BACK)` fica no `create` do jogo, só no `TOQUE`.
- **Nova partida:** tocar no nome abre a caixa de texto nativa (`Gdx.input.getTextInput`) já preenchida, e o resultado volta por `postRunnable`, ignorado se a tela já não está ativa. `FormularioNovaPartida.definirNome` aplica as regras de `caractere` (sem controle, até 20 caracteres); a dificuldade troca em ciclo; Começar usa `comecar()`. Logado, o nome vem da conta e a caixa não abre.

Desvios pequenos do design:

- **Menu com passo fixo de 50:** as linhas do Menu passaram a ter passo fixo de 50 (antes dependia da altura do texto), para o desenho e as áreas de toque coincidirem. No desktop, as opções mudam alguns pixels de posição; texto, cores e comportamento são os mesmos.
- **`LayoutBotoes` como instância:** `calcular(w, h)` devolve um objeto com `retangulos()` e `botaoEm(x, y)`, em vez de um `Map` puro.
- **Ranking global:** o R6.7 cobre só o Ranking local; a tela de Ranking global (logado) só volta pelo Voltar do Android.

## 6. O servidor no build

O servidor da Fase 6 é o da Fase 5 com configuração para sair do loopback:

- `application.properties`: `server.address=${SERVER_ADDRESS:127.0.0.1}`, `server.port=${SERVER_PORT:8080}`, `server.shutdown=graceful` e `spring.lifecycle.timeout-per-shutdown-phase=20s`.
- `bootJar` com `archiveFileName = 'missao-marte-servidor.jar'` e `jar { enabled = false }`: `clean build` gera um único JAR, com nome fixo, em `build/libs/`.
- Para o celular alcançá-lo: `SERVER_ADDRESS=0.0.0.0 java -jar build/libs/missao-marte-servidor.jar`, com o Java liberado no firewall do macOS.
- Evidência: respondeu `{"status":"ok"}` pelo IP da rede do Mac; um `SIGTERM` logou "Commencing graceful shutdown" e "Graceful shutdown complete".
- **`ConfiguracaoServidorTest`:** o design previa `@SpringBootTest`, mas o `application.properties` de `src/test` esconde o de `src/main` no classpath. O teste carrega o de `main` explicitamente (`spring.config.location=file:src/main/resources/application.properties`, relativo à pasta do projeto, onde o Gradle roda) com `ConfigDataEnvironmentPostProcessor.applyTo`, sem as variáveis do sistema. Por isso depende do diretório de trabalho ser a pasta do servidor.
- No `requests.http` foi corrigido o texto desatualizado sobre "rota protegida real".

## 7. Cortes e limitações

**Cortes (fora do escopo desta fase):** modo toque no desktop; tela de configuração do servidor (Testar conexão, Salvar, Restaurar padrão) e gravação nas `Preferences`; repetição das setas com o dedo apoiado; botão Som; controle Bluetooth, `Dockerfile` e publicação do servidor na nuvem; build de release assinado (só APK de debug).

**Limitações reais:**

1. **Telas que exigem teclado.** Entrar / criar conta e o Ranking global não têm toque: no celular exigem teclado (físico, Bluetooth, ou `adb shell input text`/`keyevent` com o celular no USB; veja o README da fase). A tela de Ranking global, depois de aberta, só volta pelo Voltar do Android.
2. **Servidor fixado no build.** O endereço vem de `-PservidorPadrao` e fica dentro do APK. Mudar de rede ou de IP do Mac exige gerar e instalar o APK de novo. O padrão `10.0.2.2` só vale para o emulador.
3. **Comportamento em 4:3.** Em telas quase quadradas (como tablets 4:3) não há faixa lateral de 150: os botões ficam sobre o mapa, nos cantos de baixo, e podem cobrir parte dele. Em telas compridas (18:9, 19,5:9) os botões ficam fora do mapa.
4. **HTTP sem TLS.** O APK de debug libera tráfego em texto puro (`usesCleartextTraffic`); serve para a rede local de estudo, não para uso real.
5. **Só APK de debug e sem testes no Android.** Os testes automáticos rodam na JVM; o comportamento no aparelho (botões, caixa de texto, Voltar, legibilidade) é conferido à mão (QA num celular físico via USB).
6. **Menu do desktop mudou de posição.** O passo fixo de 50 move as opções alguns pixels no desktop, sem mudar o comportamento.
