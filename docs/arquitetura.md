# Arquitetura do Missão Marte

Este documento resume como o projeto evoluiu da Fase 0 à Fase 6, quais regras de dependência valem, por que as decisões principais foram tomadas e onde a Fase 7 pode se apoiar. Os detalhes de cada fase estão nos tutoriais em `docs/` e nos README das pastas em `fases/`; a análise que originou as camadas está em [fase-00-arquitetura.md](fase-00-arquitetura.md).

Os nomes de classe e arquivo citados existem no código da Fase 6 (`fases/fase-06-android/`), salvo quando a seção diz que é de outra fase.

## 1. Evolução do projeto

| Fase | O que muda | Pasta |
|---|---|---|
| 0 | Jogo de console num único `Main` (ponto de partida, imutável) | [`fases/fase-00-console`](../fases/fase-00-console) |
| 1 | Refatoração em `domain`, `application`, `console` e `infrastructure` | [`fases/fase-01-refatoracao`](../fases/fase-01-refatoracao/README.md) |
| 2 | Build com Gradle 8.7 e testes JUnit 5; código idêntico ao da Fase 1 | [`fases/fase-02-gradle`](../fases/fase-02-gradle/README.md) |
| 3 | libGDX: módulos `core` e `lwjgl3`, telas, ranking Top 10 | [`fases/fase-03-libgdx`](../fases/fase-03-libgdx/README.md) |
| 4 | Interface gráfica: imagens, sons, animação; módulo `tools` gera os assets | [`fases/fase-04-interface-grafica`](../fases/fase-04-interface-grafica/README.md) |
| 5 | Servidor Spring Boot (contas, partidas, ranking global) e cliente falando com ele | [`fases/fase-05-servidor-ranking`](../fases/fase-05-servidor-ranking/README.md) |
| 6 | Módulo `android` e modo toque; servidor com endereço configurável | [`fases/fase-06-android`](../fases/fase-06-android/README.md) |

### 1.1 Antes: Fase 0 (console)

O `Main` concentra dez responsabilidades (entrada, regras do turno, desenho, persistência do ranking etc.). Diagrama reaproveitado de [fase-00-arquitetura.md](fase-00-arquitetura.md), seção 3, sem as subclasses de `Passageiro`:

```mermaid
classDiagram
    class Main {
        +main(args)
        -jogarPartida()
        -criarNovaMissao()
        -desenharMapa()
        -loadRanking()
        -saveRanking()
        -parseRankingJson()
    }
    class RankingEntry
    class Missao
    class Nave
    class Passageiro
    class Asteroide
    class Inimigo
    class Dificuldade {
        <<enumeration>>
    }
    class Scanner {
        <<JDK>>
    }
    class Files {
        <<JDK>>
    }
    Missao o-- Nave
    Missao o-- Passageiro
    Missao o-- Asteroide
    Missao o-- Inimigo
    Main *-- RankingEntry
    Main ..> Missao
    Main ..> Dificuldade
    Main ..> Scanner
    Main ..> Files
```

### 1.2 Camadas (Fase 1, mantidas na 2)

```mermaid
flowchart LR
    Main["Main (composição)"] --> console
    Main --> application
    Main --> infrastructure
    console --> application
    console --> domain
    application --> domain
    infrastructure --> application
    infrastructure --> domain
```

O `Main` da Fase 1 (`fases/fase-01-refatoracao/src/missaomarte/Main.java`) cria o `Random`, o repositório, a fábrica e a sessão. A Fase 2 só troca o build: o código de `src/main/java` é o mesmo.

### 1.3 Módulos Gradle do cliente (Fases 3 a 6)

```mermaid
flowchart TB
    subgraph cliente["cliente (Gradle 8.7)"]
        lwjgl3["lwjgl3<br/>Lwjgl3Launcher (desktop)"]
        android["android<br/>AndroidLauncher (só com SDK)"]
        tools["tools<br/>GeradorAssets (build)"]
        core["core<br/>domain, application, infrastructure, gdx"]
        lwjgl3 --> core
        android --> core
        tools --> core
    end
```

- Fase 3: `core` e `lwjgl3`. O console e o `Main` de terminal ficam na Fase 2.
- Fase 4: entra o `tools`, que gera as imagens e os sons de `core/assets` e **não** vai para o jogo.
- Fase 6: entra o `android`, incluído pelo `settings.gradle` só se houver Android SDK.

Cada módulo de plataforma é uma raiz de composição: `Lwjgl3Launcher` e `AndroidLauncher` criam `Random`, `Clock`, `MissaoFactory`, `RankingService` e `ServidorHttp` e entregam ao `MissaoMarteGame` (ver [fase-06-tutorial.md](fase-06-tutorial.md), seção 2).

### 1.4 Cliente e servidor (Fase 5, mantido na 6)

```mermaid
flowchart LR
    subgraph jogo["cliente (Gradle 8.7)"]
        telas["telas e controles (gdx)"]
        porta["ServidorDoJogo (porta)"]
        http["ServidorHttp (gdx/rede)"]
        telas --> porta
        http -. implementa .-> porta
    end
    subgraph srv["servidor (Gradle 9.8.2)"]
        api["api (controllers, DTOs)"]
        app["application (serviços)"]
        dom["domain"]
        infra["infrastructure (JWT)"]
        h2[("H2 em arquivo")]
        api --> app
        app --> dom
        infra -. implementa .-> app
        dom --> h2
    end
    http -- "HTTP + JSON (JWT)" --> api
```

Os dois lados só compartilham o contrato da API (rotas e JSON): não há módulo comum.

## 2. Regras de dependência

| Camada | Pode importar | Não pode importar |
|---|---|---|
| `domain` | só o JDK | `application`, `console`, `infrastructure`, libGDX, Android |
| `application` | `domain` | `console`, `infrastructure`, libGDX, Android |
| `infrastructure` | `domain`, `application` | libGDX, Android |
| `console` (Fases 1 e 2) | `application`, `domain` | (nenhuma regra automática) |
| `gdx` (Fases 3 a 6) | `application`, `domain` | (nenhuma regra automática) |

**Como são verificadas.** A função `camadas` do [`.workflow/check.sh`](../.workflow/check.sh) percorre todos os `.java` de cada fase (exceto as pastas `build`, `.gradle` e `out`) e roda um `grep` nas linhas de `import`. Pelo caminho do arquivo (`*/domain/*`, `*/application/*`, `*/infrastructure/*`) ela procura os pacotes proibidos da tabela e falha se achar algum. O mesmo script compila cada projeto (`./gradlew clean build` em `fases/fase-NN`, `cliente` e `servidor`) e confere que `fases/fase-00-console/src` não mudou. A regra vale também para o servidor, que tem as mesmas pastas `domain`, `application` e `infrastructure`.

**Por quê.**

- O `domain` sem dependências é o que permite os testes sem terminal, disco, janela ou rede, e é o que faz o mesmo jogo rodar no desktop e no Android.
- A `application` sem `infrastructure` obriga a falar com o mundo externo por portas (interfaces), o que troca arquivo por memória nos testes (ADR 1).
- Proibir libGDX e Android fora do `gdx` (e dos launchers) evita que o motor gráfico vaze para as regras. Em `domain`, `application` e `infrastructure` essa regra é executada pelo `check.sh`.
- A camada `gdx` não é vigiada pelo `grep`. A disciplina ali é de projeto: a lógica de navegação e de apresentação fica em classes sem libGDX (ADR 4) e as telas ficam finas.

**Limites do `grep`.** Ele só olha `import`; uma classe em nome totalmente qualificado dentro do código passaria. Também não vigia `console`/`gdx` nem o pacote `api` do servidor.

## 3. Decisões de arquitetura (ADRs)

As alternativas descartadas vêm da seção "Decisões e alternativas descartadas" do `design.md` de cada spec em `specs/done/`.

### ADR 1. Camadas e portas (`RankingRepository`, `ServidorDoJogo`)

- **Contexto:** na Fase 0 a regra do Top 5 conhecia `Files` e o formato do arquivo (problema 2 de [fase-00-arquitetura.md](fase-00-arquitetura.md)). Na Fase 5 o jogo passou a falar com um servidor, e as telas não podem depender de HTTP.
- **Decisão:** a `application` declara a interface e a infraestrutura a implementa. `RankingRepository` (`application/ranking`) é implementada por `FileRankingRepository` (`infrastructure/ranking`), que recebe o `Path` do arquivo. `ServidorDoJogo` (`application/servidor`) é implementada por `ServidorHttp` (`gdx/rede`) e devolve o resultado por `Callback`, na thread da interface. O `Main` da Fase 1 e, depois, os launchers montam as peças.
- **Consequências:** regras e telas são testáveis com dublês em memória; trocar arquivo por outro armazenamento, ou HTTP por outro canal, não toca o domínio. O custo é uma interface e uma classe a mais por porta.
- **Alternativa descartada:** na Fase 1, manter tudo no `Main` ou um `JogoConsole` único, que seria "um novo `Main` gigante" (spec `fase1-console-infra`). Para o ranking, a falha de gravação sobe como `RankingException` e é tratada na camada de apresentação, para a `infrastructure` não imprimir nada.

### ADR 2. `MissaoFactory` com `Random` injetado

- **Contexto:** a Fase 0 usava `new Random()` espalhado, e o sorteio do cenário tornava os testes dependentes da sorte (problema 9 de [fase-00-arquitetura.md](fase-00-arquitetura.md)).
- **Decisão:** o `Random` entra por construtor na `MissaoFactory` (`public MissaoFactory(Random random)`) e na `GameSession` (`GameSession(MissaoFactory, Random, Clock)`). O `domain` não conhece aleatoriedade: `Missao.moverInimigos` recebe um `Supplier<Direcao>`. Nos launchers, `Semente.random(...)` decide entre sorteio livre e semente fixa (`-Pmissaomarte.semente=42` no desktop).
- **Consequências:** testes e depuração com semente fixa dão o mesmo mapa. A ordem das chamadas ao `Random` é parte do contrato: mudá-la muda o jogo para a mesma semente.
- **Alternativa descartada:** passar `Random` ao `domain` (proibido pela spec `fase1-domain`) ou uma lista de direções pré-sorteadas, que obrigaria quem chama a saber quantos inimigos há.

### ADR 3. Eventos do turno (`EventoJogo`)

- **Contexto:** a `GameSession` devolve o resultado do turno (`ResultadoTurno`) e a interface precisa traduzi-lo em mensagens (console) e em sons e animações (libGDX).
- **Decisão:** um `record EventoJogo(TipoEvento tipo, String passageiro, int valor)`, com `TipoEvento` como enum (`MOVIMENTO`, `EMBARQUE`, `ENTREGA`, `COLISAO`, `VITORIA`, as recusas e as duas derrotas). Os eventos já nasceram na Fase 1, e a Fase 4 não precisou mudar o `ResultadoTurno`.
- **Consequências:** console e `gdx` leem a mesma lista, sem `instanceof` em cadeia. Cada motivo novo exige uma constante nova no enum.
- **Alternativa descartada:** hierarquia de classes de evento (em Java 17, sem `switch` com padrões, exigiria `instanceof`) e um enum separado de motivo com a direção do movimento. A direção para girar a nave ficou só na apresentação (`gdx/visual/DirecaoVisual`), para não alterar o `domain`.

### ADR 4. Controles sem libGDX e telas finas

- **Contexto:** testar uma tela libGDX exige janela e OpenGL, que não existem no gate.
- **Decisão:** cada tela (`gdx/telas/TelaMenu`, `TelaPartida`, `TelaConta`...) só desenha e repassa a entrada a um controle sem libGDX (`ControleMenu`, `ControlePartida`, `ControleConta`, `ControleRankingGlobal`, `FormularioNovaPartida`). A lógica de apresentação (`MovimentoSuave`, `ControleMusica` atrás da porta `Trilha`, `TextoHud`) fica em `gdx/visual`, também sem libGDX. Na Fase 6, a geometria dos botões de toque é `gdx/toque/LayoutBotoes`.
- **Consequências:** a navegação, a confirmação de limpar o ranking e o layout dos botões têm teste sem janela, som ou rede. O que é puramente visual ou sonoro continua conferido só no QA manual (limitação registrada no README da Fase 4).
- **Alternativa descartada:** estado dentro das telas (não testável sem OpenGL) e chamar `Music` direto nas telas (não daria para testar pausa e retomada sem áudio).

### ADR 5. `Recursos` com `AssetManager` e assets gerados no `tools`

- **Contexto:** a Fase 4 precisa de imagens, sons e uma música sem depender de arte de terceiros.
- **Decisão:** `gdx/Recursos` carrega tudo num `AssetManager`, com `finishLoading()` antes da primeira tela. O catálogo (`gdx/catalogo/Imagem`, `Som`) está no `core` sem libGDX e define caminho, dimensões e a tabela símbolo → imagem. Os arquivos de `core/assets` são gerados por programa pelo módulo `tools` (`GeradorAssets`, `GeradorImagens`, `GeradorSons`) e **ficam commitados**; os testes do `tools` falham se o commitado diferir do gerado (pixels nas imagens, bytes nos sons). O mesmo módulo gera o ícone do APK (`GeradorIcone`).
- **Consequências:** nenhum crédito ou licença externa; o jogo não gera nada ao rodar. O carregamento síncrono é aceitável porque são poucos arquivos pequenos.
- **Alternativa descartada:** gerador como tarefa `JavaExec` no `core` (misturaria ferramenta de build com o jar do jogo), catálogo duplicado no `tools`, sons de bancos livres (exigiriam créditos por arquivo), comparação por bytes dos PNG (a compressão varia entre JDKs) e tela de carregamento com progresso.

### ADR 6. Dois builds independentes (cliente Gradle 8.7, servidor Gradle 9.8.2)

- **Contexto:** o cliente herda o Gradle 8.7 das fases anteriores; o Spring Boot 4 do servidor exige o Gradle 9.8.2.
- **Decisão:** `fases/fase-06-android/cliente` e `.../servidor` são projetos separados, cada um com o próprio Wrapper e `settings.gradle`. O servidor não usa código do jogo: o enum de dificuldade é duplicado em `servidor/domain/Dificuldade`, o mesmo para o resultado. O `check.sh` roda `./gradlew clean build` em cada um.
- **Consequências:** cada lado compila e é testado sozinho, e o servidor não precisa do libGDX. A duplicação dos enums exige conferir o contrato à mão se um valor mudar.
- **Alternativa descartada:** módulo compartilhado entre cliente e servidor (o escopo exige projetos independentes) e, na Fase 6, um build separado só para o Android (duplicaria a configuração do `core`).

### ADR 7. JWT sem estado, BCrypt, `ProblemDetail` e DTOs `record`

- **Contexto:** o servidor precisa de contas e de rotas protegidas sem guardar sessão.
- **Decisão:** o login devolve um JWT HS256 válido por 2 horas. Quem confere o token é o resource server do Spring Security configurado em `api/ConfiguracaoSeguranca` (`SessionCreationPolicy.STATELESS`, CSRF desligado), com o `JwtDecoder` de `infrastructure/ConfiguracaoJwt`; o id do usuário vem do `sub` (`ResolvedorUsuarioAutenticado`), nunca do corpo. A senha é guardada só como hash BCrypt. Todo erro sai como `ProblemDetail` (`TratadorDeErros`; o 401 de token por `EntradaNaoAutenticada`). Os DTOs de `api/dto` são `record`s. O segredo vem de `MISSAOMARTE_JWT_SEGREDO` (mínimo de 32 bytes), resolvido pela função pura `SegredoJwt`.
- **Consequências:** nenhuma sessão ou cookie, então o CSRF não se aplica. Sem a variável, o servidor sobe com segredo aleatório e os tokens deixam de valer ao reiniciar. O servidor não prova que a pontuação enviada é legítima, e o login não limita tentativas (limitações no README do servidor).
- **Alternativa descartada:** biblioteca `jjwt` com filtro próprio (mais código de segurança à mão); 401 com o corpo vazio padrão do Spring (daria ao cliente um formato a mais para tratar); confiar só na assinatura, sem conferir que o usuário do `sub` ainda existe; devolver o `Page` do Spring na API (JSON grande e que muda entre versões), no lugar do `record` `PaginaPartidasResponse`. Supabase, Swagger e Docker foram descartados no alinhamento.

### ADR 8. Ranking global calculado por consulta

- **Contexto:** o Top 10 global tem uma linha por jogador, com a melhor vitória.
- **Decisão:** `domain/RankingGlobal.calcular` é uma função pura sobre as vitórias com pontuação maior que 0. O mesmo comparador (`ORDEM`: pontuação decrescente, menor duração, partida mais antiga) escolhe a melhor partida de cada jogador e ordena o ranking, e é reusado para calcular a `posicaoRanking` devolvida ao registrar a partida.
- **Consequências:** "melhor vitória" e "posição" nunca divergem, e a regra tem teste sem banco (`RankingGlobalTest`). Todas as vitórias são carregadas a cada consulta, o que serve para o porte do projeto, não para muitos dados.
- **Alternativa descartada:** uma consulta SQL única com agrupamento e janela (`ROW_NUMBER`), mais eficiente, mas difícil de ler e de testar e dependente do banco; e o cliente procurar a própria partida em `GET /api/ranking`, porque a linha não tem `id`.

### ADR 9. Módulo `android` opcional por SDK e modo toque no `core`

- **Contexto:** o jogo precisa rodar no celular sem tirar quem não tem Android SDK do build, e o desktop não pode mudar.
- **Decisão:** o `settings.gradle` do cliente só faz `include 'android'` se achar `ANDROID_HOME`, `ANDROID_SDK_ROOT` ou `sdk.dir` no `local.properties`; sem SDK, mostra um aviso e `clean build` segue passando. O plugin do Android é declarado no `pluginManagement` para só ser baixado quando há SDK. O modo toque fica no `core`: `ModoEntrada` (`TECLADO` ou `TOQUE`) entra no `MissaoMarteGame`, e só o `AndroidLauncher` usa `TOQUE`. Os botões usam `ExtendViewport(800, 600)`; `LayoutBotoes` os põe fora do mapa quando cada faixa lateral tem 150 unidades ou mais, e nos cantos quando não. O endereço do servidor vira `BuildConfig.SERVIDOR_PADRAO` (`-PservidorPadrao`, padrão `http://10.0.2.2:8080`). O HTTP puro é liberado só por um manifesto em `src/debug`.
- **Consequências:** o mesmo `core` serve aos dois launchers. O endereço do servidor fica fixado no APK, e o APK é só de debug (limitações em [fase-06-tutorial.md](fase-06-tutorial.md), seção 7).
- **Alternativa descartada:** propriedade `-Dmissaomarte.toque` no desktop (o usuário decidiu manter o desktop igual); botões sobre o mapa com `FitViewport`; tela de configuração do servidor com `Preferences` (cortada por prazo); `network_security_config` por domínio; mudar o `esc()` do `ControleMenu` para sair (mudaria o desktop; por isso existe `ControleMenu.voltar()`).

### ADR 10. Troca das APIs ausentes na API 26

- **Contexto:** o `minSdk` é 26 (Android 8.0), cujas bibliotecas de execução não têm várias APIs do Java 9+, embora o app compile com Java 17.
- **Decisão:** trocar, em 15 arquivos de `cliente/core/src/main`, `List.of`, `List.copyOf`, `Map.of`, `String.isBlank`, `String.repeat` e `Optional.isEmpty` por equivalentes antigos (por exemplo `Collections.unmodifiableList(Arrays.asList(...))`, `trim().isEmpty()` e `!isPresent()`), mantendo as listas imutáveis. Os `record` ficam. A tabela completa está em [fase-06-tutorial.md](fase-06-tutorial.md), seção 3.
- **Consequências:** o `core` não depende do desugaring para essas APIs. Efeitos colaterais: `trim().isEmpty()` não é idêntico a `isBlank()` para espaços Unicode, e as listas novas aceitam `null`, ao contrário de `List.of`. Os testes existentes seguiram verdes sem alteração.
- **Alternativa descartada:** confiar só no backport do D8 ou ligar o `coreLibraryDesugaring` (o código passaria a depender do comportamento do desugaring).

## 4. Pontos de extensão para a Fase 7

Para uma melhoria própria (por exemplo, um novo tipo de elemento ou de evento), estes são os lugares que o código já prepara, na ordem em que costumam ser tocados:

| Ponto | Onde | O que fazer |
|---|---|---|
| `TipoElemento` | `domain/TipoElemento` | Nova constante com símbolo e nome. A legenda e o desenho leem desse enum, sem lista fixa nas camadas de cima |
| Nova classe de elemento | `domain` (implementa `ElementoMapa`; `Perigo`, `Passageiro` e `Base` são exemplos) | Informar `posicao()` e `tipo()`; o desenho percorre os `ElementoMapa` da `Missao` |
| `TipoEvento` | `application/TipoEvento` e `EventoJogo` | Nova constante e quem a emite na `GameSession`; depois, tratar na tradução de mensagens e em `gdx/visual/ReacaoTurno` |
| `MissaoFactory` | `application/MissaoFactory` | Onde o cenário é montado e as quantidades por `Dificuldade` são lidas. Manter as chamadas ao `Random` na mesma ordem para as sementes antigas continuarem valendo |
| Símbolo → imagem | `gdx/catalogo/Imagem.doSimbolo(char)` e `tools/GeradorImagens` | Nova entrada no enum e imagem gerada (rodar `./gradlew :tools:gerarAssets` e commitar). Símbolo sem imagem cai em `GENERICA` |
| Som | `gdx/catalogo/Som` e `tools/GeradorSons` | Mesma lógica das imagens |

Pontos de atenção:

- O `check.sh` continua valendo: nada de libGDX no `domain`, `application` ou `infrastructure`.
- Se a melhoria exigir um dado novo no servidor, o enum ou o campo correspondente precisa ser duplicado nos dois projetos (ADR 6) e o `requests.http` e o README do servidor atualizados.
- A Fase 7 é uma pasta nova em `fases/`, sem alterar as anteriores.
