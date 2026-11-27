# Fase 4: interface gráfica, sons e efeitos

Código: [`fases/fase-04-interface-grafica/`](../fases/fase-04-interface-grafica/). Como executar: [README da fase](../fases/fase-04-interface-grafica/README.md). A base é a [Fase 3](fase-03-tutorial.md) (telas, controles e ranking Top 10), que continua valendo; este documento só explica o que a Fase 4 acrescenta.

## 1. Módulos `core`, `lwjgl3` e `tools`

A Fase 4 é um projeto Gradle de três módulos (`settings.gradle`: `include 'core', 'lwjgl3', 'tools'`):

| Módulo | O que fica nele | Dependências |
|---|---|---|
| `core` | Todo o jogo: `domain`, `application`, `infrastructure` e `missaomarte.gdx` (telas, `MundoRenderer`, `HudRenderer`, `Recursos`, `TrilhaGdx`), mais `gdx.catalogo` e `gdx.visual`. Os assets ficam em `core/assets` | `api "com.badlogicgames.gdx:gdx:$gdxVersion"`; JUnit 5 só para teste |
| `lwjgl3` | `Lwjgl3Launcher`, o `main` do desktop | `project(':core')`, `gdx-backend-lwjgl3` e `gdx-platform:natives-desktop` |
| `tools` | `GeradorAssets`, `GeradorImagens`, `GeradorSons` e `Wav`: geram os arquivos de `core/assets` | `project(':core')` (só para ler o catálogo); JUnit 5 para teste |

O `tools` é ferramenta de build: o `lwjgl3` não depende dele, então não entra no jogo empacotado. A tarefa `./gradlew :tools:gerarAssets` (registrada em `tools/build.gradle`) roda `GeradorAssets` apontando para `core/assets`.

No `lwjgl3/build.gradle`, `sourceSets.main.resources.srcDirs += core/assets` põe os assets no classpath, de onde `Gdx.files.internal` os encontra. O `run` mantém `workingDir` na raiz da fase (para o `ranking.json`), o `-XstartOnFirstThread` no macOS e agora repassa a semente (seção 9).

O `core` continua sem backend de plataforma, e a lógica fica fora do libGDX: o gate `.workflow/check.sh` proíbe `com.badlogic` em `domain`, `application` e `infrastructure`. A Fase 4 vai além por convenção: o pacote `gdx.visual` e o `gdx.catalogo` também não importam `com.badlogic`, e por isso têm teste sem janela.

## 2. Assets gerados por programa e commitados

Nenhuma imagem ou som é de terceiros. O módulo `tools` desenha as imagens por programa (`GeradorImagens`) e sintetiza os sons em WAV (`GeradorSons`, `Wav`). Os arquivos gerados **ficam commitados** em `core/assets/imagens/*.png` e `core/assets/sons/*.wav`, junto do `core/assets/CREDITOS.md`: quem clona o repositório roda o jogo sem gerar nada.

Três decisões sustentam isso:

- **Geração determinística.** Duas execuções produzem os mesmos pixels. Isso permite comparar o commitado com o gerado.
- **Os testes vigiam a deriva.** Em `tools/src/test/java/missaomarte/tools/`: `GeradorAssetsTest` (gera todos os arquivos do catálogo, duas execuções iguais, commitados iguais ao gerado), `ImagensAssetsTest` (dimensões do catálogo, faixas de quadros iguais, cantos transparentes nos elementos e fundo/terreno opacos), `SonsAssetsTest` e `CreditosTest` (o `CREDITOS.md` lista todos os arquivos e o comando e é igual ao que o gerador escreve). Se alguém muda o gerador e esquece de regerar, o teste falha.
- **O catálogo é a fonte única.** Gerador, testes e jogo leem os mesmos enums (seção 3), então não existe lista duplicada de nomes de arquivo.

Animações são uma imagem larga com quadros iguais lado a lado: `propulsor`, `base` e `inimigo` têm 2 quadros em laço e `explosao` tem 4.

## 3. Catálogo sem libGDX e `Recursos` com `AssetManager`

`gdx.catalogo.Imagem` e `gdx.catalogo.Som` são enums puros. `Imagem` guarda, para cada imagem, o caminho, o número de quadros, a largura e a altura de um quadro e se anima em laço; `Som` guarda o caminho e se é a música (`musica()`). Como não usam libGDX, tanto o `tools` quanto o `ImagemTest` os leem sem abrir janela.

`Recursos` (`gdx/Recursos.java`) é a ponte para o libGDX:

| Método | O que faz |
|---|---|
| `carregar()` | Enfileira **todo** o catálogo no `AssetManager` (`Texture` para cada `Imagem`; `Music` para `Som.MUSICA`, `Sound` para os demais) e chama `finishLoading()` |
| `textura(Imagem)` | A textura carregada |
| `quadro(Imagem, i)` | `TextureRegion` do quadro `i` da faixa, calculado com a largura e a altura do catálogo |
| `som(Som)` e `musica()` | O `Sound` de cada efeito e o `Music` da trilha |
| `dispose()` | Libera o `AssetManager` |

**Carga única e `dispose()`.** `MissaoMarteGame.create()` cria o `Recursos` e chama `carregar()` uma vez; as telas só **pedem** texturas e sons e nunca carregam nem liberam. `MissaoMarteGame.dispose()` chama `recursos.dispose()` no encerramento, junto com o batch, o `ShapeRenderer` e a fonte. Arquivo ausente lança erro com o caminho já no `create()`, e não no meio de uma partida. É a mesma regra da Fase 3 (quem cria recursos de GPU é o jogo, e só ele os libera), agora aplicada também a texturas e áudio.

## 4. Símbolo → imagem, sem `instanceof`

Os elementos do mapa já têm um símbolo (`ElementoMapa.simbolo()`), e `Imagem.doSimbolo(char)` mapeia o símbolo para a imagem: `@` nave, `P` professor, `E` engenheiro, `T` astronauta, `#` asteroide, `X` inimigo, `L` base. Símbolo desconhecido cai em `Imagem.GENERICA`. O `MundoRenderer` não pergunta a classe do elemento (nenhum `instanceof`); um tipo novo vira, no pior caso, a imagem genérica, sem quebrar o desenho.

A única exceção é a nave, que o `MundoRenderer` identifica por `TipoElemento.NAVE` para desenhá-la por último, com o propulsor atrás.

## 5. Desenho fora da tela e HUD só lendo a sessão

A `TelaPartida` ficou fina: recebe a tecla, entrega ao `ControlePartida`, avança os relógios e chama dois renderizadores.

| Classe | Responsabilidade |
|---|---|
| `MundoRenderer` | Desenha o mapa: terreno em cada célula; base e demais elementos; nave por último, com o propulsor atrás, os dois girados pela direção; explosão por cima. Escolhe o quadro pelo `RelogioAnimacao` quando a imagem `emLaco()` |
| `HudRenderer` | Barra superior, painel lateral, rodapé e caixa final |
| `MapaGeometria` | Converte célula em pixel (agora também `x(float)` e `y(float)` para posições fracionárias) |

"Fora da tela" quer dizer que o desenho não decide nada: o que desenhar vem de classes testadas.

**HUD só lendo a sessão.** `gdx.visual.TextoHud` recebe a `GameSession` e só **lê** (o `TextoHudTest` confere que ler não muda o estado). Ele produz os textos da barra (`Pontos`, `Tempo` em `mm:ss`), a contagem de vidas cheias e vazias (3 − vidas), o painel (`Piloto`, `Dificuldade`, `Entregues`, `Restantes`, `Movimentos`), as vagas ocupadas e livres e o `RODAPE`. O `HudRenderer` só transforma esses dados em ícones (`vida_cheia`/`vida_vazia`, `vaga_ocupada`/`vaga_livre`) e texto. O tempo para de correr quando a partida termina (`TextoHudTest.r6_4_tempoParadoNoFim`).

**Layout (800×600).** Barra superior em y 564–600, mapa 11×11 de 48 px com origem em (16, 36), painel lateral a partir de x 560 (230 px de largura) e rodapé a partir de y 24. São coordenadas fixas no `HudRenderer` e na `TelaPartida`; funcionam porque o mapa é fixo em 11×11.

**Caixa final.** `TextoCaixaFinal` monta as linhas (título "MISSÃO CUMPRIDA" ou "GAME OVER", causa só na derrota, pontos, tempo, movimentos, entregues, "Você entrou no Top 10!" só se entrou e "Pressione Enter para continuar"). `HudRenderer.desenharCaixaFinal` a desenha como um retângulo escuro semitransparente de 360×240 centralizado sobre o mapa.

## 6. Movimento suave com a lógica do tempo sem libGDX

A lógica do jogo executa o turno **na hora**; só o desenho desliza. Em `gdx.visual`:

| Classe | O que faz |
|---|---|
| `PosicaoVisual` | Posição desenhada (`float x, y`). `mirar(x, y)` define o alvo; `avancar(delta)` anda `CELULAS_POR_SEGUNDO = 12` células por segundo e **prende no alvo** se passaria (um `delta` enorme não ultrapassa) |
| `MovimentoSuave` | Um `PosicaoVisual` por elemento, em `IdentityHashMap`. `sincronizar(elementos)`: elemento novo nasce já na posição lógica, conhecido recebe novo alvo e os que saíram do mapa (passageiro embarcado) são removidos. `todosChegaram()` diz se tudo alcançou o alvo |
| `RelogioAnimacao` | Tempo acumulado; `quadroEmLaco(quadros, segundosPorQuadro)` devolve o quadro do laço (`LACO = 0.2f`; `EXPLOSAO = 0.08f`) |
| `DirecaoVisual` | Última direção de movimento: começa para cima; só ações de movimento a mudam (`E` e tecla ignorada não giram); `graus()` dá 0, 90, 180 ou 270 |

`MovimentoSuave` não olha tipo nem classe: suaviza qualquer elemento cuja posição lógica mudou (na prática, a nave e os inimigos). Com teclas rápidas, cada toque executa seu turno e o desenho apenas alcança o alvo atual, partindo de onde está; novo alvo no meio do caminho segue do ponto atual (`PosicaoVisualTest.r2_3_novoAlvoSegueDoPontoAtual`). A direção da nave fica na camada `gdx`, e não no `domain`, para não mudar a `Nave` só por causa do desenho. Nada disso importa libGDX: o `delta` é um `float` que a `TelaPartida` repassa.

## 7. Eventos do turno → som e efeitos

Cada turno produz um `ResultadoTurno` com eventos. `ReacaoTurno.de(resultado, posicaoNave)` os traduz, sem libGDX, no que a tela deve fazer:

| Método | Resultado |
|---|---|
| `efeito()` | **Um** efeito sonoro por turno, por prioridade: colisão > entrega > embarque > movimento. Recusas e turno vazio não tocam |
| `explosao()` | Célula da nave no turno com `COLISAO` |
| `naveDestruida()` | `DERROTA_NAVE_DESTRUIDA` |
| `somFinal()` | `VITORIA` toca `Som.VITORIA`; qualquer `DERROTA_*`, `Som.DERROTA` |
| `causa()` | "Nave destruída" ou "Pontuação zerada" |

Um som por turno foi escolha de projeto: movimento, entrega e colisão no mesmo turno virariam ruído, e o som de derrota tocaria antes de a explosão acabar.

`EfeitosPartida` guarda o que dura no tempo: a explosão (4 quadros de 0,08 s, uma vez, na célula da colisão, com a nave **visível**), o sumiço da nave só depois da explosão numa destruição (`naveVisivel()`), `caixaVisivel(partidaTerminada, movimentoChegou)` (terminada, sem explosão e com o movimento no alvo) e `consumirSomFinal()`, que entrega o som de vitória ou derrota **uma única vez**, no primeiro quadro em que a caixa fica visível.

A `TelaPartida.keyDown` fecha o ciclo: tecla → `ControlePartida.tecla` → `DirecaoVisual.registrar` → `ReacaoTurno` → toca `recursos.som(...)` e entrega a reação ao `EfeitosPartida`. `Enter` só navega quando a caixa está visível; antes disso é ignorado. Como `ControlePartida` guarda `ultimoResultado()` e `ultimaAcao()` (vazios quando a tecla foi ignorada), tecla ignorada não gera reação nem som.

## 8. Música

A música é um `Music` em laço, a 40% do volume (efeitos a 100%), de `core/assets/sons/musica.wav`. A decisão de quando tocar fica fora do libGDX:

- `Trilha` é uma porta (`tocar()`, `pausar()`); `TrilhaGdx` a implementa sobre o `Music` do `Recursos` (`setLooping(true)`, `setVolume(0.4f)`).
- `ControleMusica` usa só a porta: `aoAbrirMenu()` toca se ainda não estiver tocando (não recomeça ao trocar de tela) e `aoTerminarPartida()` pausa. Abandonar a partida não chama nada, então a música continua.
- `MissaoMarteGame` liga tudo: chama `aoAbrirMenu()` em `create()` e em `irParaMenu()`; a `TelaPartida` chama `aoTerminarPartida()` quando a sessão termina. A música volta ao abrir o Menu.

O `ControleMusicaTest` usa uma `Trilha` falsa que conta chamadas, então pausa e retomada são testadas sem áudio. O laço e o volume em si só se confirmam ouvindo.

## 9. Semente

Para repetir um mapa, o `Lwjgl3Launcher` lê a propriedade do sistema `missaomarte.semente` e chama `Semente.random(valor, aviso)` (em `gdx.visual`, sem libGDX):

| Valor | Resultado |
|---|---|
| ausente (`null`) | `new Random()`, sorteio normal |
| inteiro (`Long.parseLong`, depois de `trim()`) | `new Random(n)`: mesmo mapa e mesmas posições de inimigos |
| inválido | `aviso` recebe `Semente inválida: <valor>; usando sorteio` e usa `new Random()` |

O `lwjgl3/build.gradle` repassa `-Pmissaomarte.semente=N` do Gradle como propriedade do sistema da JVM do `run`: `./gradlew :lwjgl3:run -Pmissaomarte.semente=42`. A leitura fica no launcher, a raiz de composição desde a Fase 3, e não dentro do `core`. O `SementeTest` prova que duas sessões com a mesma semente têm o mesmo mapa e as mesmas posições após 5 turnos.

## 10. Mudanças em relação à Fase 3

| Mudança | Detalhe |
|---|---|
| **Módulo `tools`** | Novo, gera `core/assets`. Fora do jogo empacotado |
| **Assets** | `core/assets` (16 imagens, 8 sons, `CREDITOS.md`) e `gdx.catalogo`; `Recursos` carrega tudo uma vez |
| **`gdx.visual`** | Pacote novo com a lógica de apresentação sem libGDX |
| **Desenho da Partida** | `TelaPartida` perde o desenho do mapa e do painel; ele vai para `MundoRenderer` e `HudRenderer` |
| **Painel antigo removido** | `TextoPainel` e `TextoPainelTest` saíram, junto com `ControlePartida.estado()`, `linhaFim()` e `CONTINUAR`, as asserções de `linhaFim()` e o teste `r4_1_estadoDoPainel` do `ControlePartidaTest`, que só testavam esse código. `TextoHud` e `TextoCaixaFinal` os substituem |
| **`ControlePartida`** | Guarda também `ultimoResultado()`, `ultimaAcao()` e `causa()`; a regra do jogo não mudou |
| **Caixa final** | Aparece só depois de o movimento chegar e a explosão terminar; `Enter` é ignorado até lá (na Fase 3 era imediato) |
| **Menu, Nova partida e Ranking** | Ganham o fundo (`TelaBase.desenharFundo()`) e o som "selecionar" (`tocarSelecionar()`); disposição e textos iguais |
| **Semente** | `-Pmissaomarte.semente=N` |
| **Intactos** | `domain`, `application` e `infrastructure` (o gate `check.sh` os vigia); mapa fixo 11×11; teclas |

## 11. Testes

São **221 testes JUnit 5 no `core`** e **18 no `tools`**. Nenhum abre janela, usa OpenGL ou toca áudio.

| Onde | Classes de teste novas da Fase 4 (quantidade) |
|---|---|
| `core`, `gdx.visual` | `RelogioAnimacaoTest` (2), `DirecaoVisualTest` (3), `PosicaoVisualTest` (4), `MovimentoSuaveTest` (5), `ReacaoTurnoTest` (7), `EfeitosPartidaTest` (11), `ControleMusicaTest` (5), `TextoHudTest` (10), `TextoCaixaFinalTest` (4), `SementeTest` (4) |
| `core`, `gdx.catalogo` | `ImagemTest` (8) |
| `core`, `gdx` | `MapaGeometriaTest` (7, com os casos fracionários) e `ControlePartidaTest` (21) ampliados |
| `tools` | `GeradorAssetsTest` (3), `ImagensAssetsTest` (6), `SonsAssetsTest` (7), `CreditosTest` (2) |

Os testes novos levam o ID do critério da spec no nome (por exemplo `r2_3_novoAlvoSegueDoPontoAtual`). Os de `gdx.visual` usam `GameSession` real com `Clock` fixo ou relógio manual, e uma `Trilha` falsa para a música.

**Só conferido à mão ou por revisão** (a janela e o áudio não são automatizados):

- animações em laço, giro da nave (inclusive na borda e com `E`), deslize com teclas rápidas;
- sons de mover, embarcar, entregar e colisão, recusa sem som, sons de vitória e derrota;
- explosão com a nave visível e sumiço da nave na derrota por colisão;
- música desde o Menu, sem recomeçar entre telas, pausa no fim e retomada no Menu;
- caixa final centralizada, Top 10 e `Enter` ignorado antes da caixa;
- layout do HUD em 800×600 sem sobreposição, acentos e o "·" do rodapé na fonte padrão;
- fundo e som "selecionar" nas telas de menu, e duas aberturas com a mesma semente mostrando o mesmo mapa.

## 12. Cortes de escopo e limitações reais

1. **Mapa fixo 11×11 e layout fixo.** `MissaoMarteGame.TAMANHO_MAPA = 5` e a Nova partida não pergunta o tamanho. O HUD usa coordenadas fixas para 800×600 (barra de y 564 a 600, mapa em (16, 36), painel em x 560); se o tamanho do mapa variasse, o `LADO = 48f` da `TelaPartida` teria de escalar e a barra superior não caberia.
2. **Visual e som sem teste automático.** `MundoRenderer`, `HudRenderer`, `TrilhaGdx` e as telas dependem de OpenGL e áudio e não têm teste; os testes cobrem as decisões (`gdx.visual`), não o resultado na tela. Erro de desenho só aparece abrindo a janela.
3. **Painel lateral sem limite de altura.** O painel cresce para baixo; com muitas mensagens e o alerta (por exemplo uma vitória com falha ao gravar o ranking), o texto pode chegar ao rodapé, que ocupa a largura toda.
4. **Fonte padrão.** O `BitmapFont()` cobre o Latin-1 (acentos do português), mas não emoji nem setas; por isso o rodapé escreve "setas" por extenso. Trocar por TTF exigiria `gdx-freetype`, dependência nativa que ficou de fora.
5. **Um som por turno.** Em turno com vários eventos só o de maior prioridade toca. A escolha evita ruído, mas movimento e entrega no mesmo turno não soam juntos.
6. **Som "selecionar" um pouco além do pedido.** Na Nova partida ele toca ao apertar cima ou baixo mesmo quando a dificuldade já está na ponta e não troca. A tecla `3` do Menu (pedir limpeza) também toca; `Enter` que só avança do nome para a dificuldade e `Esc` não tocam. São decisões da implementação, sem teste automático.
7. **Semente com espaços.** `Semente.random` aplica `trim()` antes do `parseLong`; essa decisão não estava na spec e não tem teste.
8. **Só teclado, sem pausa e ranking local.** Continuam como na Fase 3: não há mouse, tela de pausa, e o ranking é um arquivo lido a cada consulta, sem proteção contra dois jogos ao mesmo tempo. Segurar uma tecla no Menu ainda repete `keyTyped`.
9. **Acoplamento pequeno.** `ControlePartida` (em `gdx`) usa `gdx.visual.ReacaoTurno` apenas para obter a causa da derrota.
10. **Custo de alocação.** `Recursos.quadro(...)` cria um `TextureRegion` novo a cada chamada, e o `MundoRenderer` chama a cada quadro, para cada célula. É barato em 11×11, mas não escalaria para mapas grandes sem um cache.
