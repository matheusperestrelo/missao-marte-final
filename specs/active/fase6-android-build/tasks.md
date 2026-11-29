# Tarefas: fase6-android-build

- [ ] 1. Criar `fases/fase-06-android/` copiando a Fase 5
  - status: todo
  - Copiar o que é versionado em `fases/fase-05-servidor-ranking/` (`git ls-files`; sem `build/`, `bin/`, `.gradle/`, `ranking.json`, `dados/`) para `fases/fase-06-android/`. Nos READMEs copiados, trocar só o título e os caminhos para Fase 6. Nenhum `.java` muda. Acrescentar `bin/` aos `.gitignore` da Fase 6.
  - Conferir com `diff -r` que o `cliente/core/src` e o `servidor/src` são idênticos aos da Fase 5 e registrar a saída nas notas. Rodar o `check.sh` e abrir a janela com `./gradlew :lwjgl3:run`.
  - Commit sugerido: `feat: cria a fase 6 a partir da fase 5`.
  - _Requisitos: R1.1, R1.2, R1.4_
  - notas:

- [ ] 2. Trocar as APIs ausentes na API 26 no `core` e no `lwjgl3` da Fase 6
  - status: todo
  - Substituir `List.of`, `List.copyOf`, `Map.of`, `isBlank`, `repeat` e `Optional.isEmpty` conforme a tabela do design, mantendo as listas imutáveis onde eram. Os `record` ficam. Os testes existentes não podem mudar os asserts. Se um teste usar alguma dessas APIs, pode ficar como está (os testes não rodam no Android).
  - `grep` das APIs do R2.1 em `cliente/core/src/main` e `cliente/lwjgl3/src/main` sem resultado. Registrar nas notas a lista de arquivos tocados (vai para o tutorial).
  - Commit sugerido: `refactor: troca APIs ausentes na API 26 no cliente da fase 6`.
  - _Requisitos: R2.1, R2.2_
  - notas:

- [ ] 3. Gerar o ícone do app no `tools`
  - status: todo
  - `GeradorIcone` (a nave sobre fundo escuro, em Java2D como as outras imagens), chamado pelo `GeradorAssets`, gravando `ic_launcher.png` em `android/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/` (48, 72, 96, 144, 192 px). Rodar `./gradlew :tools:gerarAssets` e commitar os PNG. Os assets existentes em `core/assets` não podem mudar (conferir com `git status`).
  - TDD do `IconeAssetsTest` em `tools` (existência e dimensões das 5 densidades).
  - Commit sugerido: `feat: gera o ícone do app android no tools`.
  - _Requisitos: R3.6_
  - notas:

- [ ] 4. Criar o módulo `android` e gerar o APK de debug
  - status: todo
  - `settings.gradle` (inclusão condicional + aviso + `pluginManagement`), `build.gradle` raiz (`configure` filtrando `android`, plugin AGP 8.6.x), `android/build.gradle` (SDK 35/26, assets de `../core/assets`, natives das 4 ABIs com `copyAndroidNatives`, `BuildConfig.SERVIDOR_PADRAO` de `-PservidorPadrao` com padrão `http://10.0.2.2:8080`, lint não bloqueante), manifestos `src/main` (só `INTERNET`, `sensorLandscape`, ícone) e `src/debug` (`usesCleartextTraffic`).
  - `AndroidLauncher` montando fábrica, `Random`, relógio, `RankingService` com `ranking.json` em `getFilesDir()` e `ServidorHttp(BuildConfig.SERVIDOR_PADRAO)`. Nesta tarefa ainda usa o construtor atual do `MissaoMarteGame`, sem modo toque.
  - Conferir: `ANDROID_HOME= ./gradlew clean build` passa com o aviso; com SDK, `./gradlew :android:assembleDebug` gera o APK; `unzip -l` mostra `lib/` das 4 ABIs; no emulador, o app abre o Menu em paisagem com o ícone. Com o teclado do Mac, jogar uma partida, vencer, fechar e reabrir o app e ver o ranking local mantido. Com o servidor no Mac, entrar na conta pelo teclado. Guardar a saída do `assembleDebug` nas notas para o tutorial.
  - Commit sugerido: `feat: cria o módulo android e gera o apk de debug da fase 6`.
  - _Requisitos: R1.3, R3.1, R3.2, R3.3, R3.4, R3.5, R3.7, R3.8, R7.1, R7.2, R7.3, R7.4, R7.5_
  - notas:

- [ ] 5. Ligar o modo toque e os botões da partida
  - status: todo
  - `ModoEntrada`, novo construtor do `MissaoMarteGame` (o de 5 argumentos delega com `TECLADO`), `ExtendViewport` e câmera centrada em (400, 300) no `TelaBase.resize`, `ProcessadorToque` (sem o Voltar ainda) e helper `paraMundo`. O `AndroidLauncher` passa `TOQUE`.
  - TDD de `BotaoToque` (botão → `Acao`) e `LayoutBotoes` (faixas e cantos, sem sobreposição em 4:3, 16:9, 18:9 e 19,5:9, os dois lados do limite, `botaoEm` fora de tudo → vazio). `TelaPartida` desenha os botões e trata o `touchDown` pelo mesmo caminho do `keyDown`. Com a caixa final visível, o toque vale `Enter`.
  - Conferir no emulador: setas, Embarcar e Abortar, um turno por toque, botões fora do mapa no celular comprido, e a caixa final por toque. No desktop, nada muda.
  - Commit sugerido: `feat: adiciona os botões de toque na partida da fase 6`.
  - _Requisitos: R4, R5, R6.7 (caixa final)_
  - notas:

- [ ] 6. Navegar por toque no Menu e no Ranking e tratar o Voltar
  - status: todo
  - TDD de `AreasLista` e de `ControleMenu.voltar()` (cancela na confirmação; fora dela, `SAIR`). `TelaMenu` passa a desenhar pelas mesmas áreas e trata o `touchDown` (opção → `caractere('1'+i)`; Sim e Não na confirmação). `TelaRanking` com toque = `Enter`. `ReageAoVoltar` e o `BACK` no `ProcessadorToque` (as demais telas recebem `ESCAPE`).
  - Conferir no emulador: as opções nos dois modos (convidado e logado), limpar ranking com Sim e Não, o Ranking voltando por toque, o Voltar em cada tela e fechando o jogo no Menu.
  - Commit sugerido: `feat: navega por toque no menu e no ranking e trata o voltar do android`.
  - _Requisitos: R6.1, R6.2, R6.7 (ranking), R6.8, R6.9_
  - notas:

- [ ] 7. Preencher a Nova partida por toque com a caixa de texto nativa
  - status: todo
  - TDD de `FormularioNovaPartida.definirNome` (corte em 20, caracteres de controle removidos, sem efeito quando o nome vem da conta), `proximaDificuldade` (ciclo) e `comecar()` (nas duas etapas, com o nome vazio seguindo a regra atual).
  - `TelaNovaPartida` com as áreas do nome (`Gdx.input.getTextInput` já preenchido, resultado por `postRunnable` e ignorado se `!ativa()`), da dificuldade e do botão Começar.
  - Conferir no emulador: digitar, cancelar, nome com mais de 20 caracteres, trocar a dificuldade e começar. Logado, o nome não abre a caixa.
  - Commit sugerido: `feat: preenche a nova partida por toque com a caixa de texto nativa`.
  - _Requisitos: R6.3, R6.4, R6.5, R6.6, R6.9_
  - notas:

- [ ] 8. Preparar o servidor da Fase 6 para rodar fora do loopback
  - status: todo
  - `application.properties` com `SERVER_ADDRESS`/`SERVER_PORT` (padrões `127.0.0.1`/`8080`), `server.shutdown=graceful` e `timeout-per-shutdown-phase=20s`. `bootJar` com `archiveFileName = 'missao-marte-servidor.jar'` e `jar { enabled = false }`.
  - TDD do `ConfiguracaoServidorTest` (padrões e graceful no `Environment`). Os testes da Fase 5 passam sem alteração.
  - Conferir: `./gradlew clean build` gera `build/libs/missao-marte-servidor.jar`; `SERVER_ADDRESS=0.0.0.0 java -jar …` atende pelo IP do Mac; `Ctrl+C` loga o encerramento gracioso. Corrigir também, no `requests.http` da Fase 6, o texto desatualizado das linhas 45-46 ("ainda não existe rota protegida real").
  - Commit sugerido: `feat: configura endereço, jar fixo e encerramento gracioso no servidor da fase 6`.
  - _Requisitos: R8_
  - notas:

- [ ] 9. Documentar a Fase 6
  - status: todo
  - `fases/fase-06-android/README.md` (requisitos, comandos, `adb install`, servidor para o celular real), `docs/fase-06-tutorial.md` (reuso, trocas da API 26 a partir das notas da tarefa 2, modo toque e layout, servidor no build, a evidência do `assembleDebug` das notas da tarefa 4, cortes e pelo menos 3 limitações, incluindo 4:3, as telas que exigem teclado e o servidor fixado no build) e a seção da Fase 6 no `README.md` da raiz.
  - Commit sugerido: `docs: adiciona readme e tutorial da fase 6`.
  - _Requisitos: R2.3, R9_
  - notas:
