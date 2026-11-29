# Verificação final — fase6-android-build

**Veredito:** APROVADA
**Branch:** feat/fase6-android-build
**Commits da spec:** 1 (`a16cc55`, `docs: inicia implementação`). Por exceção combinada com o usuário, o trabalho das 9 tarefas não tem commit: está todo no stage (`git diff --cached --stat main`: 282 arquivos, +16447/-107), e nada ficou fora do stage. O commit é feito no fim, pelo orquestrador ou pelo usuário.

## Cobertura

Os critérios marcados como manuais ou "revisão" no `requirements.md` foram
conferidos pelas revisões das tarefas, e por esta verificação onde foi
possível. O que depende do aparelho está no roteiro de QA.

| Requisito | Critério | Teste(s) / verificação | Situação |
|---|---|---|---|
| R1 | 1 | `git diff --cached main -- fases/fase-05-servidor-ranking` vazio e `git status` da Fase 5 limpo (refeito agora) | coberto |
| R1 | 2 | testes da Fase 5 copiados sem alteração: `diff -rq` de `core/src/test`, `tools/src/test` e `servidor/src/test` contra a Fase 5 só mostra arquivos novos; `lwjgl3/src` idêntico (refeito agora); rodam no `check.sh`. Parte manual no QA | coberto (+QA) |
| R1 | 3 | build sem SDK com aviso (revisão 04-r1, refeito ali com `ANDROID_HOME=` vazio) | coberto |
| R1 | 4 | `check.sh`, etapa "fases/fase-06-android: regras de camadas" | coberto |
| R2 | 1 | `grep` das APIs proibidas em `core/src/main`, `lwjgl3/src/main` e `android/src`: sem resultado (refeito agora); `Optional.isEmpty` conferido na 02-r1 | coberto |
| R2 | 2 | testes existentes intactos e passando (ver R1.2) | coberto |
| R2 | 3 | revisão do `docs/fase-06-tutorial.md` §3 (09-r1) | coberto |
| R3 | 1 | `assembleDebug` no `check.sh` com SDK; evidência no tutorial §4 (04-r1, 09-r1) | coberto |
| R3 | 2 | revisão do `AndroidLauncher` contra o `Lwjgl3Launcher` (04-r1); abertura no aparelho no QA | coberto (+QA) |
| R3 | 3 | `assets.srcDirs = ['../core/assets']` + `unzip -l` do APK (04-r1) | coberto |
| R3 | 4 | `unzip -l` do APK: `lib/{arm64-v8a,armeabi-v7a,x86,x86_64}/libgdx.so` (04-r1) | coberto |
| R3 | 5 | manifestos e `aapt2 dump` (04-r1; manifesto relido agora); ícone e paisagem no QA | coberto (+QA) |
| R3 | 6 | `IconeAssetsTest`: `test_R3_6_icone_existe_nas_cinco_densidades_com_as_dimensoes_padrao`, `test_R3_6_icone_commitado_e_igual_ao_que_o_gerador_produz`, `test_R3_6_icone_tem_fundo_escuro_opaco_e_a_nave_no_centro` | coberto |
| R3 | 7 | revisão (`getFilesDir()`); manual no QA | QA |
| R3 | 8 | manual no QA | QA |
| R4 | 1 | `BotaoToqueTest.r4_1_seisBotoesComRotulo` + QA | coberto (+QA) |
| R4 | 2 | `BotaoToqueTest.r4_2_setasViramMovimento`, `r4_2_embarcarEAbortar`, `LayoutBotoesTest.r4_2_botaoEmCentro` | coberto |
| R4 | 3 | `LayoutBotoesTest.r4_3_foraDeTodos` | coberto |
| R4 | 4 | `ControlePartidaToqueTest.r4_4_umToqueUmTurnoNasSetas`, `r4_4_umToqueUmTurnoNoEmbarcar`, `r4_4_umPontoNoMaximoUmBotao`; "segurar não repete" no QA | coberto (+QA) |
| R4 | 5 | `ControlePartidaToqueTest.r4_5_aposAVitoriaBotoesIgnorados`, `r4_5_aposADerrotaBotoesIgnorados` | coberto |
| R4 | 6 | manual no QA | QA |
| R5 | 1 | manual no QA | QA |
| R5 | 2 | `LayoutBotoesTest.r5_2_18por9`, `r5_2_19e5por9`, `r5_2_limiteExato` | coberto |
| R5 | 3 | `LayoutBotoesTest.r5_3_16por9SemSobreposicao`, `r5_2_18por9`, `r5_2_19e5por9` | coberto |
| R5 | 4 | `LayoutBotoesTest.r5_4_abaixoDoLimite` + registro no tutorial §7 | coberto |
| R5 | 5 | `LayoutBotoesTest.r5_5_recalculaPorTamanho` | coberto |
| R6 | 1 | `ControleMenuToqueTest.r6_1_convidadoToqueNaOpcao`, `r6_1_logadoToqueNaOpcao`, `AreasListaTest.r6_1_*` (4) | coberto |
| R6 | 2 | `ControleMenuToqueTest.r6_2_simENaoValemSeN` + QA | coberto (+QA) |
| R6 | 3 | revisão (`getTextInput` com o nome atual, 07-r1); manual no QA | QA |
| R6 | 4 | `FormularioNovaPartidaToqueTest.r6_4_*` (7 testes) | coberto |
| R6 | 5 | `FormularioNovaPartidaToqueTest.r6_5_proximaDificuldadeEmCiclo` | coberto |
| R6 | 6 | `FormularioNovaPartidaToqueTest.r6_6_comecarNaEtapaDoNome`, `r6_6_comecarNaEtapaDaDificuldade` | coberto |
| R6 | 7 | revisão (05-r2 caixa final, 06-r1 Ranking local); manual no QA | QA |
| R6 | 8 | `ControleMenuVoltarTest.r6_8_*` (3), `ProcessadorToqueTest.r6_8_*` (3) + QA | coberto (+QA) |
| R6 | 9 | revisão (06-r1, 07-r1) | coberto |
| R7 | 1 | `generateDebugBuildConfig -PservidorPadrao=...` (04-r1); conexão real no QA | coberto (+QA) |
| R7 | 2 | revisão: `android/build.gradle:23` usa `http://10.0.2.2:8080` sem a propriedade (relido agora; `BuildConfig` conferido na 04-r1). Sem emulador, por decisão do usuário: só revisão | coberto |
| R7 | 3 | revisão dos manifestos: `usesCleartextTraffic` só em `src/debug` (relido agora; `aapt2` do release na 04-r1) | coberto |
| R7 | 4 | manual no QA | QA |
| R7 | 5 | revisão: `lwjgl3/src` idêntico ao da Fase 5 (`-Dmissaomarte.servidor`, padrão `http://localhost:8080`) | coberto |
| R8 | 1 | `ConfiguracaoServidorTest.r8_1_enderecoPadraoEhLoopback`, `r8_1_portaPadraoEh8080`, `r8_1_enderecoEPortaVemDasVariaveisDeAmbiente` + QA com `0.0.0.0` | coberto (+QA) |
| R8 | 2 | `servidor/build.gradle:44` (`archiveFileName = 'missao-marte-servidor.jar'`) + `build/libs` com um JAR só (08-r1) | coberto |
| R8 | 3 | `ConfiguracaoServidorTest.r8_3_encerramentoGracioso` + SIGTERM nas notas; `Ctrl+C` no QA | coberto (+QA) |
| R8 | 4 | testes do servidor da Fase 5 intactos (`diff -rq` só mostra o teste novo) e passando | coberto |
| R9 | 1 | revisão do `fases/fase-06-android/README.md` (09-r1) | coberto |
| R9 | 2 | revisão do `docs/fase-06-tutorial.md` (09-r1) | coberto |
| R9 | 3 | revisão do `README.md` da raiz (09-r1) | coberto |

"QA" quer dizer que a própria spec define o critério como verificação
manual; não é lacuna de teste. Nenhum critério que pede teste ficou sem
teste com o ID.

## check.sh

passou ("check.sh: tudo passou"), rodado nesta verificação sobre o stage. Fase 0 imutável; todas as fases com build e regras de camadas ok. `fases/fase-06-android/cliente` com `clean build` em 20 s, incluindo `:android:assembleDebug` (SDK no shell); `fases/fase-06-android/servidor` em 14 s; regras de camadas da Fase 6 ok.

## Pendências

- **Commits (exceção combinada):** nenhuma tarefa tem commit; tudo está no stage. Antes do push, alguém precisa commitar o conjunto (ou dividir por tarefa com os commits sugeridos no `tasks.md`).
- **Desvio do R1.2 a decidir no QA (revisão 06-r1):** o Menu do desktop passou a usar passo fixo de 50 entre as opções (a `AreasLista`). A primeira opção sobe cerca de 13 px e a última desce cerca de 61 px (43 px no modo logado). Texto, teclas e comandos iguais. Se o usuário ler "desktop idêntico" como pixel a pixel, a correção é pequena (desenho antigo no `TECLADO`, `AreasLista` só no `TOQUE`). As notas da tarefa 6 dizem "alguns pixels", o que subestima a mudança.
- **[spec] R9.1 desatualizado (sugestão da 09-r1):** o texto fala em "instalar no emulador"; o QA é no celular físico. A documentação atende o texto atual. Sugestão: "como instalar no celular físico por USB (`adb install`), com uma nota de que o mesmo comando vale no emulador".
- **Tutorial e README sobre 16:9 (09-r1, sugestões 2 e 3):** com `FAIXA_MINIMA = 150`, um celular 16:9 também põe os botões sobre o mapa, nos cantos de baixo; o tutorial (`docs/fase-06-tutorial.md:103`) só cita 4:3, e a linha 73 ("não há sobreposição") pode ser lida como "não cobre o mapa".
- **Escolhas fora da spec aceitas nas revisões (04-r1):** `useImmersiveMode = true`, `allowBackup="false"` (o ranking local não entra no backup do Android), rótulo "Missão Marte". Conferir no QA que o Voltar do Android continua alcançável com as barras escondidas.
- **Desvios do design registrados nas notas e aceitos:** AGP no `pluginManagement` do `settings.gradle`; `LayoutBotoes` como instância; `setCatchKey(BACK)` movido da tarefa 5 para a 6; `ConfiguracaoServidorTest` com `ConfigDataEnvironmentPostProcessor` e caminho relativo `file:src/main/resources/...` em vez de `@SpringBootTest` (pode falhar numa IDE com outro diretório de trabalho).
- **Limitação conhecida:** a `TelaRankingGlobal` só volta por toque pelo Voltar do Android (fora do R6.7, citado no tutorial).
- **Sugestões menores ainda abertas:** `glDisable(GL_BLEND)` ao fim de `TelaPartida.desenharBotoes()` e ordem do import de `Vector2` (05-r1/05-r2); asserts extras em `ControlePartidaToqueTest` (05-r2); constantes do Menu repetidas à mão em `ControleMenuToqueTest`/`AreasListaTest` (06-r1); filtro de caractere duplicado em `FormularioNovaPartida` e `desenharBotao` duplicado entre `TelaMenu` e `TelaNovaPartida` (07-r1); `description` do `gerarAssets` desatualizada (03-r1); `bin/` só no `.gitignore` da raiz da fase (01-r1, coberto na prática); acentos perdidos nas notas da tarefa 7.

## Roteiro de QA

QA num celular Android físico via USB, sem emulador (ajuste aprovado pelo
usuário). O R7.2 (padrão `10.0.2.2`) fica conferido só por revisão.

### Preparação

1. No Mac, descubra o IP da rede local: `ipconfig getifaddr en0` (ex.: `192.168.15.10`). No celular, ative as Opções do desenvolvedor e a Depuração USB, ligue o cabo e aceite a chave. `adb devices` → **esperado:** o aparelho aparece como `device`.
2. Em `fases/fase-06-android/cliente/`, gere o APK com o servidor do Mac: `./gradlew :android:assembleDebug -PservidorPadrao=http://<ip-do-mac>:8080` → **esperado:** `BUILD SUCCESSFUL` e `android/build/outputs/apk/debug/android-debug.apk` (R3.1, R7.1).
3. Em `fases/fase-06-android/servidor/`, gere e suba o servidor na rede: `./gradlew clean build` e depois `SERVER_ADDRESS=0.0.0.0 java -jar build/libs/missao-marte-servidor.jar` → **esperado:** só `missao-marte-servidor.jar` em `build/libs/` (R8.2) e o log diz que subiu na porta 8080. Se o macOS perguntar, permita conexões de entrada para o Java (Ajustes do Sistema > Rede > Firewall > Opções: liberar `java`). No navegador do celular, `http://<ip-do-mac>:8080/api/saude` → **esperado:** `{"status":"ok"}` (R8.1).
4. Instale: `adb install -r android/build/outputs/apk/debug/android-debug.apk` → **esperado:** `Success`.

### No celular

5. Abra o app pelo ícone → **esperado:** o ícone é a nave sobre fundo escuro; o Menu abre em paisagem, com a área 800×600 inteira visível (R3.2, R3.5, R5.1).
6. Toque em cada opção do Menu como convidado (Nova partida, Entrar/Criar conta, Limpar ranking, Ranking local, Sair) → **esperado:** cada toque faz o mesmo que a tecla do número (R6.1).
7. Toque em "Limpar ranking" → **esperado:** aparecem os botões Sim e Não, legíveis. Toque em Não → cancela, nada some. Repita e toque em Sim → ranking limpo. Toque fora dos botões na confirmação → nada acontece (R6.2).
8. Toque em "Ranking local" e depois em qualquer ponto → **esperado:** volta ao Menu; a dica diz "Toque para voltar ao Menu" (R6.7).
9. Nova partida: toque no campo do nome → **esperado:** abre a caixa de texto nativa, já preenchida com o nome atual (R6.3). Digite um nome com mais de 20 caracteres e confirme → aparece cortado em 20. Abra de novo e cancele → o nome não muda (R6.4). Toque na dificuldade → passa para a próxima, em ciclo (R6.5). Apague o nome, toque em Começar → a partida começa como "Piloto Anônimo" (R6.6).
10. Na partida, confira os seis botões (Cima, Baixo, Esquerda, Direita, Embarcar, Abortar) com rótulos legíveis (R4.1, R4.6). Toque em cada seta → **esperado:** um turno por toque; segure o dedo numa seta → a nave anda só uma vez (R4.2, R4.4). Toque no mapa fora dos botões → nenhum turno (R4.3).
11. Layout pela proporção do aparelho: em telas 18:9 ou mais compridas, setas em cruz na faixa da esquerda e Embarcar/Abortar (Abortar menor, acima) na faixa da direita, fora do mapa; em 16:9 ou 4:3, nos cantos de baixo, sobre o mapa, sem se sobreporem (R5.2 a R5.4). Gire o aparelho 180° (paisagem invertida) → **esperado:** a tela gira e os botões continuam no lugar certo (R5.5).
12. Jogue e vença (embarque os passageiros e volte à base) → **esperado:** aparece a caixa final; tocar nos botões não joga turno (R4.5); tocar em qualquer ponto faz o mesmo que o `Enter` (R6.7). Veja o resultado no Ranking local.
13. Feche o app (tire da lista de recentes) e abra de novo → **esperado:** o Ranking local mantém o resultado (R3.7).
14. Com uma partida em andamento, mande o app para segundo plano (botão Início), volte, e depois feche → **esperado:** não trava e o ranking já gravado continua lá (R3.8).
15. Botão Voltar do Android (com o modo imersivo, deslize da borda para mostrar a barra, se preciso) em cada tela: Partida, Nova partida, Entrar/Criar conta, Ranking local e Ranking global → **esperado:** faz o mesmo que o `Esc`, sem fechar o app de repente. No Menu, na confirmação de limpar, cancela; fora dela, fecha o jogo como "Sair" (R6.8).
16. Entrar na conta (a tela exige teclado; use o adb): toque em "Entrar/Criar conta" e digite com `adb shell input text 'usuario'`, `adb shell input keyevent 61` (Tab, troca de campo), `adb shell input text 'senha123'` e `adb shell input keyevent 66` (Enter). `adb shell input keyevent 111` é o Esc → **esperado:** entra na conta com o servidor do Mac; o Menu passa ao modo logado. Toque nas opções do modo logado (R6.1, R7.1). Jogue e vença logado → a partida vai para o servidor e aparece no Ranking global.
17. Pare o servidor no Mac com `Ctrl+C` → **esperado:** o log mostra `Commencing graceful shutdown` e `Graceful shutdown complete` (R8.3).
18. Com o servidor desligado, tente entrar na conta pelo celular → **esperado:** aparece "não foi possível conectar" e o jogo continua como convidado (R7.4).

### No desktop

19. Em `fases/fase-06-android/cliente/`, `./gradlew :lwjgl3:run` → **esperado:** o mesmo jogo da Fase 5: janela 800×600, mesmas telas, teclas e opções, sem botões de toque, sem Sim/Não no Menu, dica do Ranking "Enter ou Esc volta ao Menu", Esc no Menu não fecha o jogo (R1.2, R7.5). Única diferença esperada: o espaçamento das opções do Menu (passo fixo de 50) → **decida** se aceita (ver Pendências).

## Próximos passos

- APROVADA: QA pelo usuário no celular físico; decidir o espaçamento do Menu no desktop e, se quiser, o texto do R9.1; commitar o conjunto que está no stage; merge e conclusão da spec (active/ → done/).
