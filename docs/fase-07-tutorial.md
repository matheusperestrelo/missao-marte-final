# Fase 7: escudo que absorve a próxima colisão

Código: [`fases/fase-07-evolucao/`](../fases/fase-07-evolucao/). Escopo e
decisões: [`docs/fase-07-escopo.md`](fase-07-escopo.md).

## O que foi feito

A missão agora gera um item `S`. Ao alcançar sua célula, a nave coleta o
escudo e ganha uma carga. A próxima colisão com asteroide ou inimigo consome
a carga sem reduzir as vidas. A colisão seguinte volta ao comportamento
normal. O HUD informa se a carga está disponível.

O estado foi reunido em `application/Placar`, que mantém pontos, movimentos
e a carga defensiva. A missão e o novo elemento ficam no domínio; a sessão
orquestra a regra e publica os eventos do turno. A camada libGDX só desenha
o item e apresenta mensagens.

## Decisão de arquitetura

A regra ficou em `domain`/`application`, não nas telas. Isso permite testar
coleta, consumo e integração usando uma missão controlada e dublês de
`Random` e `Clock`, sem abrir janela, inicializar OpenGL ou tocar áudio.

O escudo é sorteado depois dos passageiros, asteroides e inimigos. Assim, as
chamadas a `Random` que posicionavam os elementos antigos permanecem na mesma
ordem, e os testes de compatibilidade comparam as posições da Fase 6 para
várias sementes e dificuldades.

## Três inimigos novos

| Inimigo | Símbolo | Como age | Efeito ao encontrar a nave | Como despistar |
|---|---|---|---|---|
| Patrulheiro | `R` | Anda uma casa por turno em linha reta e dá meia-volta na borda; o desenho aponta para o sentido da ronda | Tira uma vida | É previsível: espere ele passar para cruzar a linha |
| Caçador | `H` | A cada 2 turnos dá um passo em direção à nave, pelo eixo mais distante (empate: horizontal) | Tira uma vida | Anda na metade do seu ritmo; o radar do HUD (`Caçador: a N casas`) mostra a distância |
| Pirata espacial | `$` | Anda ao acaso, como o inimigo `X` | Com gente a bordo, leva o último passageiro de volta a uma casa livre do mapa (com os pontos do embarque) e foge; não tira vida. Com a nave vazia, só passa | Entregue antes de encher a nave; o escudo o repele |

Distribuição: Fácil tem 1 patrulheiro; Médio, 1 patrulheiro e 1 caçador; Difícil, os três. O escudo absorve a colisão com qualquer um deles.

A extensão usou o mesmo ponto de apoio do escudo: a regra no `domain` e na
`application`, testada sem janela. Cada inimigo é uma subclasse de `Perigo` que
sobrescreve `agir` (como se move) e, no caso do pirata, `efeito` (roubo em vez de
dano). A `Missao` só chama `agir` em cada perigo, sem saber o tipo (polimorfismo).
O pirata é o único caso em que a `Missao` precisa do tipo concreto, para fazê-lo
fugir depois do roubo.

Testes novos: `CacadorTest`, `PatrulheiroTest`, `MissaoPirataTest` e
`GameSessionInimigosTest` (perseguição, ronda e meia-volta, roubo, repelido pelo
escudo, nave vazia), além de casos em `DificuldadeTest`, `MissaoFactoryTest`,
`TextoHudTest`, `MensagensPainelTest`, `ReacaoTurnoTest`, `MovimentoSuaveTest`,
`DirecaoVisualTest` e `ImagemTest`.

## Cenários

| Cenário | Clima | Regra |
|---|---|---|
| Marte (padrão) | Terreno vermelho e céu estrelado | A de sempre, sem mudança |
| Deserto de Sóis Gêmeos | Crepúsculo com dois sóis e dunas | A cada 4 turnos uma ventania empurra a nave uma casa para leste; o HUD conta os turnos (`Ventania em N turnos`). Ser soprado para a base entrega os passageiros |
| Planeta Gelado | Noite polar com aurora e piso de gelo | Gelo escorregadio: cada movimento leva a nave duas casas (uma se a segunda estiver bloqueada), pelo custo de um ponto. Só a casa final conta para embarque, escudo e colisão |
| Fortaleza Orbital | Casco de estação com placas de metal | Pilares de aço nas casas com x e y pares e diferentes de zero; nave e inimigos não atravessam. O patrulheiro dá meia-volta no pilar e o caçador contorna pelo outro eixo |

A escolha fica na tela Nova partida: setas para cima e para baixo trocam a dificuldade, setas para a esquerda e para a direita trocam o cenário (no toque, basta tocar no cenário). O fundo da tela já mostra o cenário escolhido.

As regras ficam no domínio (`Cenario`, `Mapa`, `Missao`) e na `GameSession`;
a tela só escolhe o cenário e desenha o fundo, o terreno e os pilares.

Testes novos: `CenarioTest` e `GameSessionCenariosTest` (pilares, gelo, vento,
entrega pelo vento, Marte inalterado, fábrica sem nada sobre pilar), além de
casos em `FormularioNovaPartidaTest`, `TextoHudTest`, `MensagensPainelTest` e
`VisualCenarioTest`.

## Guia visual dos sprites

Unidades, itens e ícones do HUD seguem um único guia de estilo, centralizado em
`tools/.../Sprites.java`: luz vinda do alto à esquerda (degradê do claro ao
escuro e um reflexo branco), contorno escuro de 2 px (1,5 px nos ícones de
24 px), sombra elíptica sob o que está pousado e cor por papel (aliados em tons
quentes e neutros, inimigos em vermelho e magenta, perigos em cinza, itens em
ciano). Cada passageiro tem um acessório que o identifica: o professor tem
óculos e livro, o engenheiro tem capacete e chave, e o astronauta tem capacete
com viseira dourada. O escudo já seguia esse padrão e foi mantido. Como antes,
todos os PNGs são gerados por `./gradlew :tools:gerarAssets` e os testes do
`tools` conferem que os arquivos commitados batem com o gerador.

## Tela inicial

A tela inicial ganhou cara de menu de jogo espacial de ação, com arte e nome
próprios:

- **Logotipo:** "MISSÃO MARTE" com letras geométricas inclinadas, acabamento
  metálico e brilho laranja. É desenhado em vetor pelo `tools` (`ArteMenu`),
  sem fonte do sistema, para sair igual em qualquer máquina.
- **Fundo:** nebulosa, Marte com atmosfera e calota polar, uma lua, uma nave-mãe
  no horizonte e um esquadrão.
- **Menu:** fica à esquerda, com as opções em maiúsculas e uma barra laranja
  pulsando na opção destacada.
- **Navegação:** as setas e o Enter passaram a funcionar, e os atalhos
  numéricos e o toque continuam iguais.
- **Movimento:** estrelas próximas passam devagar e, de tempos em tempos, a
  nave do jogo cruza a tela.

A navegação fica no `ControleMenu` (testada em `ControleMenuTest`), e o texto
das opções em `TextoMenu`. A tela só desenha.

## Como verificar

Na pasta `fases/fase-07-evolucao/cliente`:

```bash
./gradlew test
./gradlew clean build
./gradlew :lwjgl3:run
```

O build Android é opcional e depende do Android SDK:

```bash
./gradlew :android:assembleDebug
```

Os testes novos cobrem coleta, colisão absorvida, colisão sem escudo, uso
único, integração na `GameSession`, estado do placar/HUD e compatibilidade
da geração aleatória.

## Limitações

O cenário não vai para o ranking local nem para o servidor: partidas em
cenários diferentes disputam o mesmo ranking.

O caçador e o patrulheiro podem atravessar a nave sem colidir quando os dois
trocam de casa no mesmo turno (a colisão é checada só na posição final, como no
inimigo da Fase 6). O pirata não tem som próprio: o roubo usa o som de colisão.

A melhoria oferece uma única carga por missão. Não existe recarga, escolha
manual de ativação, escudo permanente, som ou animação dedicada. O servidor
não participa da regra porque o resultado da partida continua sendo enviado
pelo fluxo existente.