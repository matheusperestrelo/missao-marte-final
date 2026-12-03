# Relatório técnico: Missão Marte

Este relatório resume o projeto da Fase 0 à Fase 7. Os detalhes estão em [arquitetura.md](arquitetura.md) (camadas, regras de dependência e ADRs) e nos tutoriais de cada fase; aqui ficam o resumo, os trechos de código principais, os números de testes e o que ficou por fazer.

## 1. Visão geral e evolução por fase

O Missão Marte é um jogo de resgate em mapa quadrado: a nave embarca passageiros, desvia de asteroides e inimigos e os leva até a base. Partiu de um jogo de console em um único `Main` (Fase 0) e chegou a um jogo gráfico com servidor de ranking e versão para Android.

| Fase | Resultado | Detalhes |
|---|---|---|
| 0 | Jogo de console original, mantido sem alteração; análise e proposta de camadas | [fase-00-arquitetura.md](fase-00-arquitetura.md) |
| 1 | Refatoração em `domain`, `application`, `console` e `infrastructure` | [tutorial](../fases/fase-01-refatoracao/docs/fase-01-tutorial.md) |
| 2 | Gradle 8.7 e testes JUnit 5 sobre o mesmo código | [tutorial](fase-02-tutorial.md) |
| 3 | libGDX: telas, partida e ranking Top 10 local | [tutorial](fase-03-tutorial.md) |
| 4 | Imagens, sons, animação e HUD; assets gerados por programa | [tutorial](fase-04-tutorial.md) |
| 5 | Servidor Spring Boot (contas, partidas, ranking global) e cliente integrado | [tutorial](fase-05-tutorial.md) |
| 6 | Módulo Android com modo toque e servidor configurável | [tutorial](fase-06-tutorial.md) |
| 7 | Evolução livre: escudo coletável que absorve a próxima colisão e três inimigos novos (patrulheiro, caçador e pirata espacial) e quatro cenários para escolher | [tutorial](fase-07-tutorial.md) e seção 6 |

Cada fase é uma pasta nova em `fases/`, copiada da anterior; as anteriores não são alteradas. O `.workflow/check.sh` compila e testa todas e confere que a Fase 0 não mudou.

## 2. Arquitetura e decisões técnicas

As regras de dependência (`domain` só com o JDK; `application` só com `domain`; `infrastructure` sem libGDX nem Android) são verificadas por `grep` de `import` no `check.sh` (ver [arquitetura.md](arquitetura.md), seção 2). O cliente tem os módulos `core`, `lwjgl3`, `android` (só com SDK) e `tools`; o servidor é um projeto Gradle separado, e os dois só compartilham o contrato da API (ADR 6).

**`GameSession.jogar` coordena o turno sem tocar em terminal ou janela** (`application/GameSession.java`, trecho; devolve uma lista de eventos que cada interface traduz):

```java
if (acao.ehMovimento()) {
    nave.mover(acao.direcao(), missao.getMapa());
    pontos--;
    movimentos++;
    eventos.add(new EventoJogo(TipoEvento.MOVIMENTO, null, 0));
    int entregues = missao.desembarcarNaBase();
    if (entregues > 0) {
        eventos.add(new EventoJogo(TipoEvento.ENTREGA, null, entregues));
    }
} else {
    embarcar(eventos);
}
missao.moverInimigos(() -> direcaoSorteada(random.nextInt(4)));
```

O `Random` entra por construtor (ADR 2) e o `domain` só recebe um `Supplier<Direcao>`, então o mesmo código roda no console, no libGDX e no Android, e os testes usam sementes ou missões montadas à mão.

**A porta `ServidorDoJogo` isola o HTTP** (`application/servidor/ServidorDoJogo.java`, trecho). As telas só conhecem a interface; o adaptador `ServidorHttp` (em `gdx/rede`) a implementa e devolve o resultado na thread da interface (ADR 1):

```java
public interface ServidorDoJogo {
    void cadastrar(String nome, String senha, Callback<UsuarioCriado> callback);
    void entrar(String nome, String senha, Callback<Sessao> callback);
    void enviarPartida(Sessao sessao, PartidaConcluida partida, Callback<PartidaRegistrada> callback);
    void carregarRanking(Sessao sessao, Callback<List<LinhaRankingGlobal>> callback);
}
```

**Teclado e toque produzem a mesma `Acao`.** `MapeadorTeclas` (`gdx/MapeadorTeclas.java`) converte a tecla; no Android, `BotaoToque` (`gdx/toque/BotaoToque.java`) faz o mesmo para os botões. A `GameSession` não sabe de onde a ação veio (ADR 4 e 9):

```java
// MapeadorTeclas
case Keys.W:
case Keys.UP:
    return Optional.of(Acao.CIMA);
// BotaoToque
CIMA(Acao.CIMA, "Cima"),
```

**`SegredoJwt` resolve o segredo do token como função pura** (`servidor/infrastructure/SegredoJwt.java`, trecho). Sem a variável `MISSAOMARTE_JWT_SEGREDO` o servidor sobe com segredo aleatório; com menos de 32 bytes, não sobe (ADR 7):

```java
public static SegredoJwt resolver(String valorDaVariavel, SecureRandom random) {
    if (valorDaVariavel == null || valorDaVariavel.isEmpty()) {
        byte[] gerado = new byte[MINIMO_BYTES];
        random.nextBytes(gerado);
        return new SegredoJwt(gerado, true);
    }
    byte[] valor = valorDaVariavel.getBytes(StandardCharsets.UTF_8);
    if (valor.length < MINIMO_BYTES) {
        throw new IllegalStateException(
                "MISSAOMARTE_JWT_SEGREDO precisa ter pelo menos 32 bytes.");
    }
    return new SegredoJwt(valor, false);
}
```

Outras decisões, todas com contexto e alternativas descartadas em [arquitetura.md](arquitetura.md), seção 3: eventos do turno como `record EventoJogo` (ADR 3), `Recursos` com `AssetManager` e assets gerados pelo módulo `tools` (ADR 5), ranking global calculado por consulta (ADR 8), módulo `android` opcional por SDK (ADR 9) e troca das APIs ausentes na API 26 (ADR 10).

## 3. Padrões e princípios

O estudo completo, com os limites de cada aplicação, está na [seção 3 a 5 do tutorial da Fase 1](../fases/fase-01-refatoracao/docs/fase-01-tutorial.md). Resumo, com o que as fases seguintes acrescentaram:

| Princípio ou padrão | Onde | Por quê |
|---|---|---|
| SRP | `FileRankingRepository` (formato do arquivo), `RankingTop5` (regra do Top 5), `DesenhoMapa`, `GameSession` (regras do turno); na Fase 3 em diante, as telas só desenham e os controles (`ControlePartida`, `ControleMenu`...) decidem | Cada classe muda por um motivo; o que é libGDX não entra nas regras |
| OCP | Nova dificuldade é uma constante em `Dificuldade`; novo passageiro é uma subclasse de `Passageiro` | Estende sem mudar `MissaoFactory` nem o desenho. Limite: `TipoElemento` e `Missao` ainda são editados para um elemento novo (foi o que o `Escudo` exigiu na Fase 7) |
| LSP | `Professor`, `Engenheiro`, `Astronauta` no lugar de `Passageiro`; `Asteroide` e `Inimigo` herdam `colideCom` de `Perigo` | A nave e a missão não distinguem o subtipo |
| ISP | `RankingRepository` com 3 operações; `ServidorDoJogo` com 4 | Quem depende da porta usa tudo o que ela declara |
| DIP | `RankingRepository` e `ServidorDoJogo` declaradas em `application` e implementadas fora; `Random` e `Clock` injetados | Testes com dublês em memória; HTTP e arquivo trocáveis |
| GRASP | Controller (`GameSession`), Information Expert (`Missao`, `Nave`), Creator (`MissaoFactory`), Pure Fabrication (`FileRankingRepository`), Polymorphism (`Passageiro`, `ElementoMapa`) | Quem tem os dados faz a conta; sem `instanceof` em cadeia |
| Factory | `MissaoFactory` | Monta o cenário a partir da `Dificuldade` e do `Random` |
| Repository | `RankingRepository` | Persistência atrás de uma interface |
| Value Object | `Posicao` | Coordenada imutável e comparável |
| Injeção de dependência manual | `Main` (Fase 1) e `Lwjgl3Launcher`/`AndroidLauncher` (Fases 3 a 6) | Cada plataforma é uma raiz de composição, sem framework no cliente |

O tutorial da Fase 1 também registra o que **não** é Strategy (a tabela de `Acao.deTexto` e os valores de `Dificuldade`), para não declarar um padrão que não existe.

## 4. Testes e resultados

**Origem dos números.** As contagens das Fases 1 a 6 foram obtidas em 2026-11-29 rodando `bash .workflow/check.sh`, que executa `./gradlew clean build` em cada projeto Gradle (JDK 17; o cliente usa o Wrapper 8.7 e o servidor o 9.8.2). O resultado foi `check.sh: tudo passou`. Os totais vêm da soma de `tests`, `failures`, `errors` e `skipped` dos XML em `build/test-results/test` de cada projeto: **0 falhas, 0 erros e 0 testes ignorados em todos**. As da Fase 7 foram obtidas em 2026-12-01 rodando `./gradlew clean build` no cliente e no servidor da fase (JDK 17), com a mesma soma dos XML e também 0 falhas, 0 erros e 0 ignorados. Os módulos `lwjgl3` e `android` não têm testes.

| Fase | Projeto | Testes automáticos |
|---|---|---|
| 1 | `fases/fase-01-refatoracao` | 0 (só `javac`; o roteiro manual existe, sem resultados preenchidos) |
| 2 | `fases/fase-02-gradle` | 75 |
| 3 | `fases/fase-03-libgdx` (`core`) | 157 |
| 4 | `fases/fase-04-interface-grafica` (`core` 221, `tools` 18) | 239 |
| 5 | `fases/fase-05-servidor-ranking/cliente` (`core` 281, `tools` 18) | 299 |
| 5 | `fases/fase-05-servidor-ranking/servidor` | 107 |
| 6 | `fases/fase-06-android/cliente` (`core` 320, `tools` 21) | 341 |
| 6 | `fases/fase-06-android/servidor` | 111 |
| 7 | `fases/fase-07-evolucao/cliente` (`core` 373, `tools` 21) | 394 |
| 7 | `fases/fase-07-evolucao/servidor` | 111 |

Na versão final (Fase 7, com o escudo, os inimigos novos e os cenários) são **505 testes** (394 no cliente e 111 no servidor); na Fase 6 eram 452. As fases copiam os testes da anterior, então os totais não se somam entre fases. Os números de 2, 4 e 5 conferem com o que os tutoriais registraram nas datas deles (75, 221 mais 18, e 299 mais 107).

**O que é automático.** Regras de `domain` e `application`, controles e lógica de apresentação sem libGDX, JSON e adaptador do cliente com servidor falso, o servidor inteiro (MockMvc com H2 em memória: cadastro, login, token expirado, partidas, ranking) e os assets gerados (os testes do `tools` falham se o commitado diferir do gerado; na Fase 7, a comparação das imagens aceita até 32 por canal em cada pixel, porque o antialiasing do Java2D muda um pouco entre máquinas). Os testes dos critérios das specs levam o ID no nome; os do cliente da Fase 5, feito fora da fila de specs, usam `@DisplayName` descritivo.

**O que é manual.** Nada que dependa de janela, OpenGL, áudio ou aparelho tem teste automático: desenho das telas, animações, sons e música (README e tutorial da Fase 4), e o comportamento no Android (botões, caixa de texto, Voltar, legibilidade). Evidências registradas: o roteiro manual da Fase 0, executado (ver abaixo); o ponta a ponta da Fase 5 com o servidor rodando (cadastro 201, login, envio com `posicaoRanking: 1`, ranking 200; tutorial da Fase 5, seção 5); e o `./gradlew :android:assembleDebug` da Fase 6 (`BUILD SUCCESSFUL`, APK de 2,4 MB com as 4 ABIs, tutorial da Fase 6, seção 4).
O roteiro manual da **Fase 0** foi executado por Matheus Correia com JDK 17: 10 casos, todos OK, registrados em [`docs/analise-inicial.md`](analise-inicial.md), seção 6. O roteiro manual da **Fase 1** (tutorial, seção 9) não foi executado à mão, porque o comportamento é coberto pelos testes automáticos da Fase 2. No Android, os testes foram feitos somente no emulador, sem celular físico; o jogo demorou a carregar e, nas primeiras tentativas, a partida não abriu, sem nenhum erro no log; depois carregou e a partida funcionou normalmente.

## 5. Dificuldades, limitações e melhorias futuras

**Dificuldades** (detalhe e palavras da equipe na [retrospectiva](retrospectiva.md)): rodar o Android (SDK, APK, emulador) na Fase 6; decidir as melhorias da Fase 7; usar um banco local com JPA/Hibernate (H2), que a equipe nunca tinha usado; e manter a separação dos módulos até o fim (libGDX, rede e Android sem contaminar `domain` e `application`).

**Limitações**, consolidadas dos tutoriais:

- **Servidor.** Não executa a lógica do jogo e não prova que a pontuação enviada é legítima; o login não limita tentativas; roda localmente e o token trafega em HTTP puro, sem publicação em nuvem; o ranking global é recalculado em memória a cada consulta (Fase 5, seção 6).
- **Cliente.** Não há tela "Meu histórico", embora o servidor tenha a rota testada; a sessão não sobrevive ao fechar o jogo, por escolha.
- **Interface (Fases 3 e 4).** Mapa e layout fixos (800 x 600); fonte padrão só com Latin-1; painel lateral sem limite de altura; um som por turno; ranking local em arquivo, sem proteção contra dois jogos abertos; desenho, som e música sem teste automático (Fase 4, seção 12).
- **Android (Fase 6).** Toque mínimo: Entrar/Criar conta e Ranking global exigem teclado; endereço do servidor fixado no APK; só APK de debug, com HTTP sem TLS; botões podem cobrir parte do mapa em telas 4:3; sem testes no aparelho (Fase 6, seção 7).
- **Fase 7.** Um único escudo por missão: sem recarga, sem ativação manual e sem som ou animação próprios; o servidor não participa da regra (tutorial da Fase 7, seção "Limitações").
- **Fase 1.** Cinco limitações registradas e deixadas de propósito (tamanho 1 em Médio ou Difícil trava a criação do cenário, `GameSession` sem guarda de estado, nome com vírgula some do ranking, entre outras; tutorial da Fase 1, seção 7).

**Cortes por prazo** (alinhamento de 2026-11-29): na Fase 4, efeitos, repetição de tecla e tecla `M`; na Fase 5, "Meu histórico"; na Fase 6, toque completo e tela de configuração do servidor.

**Melhorias futuras.** Vêm das próprias limitações. Prioridades, nesta ordem: 1) validar a partida no servidor (rodar a sessão lá ou reproduzir os movimentos), para que a pontuação seja legítima; 2) HTTPS e limite de tentativas de login; 3) toque completo e configuração do servidor no aparelho. Outras: tela "Meu histórico", fonte TTF, APK de release e guardas de estado na `GameSession`.

## 6. Fase 7: evolução livre

Integrada em 01/12 (PR #50), em `fases/fase-07-evolucao/`, copiada da Fase 6. Escopo em [fase-07-escopo.md](fase-07-escopo.md) (issue #26) e detalhes em [fase-07-tutorial.md](fase-07-tutorial.md).

**Melhoria.** Cada missão tem um escudo (`S`) numa célula livre. Ao alcançá-lo, a nave ganha uma carga; a próxima colisão com asteroide ou inimigo consome a carga sem tirar vida. Sem carga, a colisão segue a regra da Fase 6. O HUD mostra se a carga está disponível.

**Decisão de arquitetura que facilitou.** A regra ficou em `domain` e `application`: `domain/Escudo` é um elemento do mapa e `Missao` controla a coleta; `application/Placar` guarda pontos, movimentos e a carga; `GameSession` coordena e publica os eventos `ESCUDO_COLETADO` e `COLISAO_ABSORBIDA` (`application/GameSession.java`, trecho):

```java
if (missao.haColisao()) {
    if (placar.consumirEscudo()) {
        eventos.add(new EventoJogo(TipoEvento.COLISAO_ABSORBIDA, null, nave.getVidas()));
    } else {
        nave.perderVida();
        eventos.add(new EventoJogo(TipoEvento.COLISAO, null, nave.getVidas()));
```

A camada libGDX só ganhou a imagem `escudo.png` (gerada pelo `tools`) e as mensagens do painel e do HUD. O escudo é sorteado depois de passageiros, asteroides e inimigos, então a mesma semente gera as mesmas posições da Fase 6. O servidor foi copiado sem mudança funcional.

**Inimigos novos.** Em seguida, a fase ganhou três perigos com comportamento próprio: o **patrulheiro** (`R`) faz ronda em linha reta e dá meia-volta na borda; o **caçador** (`H`) dá um passo em direção à nave a cada 2 turnos, e o HUD mostra a distância; o **pirata espacial** (`$`) não tira vida, mas leva o último passageiro de bordo de volta ao mapa, junto com os pontos do embarque, e foge. A extensão aproveitou o polimorfismo de `Perigo`: cada subtipo sobrescreve `agir(ContextoTurno)` e `efeito()`, e a `Missao` passou a guardar uma única lista de perigos. Eles são sorteados depois do escudo, então a mesma semente mantém as posições antigas. Com eles vieram 26 testes no `core` (`CacadorTest`, `PatrulheiroTest`, `MissaoPirataTest`, `GameSessionInimigosTest` e casos nas classes de apresentação).

**Cenários.** Na Nova partida, o jogador escolhe onde jogar: Marte (o clássico, sem mudança de regra), Deserto de Sóis Gêmeos (a cada 4 turnos uma ventania empurra a nave para leste), Planeta Gelado (a nave desliza uma casa a mais) ou Fortaleza Orbital (pilares de aço que nada atravessa). A regra fica em `domain/Cenario`, no `Mapa` (células bloqueadas) e na `Missao`; a `GameSession` só conta os turnos da ventania, e a camada libGDX só escolhe o fundo e o terreno (`VisualCenario`). Vieram com eles 18 testes no `core` (`CenarioTest`, `GameSessionCenariosTest` e casos no formulário, no HUD e nas mensagens).

**Testes do escudo.** 9 testes novos no `core` (`MissaoEscudoTest`, `GameSessionEscudoTest`, `PlacarTest` e `CompatibilidadeSementeTest`, além de um caso novo em cada um de `TextoHudTest`, `MensagensPainelTest` e `ImagemTest`), cobrindo coleta, colisão absorvida, colisão sem escudo, uso único e compatibilidade da geração aleatória. O workflow `.github/workflows/fase-07.yml` roda `clean build` do cliente e do servidor com JDK 17.

## 7. Participação de cada integrante

Fontes: a tabela confirmada pelo usuário e o `git log` (150 commits sem contar merges, em 2026-11-29: 143 do Matheus, entre as identidades "Matheus Perestrelo Correia" e "Matheus Correia"; 6 de João Gabriel Rocha; 1 de "Andre Felipe" (identidade do commit, o André Felipe da tabela abaixo); 17 PRs integrados, 16 pelo Matheus e 1 por "Felipepss27", o #38). O número de commits mostra onde o histórico foi escrito, não o esforço de cada um.

| Integrante | Participação | Outras contribuições |
|---|---|---|
| Matheus Correia | Fase 0 (análise e arquitetura, #2, #3); Fase 1 (domain, application, console e infra, #4 a #6, contratos e tutorial); Fase 4 (specs 15 e 16); servidor da Fase 5 (specs 13 e 14); Fase 6 (spec 17); planejamento por specs e integração dos PRs | Configuração do repositório, do GitHub Project e das milestones (#1); revisão e merge dos PRs; README final, relatório e retrospectiva (Sprint 5). |
| André Felipe (commits também como "Felipepss27") | Fase 3 (libGDX, telas, ranking Top 10, tutorial; #14, #15, #16, #35, PR #38); Fase 7 (escudo, tutorial e CI da fase; #26, PR #50) | — |
| João Gabriel Rocha | Fase 2 (Gradle, JUnit 5, tutorial; #8, #9, #10); cliente da Fase 5 (porta `ServidorDoJogo`, HTTP e JSON, tela de conta, envio e ranking global, tutorial; #21 a #23, PR #45) | Testes manuais do APK no emulador Android (Fase 6) |
