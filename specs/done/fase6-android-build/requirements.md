> **Concluída em 2026-11-29.** Diferenças do planejado: QA manual feito num celular Android físico via USB, sem emulador (R7.2, padrão `10.0.2.2`, conferido só por revisão); o Menu do desktop passou a usar passo fixo de 50 entre as opções (até ~61 px de deslocamento), aceito no QA; desvios aceitos nas revisões: AGP no `pluginManagement`, `LayoutBotoes` como instância, `setCatchKey(BACK)` movido da tarefa 5 para a 6, `ConfiguracaoServidorTest` com `ConfigDataEnvironmentPostProcessor`, modo imersivo e `allowBackup="false"`; o Ranking global volta só pelo Voltar do Android; os commits das tarefas foram feitos só no fim da spec, em um commit de código para as tarefas 1 a 8.

# Requisitos: fase6-android-build

**Issue:** a criar ("[Fase 6] Android com toque mínimo") · **Trilha:** C · **Fase:** 6 · **Depende de:** cliente da Fase 5 (PR #45, entregue fora da fila, sem spec) e 14 (`fase5-servidor-partidas-ranking`)
**Branch sugerida:** `feat/fase6-android-build` · **PR:** "Closes #<issue>"

## Contexto

O jogo da Fase 5 só roda no desktop. Esta spec cria a Fase 6: o mesmo jogo
num APK de debug para Android, que dá para jogar só com o dedo como
convidado e que fala com o servidor da Fase 5. O desktop continua igual. O
servidor fica pronto para rodar fora do `127.0.0.1` sem mudar rotas.

Base: `ESCOPO-PROJETO.md`, seção 10, "Fase 6", o `briefing-fase6` e o
resumo do alinhamento de 2026-11-29, que reduziu a fase a esta spec por
prazo.

## Fora de escopo

- **Modo toque no desktop** (`-Dmissaomarte.toque=true`): decidido no
  alinhamento. O desktop fica idêntico ao da Fase 5, e o toque só é
  conferido no emulador ou no celular.
- **Toque nas telas Entrar/Criar conta e Ranking global:** no celular, elas
  exigem teclado (físico, Bluetooth ou o do Mac no emulador). Fica
  registrado como limitação.
- **Tela de configuração do servidor** (Testar conexão, Salvar, Restaurar
  padrão), gravação nas Preferences, precedência entre o valor salvo e o
  padrão, e aviso de HTTP fora da rede local: cortados por prazo junto com
  a `fase6-config-servidor`. O endereço do servidor no Android é fixado no
  build (R7).
- **Repetição das setas com o dedo apoiado:** cada toque é um turno, como
  cada tecla.
- **Botão Som:** a tecla `M` foi cortada na Fase 4.
- **Controle Bluetooth, `Dockerfile` e `DEPLOY.md`**, e publicação do
  servidor na nuvem.
- **Build de release assinado:** só o APK de debug.
- **Mudar regras de jogo, de ranking, de navegação ou a API do servidor.**
- **Alterar as pastas das Fases 0 a 5.**
- **Fase 7 (escudo):** fica com outro integrante, a partir desta fase.

## Requisitos

### R1 — Fase 6 nasce da Fase 5, com o desktop igual

**História:** Como equipe, quero a Fase 6 numa pasta nova a partir da Fase
5, para preservar o histórico e manter o desktop funcionando como antes.

**Critérios de aceitação:**

1. O SISTEMA DEVE ter `fases/fase-06-android/cliente/` e
   `fases/fase-06-android/servidor/` criados a partir do que é versionado
   em `fases/fase-05-servidor-ranking/`, sem alterar nada na pasta da Fase
   5. _(verificação: `git diff` da Fase 5 vazio)_
2. QUANDO o cliente for executado no desktop (`./gradlew :lwjgl3:run`) O
   SISTEMA DEVE se comportar como o da Fase 5: as mesmas telas, teclas,
   viewport 800×600 e opções, sem botões de toque.
   _(verificação: testes da Fase 5 copiados passando sem alteração nos
   asserts + manual)_
3. O SISTEMA DEVE continuar compilando e passando nos testes (`./gradlew
   clean build` no `cliente/` e no `servidor/`) numa máquina **sem** o
   Android SDK. Nesse caso, o módulo `android` fica fora do build e o
   Gradle mostra um aviso dizendo isso. _(verificação: build com
   `ANDROID_HOME` vazio)_
4. As regras de camadas valem também para a Fase 6: `domain`,
   `application` e `infrastructure` não importam libGDX nem Android.
   _(verificação: `check.sh`)_

### R2 — Código compatível com a API 26

**História:** Como equipe, quero que o código do `core` rode no Android 8
(API 26), para o mesmo código servir às duas plataformas.

**Critérios de aceitação:**

1. O `core` e o `lwjgl3` da Fase 6 NÃO DEVEM usar métodos ausentes na API
   26: `List.of`, `List.copyOf`, `Map.of`, `Set.of`, `String.isBlank`,
   `String.repeat`, `String.strip`, `Optional.isEmpty`,
   `Files.readString` e `Files.writeString`. _(verificação: busca no código
   + revisão)_
2. A troca DEVE preservar o comportamento: listas devolvidas continuam
   imutáveis onde eram, e os testes existentes passam sem mudar os asserts.
   _(verificação: testes)_
3. O tutorial DEVE listar o que foi trocado, por quê e o que foi mantido
   por ser suportado pelo build Android (ex.: `record`).
   _(verificação: revisão)_

### R3 — Módulo Android e APK de debug

**História:** Como jogador, quero instalar o jogo no celular, para jogar
fora do computador.

**Critérios de aceitação:**

1. QUANDO houver Android SDK (plataforma 35, build-tools 34.0.0) O SISTEMA
   DEVE gerar o APK de debug com `./gradlew :android:assembleDebug`.
   _(verificação: manual, com a saída do comando como evidência no
   tutorial)_
2. O APK DEVE abrir o mesmo jogo do desktop, com as mesmas dependências de
   regra (fábrica, ranking, `Random`, relógio, servidor) montadas num
   launcher Android próprio. _(verificação: revisão + manual no emulador)_
3. O APK DEVE usar as imagens e os sons de `cliente/core/assets`, sem cópia
   desses arquivos para outra pasta versionada. _(verificação: revisão +
   manual)_
4. O APK DEVE trazer as bibliotecas nativas para `armeabi-v7a`,
   `arm64-v8a`, `x86` e `x86_64`. _(verificação: listar o conteúdo do APK)_
5. O manifesto DEVE pedir só a permissão `INTERNET`, travar a orientação em
   paisagem e usar o ícone do jogo. _(verificação: revisão + manual)_
6. O ícone DEVE ser gerado por programa no módulo `tools` e commitado, nas
   densidades padrão do Android. _(verificação: teste de existência e
   dimensões no `tools` + revisão)_
7. QUANDO o convidado vencer no Android O SISTEMA DEVE gravar o ranking
   local na pasta privada do app. Ele continua lá ao fechar e abrir o app de
   novo. _(verificação: manual)_
8. QUANDO o usuário fechar o app ou ele for para segundo plano O SISTEMA
   NÃO DEVE travar nem perder o ranking local já gravado.
   _(verificação: manual)_

### R4 — Botões de toque na partida

**História:** Como jogador no celular, quero botões na tela, para mover a
nave, embarcar e abortar sem teclado.

**Critérios de aceitação:**

1. ENQUANTO o jogo estiver no modo toque (só no Android) O SISTEMA DEVE
   mostrar na Partida seis botões: Cima, Baixo, Esquerda, Direita,
   Embarcar e Abortar. _(verificação: manual)_
2. QUANDO o jogador tocar num botão O SISTEMA DEVE executar o mesmo turno
   da tecla equivalente: setas → movimento, Embarcar → `E`, Abortar → `Q`.
   _(verificação: teste da tradução botão → ação)_
3. QUANDO o toque cair fora de todos os botões O SISTEMA NÃO DEVE executar
   turno. _(verificação: teste)_
4. Cada toque DEVE gerar no máximo um turno. Segurar o dedo não repete.
   _(verificação: teste + manual)_
5. ENQUANTO a caixa final estiver visível O SISTEMA NÃO DEVE executar turno
   pelos botões. _(verificação: teste)_
6. O SISTEMA DEVE desenhar cada botão com o seu rótulo ou símbolo, de forma
   legível sobre o fundo. _(verificação: manual)_

### R5 — Layout dos botões na área extra

**História:** Como jogador no celular, quero que os botões não cubram o
mapa, para ver o jogo inteiro.

**Critérios de aceitação:**

1. ENQUANTO estiver no modo toque O SISTEMA DEVE manter visível toda a área
   de 800×600 do jogo, sem cortar, e aproveitar a largura que sobrar em
   telas mais largas que 4:3. _(verificação: manual)_
2. QUANDO a largura extra de cada lado for suficiente para os botões O
   SISTEMA DEVE pôr as quatro setas, em cruz, na faixa da esquerda, e
   Embarcar e Abortar na faixa da direita, com Abortar menor e acima de
   Embarcar. _(verificação: teste do layout)_
3. NESSE caso, nenhum botão DEVE se sobrepor a outro nem à área de 800×600
   do jogo. _(verificação: teste do layout em 16:9, 18:9 e 19,5:9)_
4. SE a largura extra não for suficiente (ex.: 4:3) ENTÃO O SISTEMA DEVE
   pôr os botões nos cantos de baixo, sobre a área do jogo, ainda sem se
   sobreporem entre si. _(verificação: teste do layout em 4:3 + registro
   no tutorial)_
5. QUANDO o tamanho da tela mudar O SISTEMA DEVE recalcular o layout.
   _(verificação: teste com tamanhos diferentes)_

### R6 — Navegação por toque fora da partida

**História:** Como jogador no celular, quero usar o Menu, começar uma
partida, ver o ranking e voltar sem teclado, para jogar como convidado só
com o dedo.

**Critérios de aceitação:**

1. ENQUANTO estiver no modo toque, QUANDO o jogador tocar numa opção do
   Menu O SISTEMA DEVE fazer o mesmo que a tecla do número dela, nos dois
   modos (convidado e logado). _(verificação: teste da opção tocada →
   comando)_
2. QUANDO o Menu estiver pedindo a confirmação de limpar o ranking O
   SISTEMA DEVE mostrar as opções Sim e Não tocáveis, equivalentes a `S` e
   `N`. _(verificação: teste + manual)_
3. QUANDO o jogador tocar no campo do nome da Nova partida O SISTEMA DEVE
   abrir a caixa de texto nativa do Android, já preenchida com o nome
   atual. _(verificação: manual)_
4. QUANDO o jogador confirmar a caixa de texto O SISTEMA DEVE aplicar ao
   texto as mesmas regras da digitação (no máximo 20 caracteres, sem
   caracteres de controle) e mostrar o nome resultante. SE o jogador
   cancelar ENTÃO o nome não muda. _(verificação: teste da operação de
   definir o nome)_
5. QUANDO o jogador tocar na dificuldade O SISTEMA DEVE passar para a
   próxima, em ciclo. _(verificação: teste)_
6. QUANDO o jogador tocar em Começar O SISTEMA DEVE iniciar a partida como
   o `Enter` da etapa de dificuldade. SE o nome estiver vazio ENTÃO vale a
   regra atual ("Piloto Anônimo"). _(verificação: teste)_
7. QUANDO a caixa final da partida ou o Ranking local estiverem na tela e o
   jogador tocar em qualquer ponto O SISTEMA DEVE fazer o mesmo que o
   `Enter`. _(verificação: manual)_
8. QUANDO o jogador apertar o botão Voltar do Android O SISTEMA DEVE fazer o
   mesmo que o `Esc` da tela atual, sem fechar o app de repente. No Menu, o
   Voltar fecha o jogo, como a opção Sair. _(verificação: manual)_
9. As ações por toque DEVEM chamar o mesmo código das teclas: nenhuma
   regra nova de jogo ou de navegação. _(verificação: revisão)_

### R7 — Servidor definido no build do APK

**História:** Como jogador no emulador ou no celular, quero entrar na conta
e enviar a partida, para ver o meu resultado no ranking global.

**Critérios de aceitação:**

1. QUANDO o APK for gerado com `-PservidorPadrao=<endereço>` O SISTEMA DEVE
   usar esse endereço para falar com o servidor. _(verificação: manual)_
2. QUANDO o APK for gerado sem a propriedade O SISTEMA DEVE usar
   `http://10.0.2.2:8080`, o endereço do Mac visto de dentro do emulador.
   _(verificação: revisão + manual no emulador)_
3. O build de debug DEVE permitir HTTP sem criptografia. Qualquer outro
   tipo de build não. _(verificação: revisão dos manifestos)_
4. QUANDO o servidor estiver desligado ou inalcançável O SISTEMA DEVE
   mostrar "não foi possível conectar" e continuar como convidado, como no
   desktop. _(verificação: manual)_
5. O desktop DEVE continuar usando `-Dmissaomarte.servidor`, com padrão
   `http://localhost:8080`. _(verificação: revisão)_

### R8 — Servidor pronto para rodar fora do loopback

**História:** Como equipe, quero subir o servidor na rede local com
variáveis de ambiente, para o celular alcançá-lo sem editar arquivos.

**Critérios de aceitação:**

1. O SISTEMA DEVE ler o endereço e a porta de `SERVER_ADDRESS` e
   `SERVER_PORT`, com padrão `127.0.0.1` e `8080`.
   _(verificação: teste do padrão + manual com `SERVER_ADDRESS=0.0.0.0`)_
2. O `bootJar` DEVE gerar um JAR de nome fixo, sem versão no nome
   (`missao-marte-servidor.jar`). _(verificação: build + revisão)_
3. QUANDO o servidor receber o sinal de parada O SISTEMA DEVE encerrar de
   forma graciosa: termina as requisições em andamento, até um tempo
   limite, antes de fechar. _(verificação: teste da configuração +
   revisão)_
4. As rotas, os formatos e as regras da API NÃO DEVEM mudar: os testes do
   servidor da Fase 5 passam sem alteração. _(verificação: testes)_

### R9 — Documentação da Fase 6

**História:** Como avaliador, quero saber como gerar e instalar o APK, o
que foi adaptado e o que ficou de fora.

**Critérios de aceitação:**

1. O `fases/fase-06-android/README.md` DEVE explicar:
   - os requisitos (JDK 17, Android SDK com plataforma 35 e build-tools
     34.0.0, `ANDROID_HOME`);
   - os comandos (`clean build`, `:lwjgl3:run`, `:android:assembleDebug`,
     `-PservidorPadrao`);
   - como instalar no emulador (`adb install`);
   - como subir o servidor para o celular real (`SERVER_ADDRESS=0.0.0.0`
     e o IP do Mac).
   _(verificação: seguir o README do zero)_
2. O `docs/fase-06-tutorial.md` DEVE cobrir:
   - o reuso entre desktop e Android, mostrando que o launcher monta as
     mesmas dependências;
   - a troca das APIs da API 26;
   - o modo toque e o layout;
   - o servidor no build;
   - a evidência do `assembleDebug`;
   - os cortes desta fase e pelo menos 3 limitações reais, incluindo o
     comportamento em 4:3, as telas que exigem teclado e o servidor fixado
     no build.
   _(verificação: revisão)_
3. O `README.md` da raiz DEVE ganhar a seção da Fase 6.
   _(verificação: revisão)_
