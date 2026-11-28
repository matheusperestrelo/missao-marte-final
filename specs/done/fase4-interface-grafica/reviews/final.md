# Verificação final — fase4-interface-grafica

**Veredito:** APROVADA
**Branch:** feat/fase4-interface-grafica
**Commits da spec:** 19 (709da03..198964c)

Testes em `fases/fase-04-interface-grafica/core/src/test/java/missaomarte/gdx/`
(abreviado como `gdx/` abaixo). Nenhuma verificação com a janela foi feita
pelos agentes: todos os critérios com parte manual dependem do roteiro de QA.

## Cobertura

| Requisito | Critério | Teste(s) / verificação | Situação |
|---|---|---|---|
| R1 | 1 | revisão: `MundoRenderer` desenha terreno, elementos, nave e explosão; `TelaPartida` só repassa delta e chama o desenho | coberto (revisão) |
| R1 | 2 | `visual/RelogioAnimacaoTest.r1_2_quadroEmLacoTrocaACada200ms`, `r1_2_constantes` + QA | coberto |
| R1 | 3 | `visual/DirecaoVisualTest.r1_3_movimentoGira`, `ControlePartidaTest.r1_3_ultimaAcaoGuardaARecebida` (a direção vem da ação, então vale também na borda) + QA | coberto |
| R1 | 4 | `visual/DirecaoVisualTest.r1_4_comecaParaCima`, `r1_4_outrasAcoesNaoMudam` | coberto |
| R1 | 5 | revisão: nenhum `instanceof` em `core/src/main/java/missaomarte/gdx` | coberto (revisão) |
| R2 | 1 | `visual/PosicaoVisualTest.r2_1_*` (2), `visual/MovimentoSuaveTest.r2_1_*` (3) | coberto |
| R2 | 2 | `visual/PosicaoVisualTest.r2_2_deltaGrandePrendeNoAlvo`, `visual/MovimentoSuaveTest.r2_2_deltaGrandePrendeNoAlvo` | coberto |
| R2 | 3 | `visual/PosicaoVisualTest.r2_3_novoAlvoSegueDoPontoAtual`, `visual/MovimentoSuaveTest.r2_3_novoAlvoSegueDoPontoAtual` + QA | coberto |
| R2 | 4 | `MapaGeometriaTest.r2_4_fracionario` | coberto |
| R2 | 5 | inspeção: nenhum import `com.badlogic` em `gdx/visual` (main) | coberto (inspeção) |
| R3 | 1 | `visual/ReacaoTurnoTest.r3_1_prioridadeDoEfeito`, `r3_1_somFinalSeparadoDoEfeito` | coberto |
| R3 | 2 | `visual/ReacaoTurnoTest.r3_2_recusaSemEfeito` | coberto |
| R3 | 3 | `visual/ReacaoTurnoTest.r3_3_explosaoNaPosicaoDaColisao`, `visual/EfeitosPartidaTest.r3_3_*` (3) + QA | coberto |
| R3 | 4 | `visual/ReacaoTurnoTest.r3_4_naveDestruida`, `visual/EfeitosPartidaTest.r3_4_naveSomeAoFimDaExplosao` + QA | coberto |
| R3 | 5 | `visual/EfeitosPartidaTest.r3_5_explosaoFicaNaCelula` (parte da célula) + QA (teclas durante a explosão) | coberto (manual no QA) |
| R3 | 6 | `visual/ReacaoTurnoTest.r3_6_turnoSemEventos`, `ControlePartidaTest.r3_6_ultimoResultadoVazioNaTeclaIgnorada` | coberto |
| R3 | 7 | inspeção: nenhum import `com.badlogic` em `gdx/visual` (main) | coberto (inspeção) |
| R4 | 1 | `visual/ControleMusicaTest.r4_1_primeiroMenuToca` + QA (laço, volume 0,4 em `TrilhaGdx`) | coberto (manual no QA) |
| R4 | 2 | `visual/ControleMusicaTest.r4_2_menuComMusicaTocandoNaoRecomeca` + QA | coberto (manual no QA) |
| R4 | 3 | `visual/ControleMusicaTest.r4_3_fimDaPartidaPausa` + QA | coberto |
| R4 | 4 | `visual/ControleMusicaTest.r4_4_menuRetomaDepoisDaPausa` + QA | coberto |
| R4 | 5 | `visual/ControleMusicaTest.r4_5_abandonoMantemAMusica` | coberto |
| R5 | 1 | `visual/TextoCaixaFinalTest.r5_1_vitoria` + QA | coberto |
| R5 | 2 | `visual/TextoCaixaFinalTest.r5_2_derrota`, `ControlePartidaTest.r5_2_causaDaDerrota` (Fase 4), `visual/ReacaoTurnoTest.r5_4_causa` | coberto |
| R5 | 3 | `visual/TextoCaixaFinalTest.r5_3_resumoComValoresDaSessao` | coberto |
| R5 | 4 | `visual/TextoCaixaFinalTest.r5_4_top10` | coberto |
| R5 | 5 | `visual/EfeitosPartidaTest.r5_5_caixaEsperaMovimentoEExplosao`, `r5_5_caixaSemExplosao` | coberto |
| R5 | 6 | `visual/EfeitosPartidaTest.r5_6_enterSoComCaixaVisivel`, `ControlePartidaTest.r5_6_destinoDoEnter` (Fase 4) + QA | coberto |
| R5 | 7 | `visual/EfeitosPartidaTest.r5_7_somFinalUmaVez`, `r5_7_somDeDerrota` + QA | coberto |
| R6 | 1 | `visual/TextoHudTest.r6_1_barraComPontosETempo`, `r6_1_iconesDeVida` + QA | coberto |
| R6 | 2 | `visual/TextoHudTest.r6_2_*` (3); mensagens e alerta pelos testes da Fase 3 que seguem valendo (`ControlePartidaTest.r4_3_*`, `r4_4_*`, `MensagensPainelTest`) + QA | coberto |
| R6 | 3 | `visual/TextoHudTest.r6_3_rodape` + QA | coberto |
| R6 | 4 | `visual/TextoHudTest.r6_4_tempoCorre`, `r6_4_tempoParadoNoFim`, `r6_4_formatoDoTempo` | coberto |
| R6 | 5 | QA | manual (roteiro) |
| R6 | 6 | `visual/TextoHudTest.r6_6_leituraNaoMudaASessao` + inspeção (sem `com.badlogic` em `TextoHud`) | coberto |
| R6 | 7 | QA | manual (roteiro) |
| R7 | 1 | QA | manual (roteiro) |
| R7 | 2 | QA | manual (roteiro) |
| R7 | 3 | QA | manual (roteiro) |
| R8 | 1 | `visual/SementeTest.r8_1_mesmaSementeMesmoJogo`, `r8_1_usaONumeroComoSemente` + QA | coberto |
| R8 | 2 | `visual/SementeTest.r8_2_ausenteSorteiaSemAviso` | coberto |
| R8 | 3 | `visual/SementeTest.r8_3_invalidoAvisaESorteia` | coberto |
| R8 | 4 | inspeção de `lwjgl3/build.gradle:19-22` e do README + QA | manual (roteiro) |
| R9 | 1 | `diff -r` Fase 3 × Fase 4 de `domain`, `application`, `infrastructure` (main e test): idênticos | coberto |
| R9 | 2 | inspeção: nenhum teste instancia `Recursos` nem `AssetManager`; o único import `com.badlogic` em teste é `Input.Keys` (constantes) em `MapeadorTeclasTest`, idêntico ao da Fase 3 | coberto |
| R9 | 3 | `.workflow/check.sh` passou | coberto |
| R10 | 1 | inspeção: `fases/fase-04-interface-grafica/README.md` tem rodar, `:tools:gerarAssets`, testes, semente e controles | coberto (inspeção) |
| R10 | 2 | inspeção: `docs/fase-04-tutorial.md` com as 12 seções pedidas e 10 limitações | coberto (inspeção) |
| R10 | 3 | revisão 08-r1 conferiu arquivos e classes citados | coberto (revisão) |

Nenhuma lacuna: todo critério com verificação por teste tem teste; os de
verificação manual estão no roteiro abaixo.

## check.sh

passou (todas as etapas; Fase 4: 239 testes, 221 em `core` e 18 em `tools`, 0 falhas, 0 pulados)

## Pendências

- Decisões fora da spec tomadas na implementação, para o usuário confirmar no QA (itens D1 a D3 do roteiro):
  - notas da tarefa 5 / revisão 05-r1 — remoção de `ControlePartida.linhaFim()`, `CONTINUAR` e `estado()`, com 4 asserções de `linhaFim()` e o teste `r4_1_estadoDoPainel` do `ControlePartidaTest`, e de `TextoPainel`/`TextoPainelTest` (testavam código removido). A remoção das asserções foi decidida em revisão, não pelo usuário.
  - notas da tarefa 6 / revisão 06-r1 — "selecionar" também na tecla 3 do Menu (pedir limpeza); não toca no `Enter` que só passa do nome para a dificuldade, nem no `Esc` fora do Ranking (Nova partida e confirmação de limpeza); toca nas setas mesmo na ponta da lista (sem troca real de dificuldade).
  - notas da tarefa 7 / revisão 07-r1 — `Semente` aplica `trim()` antes do `parseLong` (`" 42 "` vale como 42), sem teste.
- revisão 06-r1 — na tecla 4 (Sair) o "selecionar" provavelmente não é ouvido, porque a janela fecha logo em seguida.
- revisão 05-r1 / tutorial — o painel lateral cresce para baixo sem limite e pode chegar à faixa do rodapé com muitas mensagens e o alerta; layout fixo para mapa 11×11.
- revisões 05-r1 e 08-r1 — `design.md` ainda cita `ControlePartida.CONTINUAR`, que hoje é `TextoCaixaFinal.CONTINUAR` (ajustar na conclusão da spec, se quiser).
- revisão 04-r1 / notas da tarefa 4 — `ControlePartida` depende de `gdx.visual.ReacaoTurno` só para tirar a causa da derrota.
- revisão 01-r1 — uma tecla de movimento depois do fim da partida ainda gira a nave (nenhum turno é executado); conferir no QA se incomoda.
- revisão 01-r1 — `desenharGrade()` segue na `TelaPartida`, coberto pelo terreno.
- Rastreabilidade: `visual/ReacaoTurnoTest.r5_4_causa` testa a causa (R5.2), não o Top 10 (R5.4); `visual/EfeitosPartidaTest.r3_6_semColisaoSemExplosao` testa um turno com movimento, não o caso de R3.6. Os critérios estão cobertos por outros testes; só os nomes estão trocados.
- `fases/fase-04-interface-grafica/README.md` ("Limitações conhecidas") diz que a parte visual foi "conferida só por revisão e no QA manual"; o QA ainda não foi feito.

## Roteiro de QA

### Preparação (Terminal do macOS)

```bash
cd fases/fase-04-interface-grafica        # a partir da raiz do repositório
export JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home
"$JAVA_HOME/bin/java" -version            # deve mostrar 17.x
./gradlew clean build                     # BUILD SUCCESSFUL
```

Com o volume do Mac ligado. Para começar com o ranking vazio (opcional):
`mv ranking.json ranking.json.bak` (devolva no fim com `mv ranking.json.bak ranking.json`).

Para abrir o jogo nos passos abaixo: `./gradlew :lwjgl3:run` (feche a janela
ou use `4` no Menu para sair). A janela tem 800×600.

### Música e telas (R4, R7)

1. Rode `./gradlew :lwjgl3:run` → **esperado:** o Menu abre com a imagem de fundo atrás dos textos, os mesmos textos e a mesma disposição da Fase 3, e a música começa; ela é mais baixa que os efeitos que você ouvirá depois. (R4.1, R7.1)
2. Espere a música acabar uma vez (ou cerca de 1 min) → **esperado:** ela recomeça sozinha, sem silêncio longo. (R4.1, laço)
3. No Menu aperte `2` → **esperado:** som "selecionar"; o Ranking abre com o fundo; a música continua do ponto em que estava, sem recomeçar. Aperte `Enter` → "selecionar" e volta ao Menu. Aperte `2` de novo e saia com `Esc` → "selecionar" de novo. (R4.2, R7.1, R7.2)
4. No Menu aperte `1` → "selecionar"; a Nova partida abre com fundo; a música segue sem recomeçar. Digite `Ana` e apague com `Backspace` algumas letras e redigite → **esperado:** nenhum som ao digitar ou apagar. (R4.2, R7.1, R7.3)
5. Aperte `Enter` (passa do nome para a dificuldade) → **esperado:** nenhum som (decisão D2). Aperte seta para baixo e para cima → "selecionar" a cada troca. Aperte seta para cima até a primeira opção e mais uma vez → toca mesmo sem trocar (decisão D2). Aperte `Esc` → volta ao nome, sem som (decisão D2). (R7.2)
6. Escolha `Médio` e aperte `Enter` → "selecionar"; a Partida abre e a música segue tocando, sem recomeçar. (R4.2, R7.2)

### Partida: animações, giro e movimento (R1, R2)

7. Olhe a partida parada por alguns segundos → **esperado:** a base, os inimigos e o propulsor da nave piscam/alternam quadros em laço, cerca de 5 trocas por segundo; a nave começa virada para cima. (R1.2, R1.4)
8. Aperte `D`, `S`, `A`, `W` (ou as setas) um por vez → **esperado:** a cada tecla a nave (com o propulsor atrás) gira para a direção do movimento e desliza até a célula nova, sem salto e sem passar do ponto; os inimigos também deslizam quando se movem; som de mover a cada passo. (R1.3, R2.1, R2.2, R3.1)
9. Leve a nave até uma borda do mapa (ex.: `A` repetido até a coluna da esquerda) e aperte uma direção que sai do mapa, depois as outras → **esperado:** a nave não sai do lugar, mas gira para cada direção apertada. (R1.3)
10. Aperte `E` numa célula sem passageiro e uma tecla sem uso (`C`, `9`) → **esperado:** a nave não gira; no `E` recusado não toca som; na tecla sem uso não toca som, nada muda e o contador de movimentos não sobe. (R1.4, R3.2, R3.6)
11. Aperte uma sequência rápida de teclas (ex.: `D D D S S` o mais rápido possível) → **esperado:** todos os turnos acontecem (o contador "Movimentos" sobe 5 de uma vez), e o desenho da nave segue do ponto onde está até a posição final, sem travar nem pular células para trás. (R2.3)

### Sons e explosão (R3)

12. Ande até um passageiro e aperte `E` → **esperado:** som de embarque (diferente do de mover); um ícone de vaga passa de livre para ocupada no painel. Leve-o até a base e entregue → som de entrega. (R3.1, R6.2)
13. Ande até um asteroide ou inimigo e colida (com vidas sobrando) → **esperado:** som de colisão (não o de mover) e a explosão animada (4 quadros, rápida, uma vez) **por cima** da célula, com a nave ainda visível; uma vida vira ícone vazio na barra. (R3.1, R3.3, R6.1)
14. Logo após uma colisão, aperte uma direção enquanto a explosão toca → **esperado:** a nave se move na hora e a explosão termina na célula da colisão, não acompanha a nave. (R3.5)

### HUD (R6)

15. Com a partida aberta → **esperado:** barra no topo com 3 ícones de vida (cheios/vazios conforme as vidas), "Pontos: <n>" e "Tempo: <mm:ss>" correndo; painel à direita com "Piloto: Ana", "Dificuldade: Médio", ícones de vaga, "Entregues: x/y", "Restantes: n", "Movimentos: n" e as mensagens do turno; rodapé "WASD/setas: mover · E: embarcar · Q/Esc: sair". (R6.1, R6.2, R6.3, R6.4)
16. Confira os acentos e o "·" em "Médio", "Missão", "Não", "Pontuação", "destruída" → **esperado:** nenhum caractere faltando ou trocado por quadrado. (R6.5)
17. Confira que barra, mapa, painel e rodapé não se sobrepõem, inclusive depois de vários turnos com mensagens e, se aparecer, o alerta de resgatados → **esperado:** nenhum texto por cima de outro, o painel não chega no rodapé. (R6.7)

### Abandono (R4.5)

18. Aperte `Q` (ou `Esc`) durante a partida → **esperado:** volta ao Menu e a música continua tocando, sem pausar nem recomeçar. (R4.5)

### Derrota por pontuação zerada (R5.2, R5.5, R5.6, R5.7, R4.3, R4.4)

19. Nova partida `Médio` (começa com 20 pontos e cada movimento custa 1). Encoste a nave numa borda e aperte a direção contra a borda repetidamente, ou ande sem entregar, até os pontos chegarem a 0 (evite inimigos) → **esperado:** a música pausa; a caixa aparece centralizada sobre o mapa com "GAME OVER", "Pontuação zerada", "Pontos", "Tempo", "Movimentos", "Entregues: x/y" e "Pressione Enter para continuar"; o som de derrota toca uma vez; o tempo da barra para. (R4.3, R5.2, R5.3, R5.7, R6.4)
20. Aperte `Enter` → **esperado:** vai para o Menu e a música volta. (R5.6, R4.4)

### Derrota por nave destruída (R3.4, R5.5)

21. Nova partida `Difícil` (mais inimigos e asteroides) e colida 3 vezes → **esperado:** na terceira colisão toca o som de colisão com a explosão; a nave continua visível durante a explosão e some ao fim dela; só então a música pausa, a caixa "GAME OVER" com "Nave destruída" aparece e toca o som de derrota. (R3.1, R3.4, R5.2, R5.5, R5.7)
22. Antes da caixa aparecer (durante a explosão), aperte `Enter` → **esperado:** nada acontece. Com a caixa visível, `Enter` → Menu, música volta. (R5.6, R4.4)

### Vitória (R5.1, R5.4, R5.6, R5.7)

23. Nova partida `Fácil` (30 pontos, 4 passageiros, capacidade 4). Embarque todos e entregue na base → **esperado:** no último deslize a caixa aparece só quando a nave chega à célula; "MISSÃO CUMPRIDA", resumo, "Você entrou no Top 10!" (ranking com menos de 10 vitórias) e "Pressione Enter para continuar"; música pausa e som de vitória toca uma vez. (R5.1, R5.3, R5.4, R5.5, R5.7)
24. Aperte `Enter` → **esperado:** vai ao Ranking com a nova vitória; `Enter` no Ranking → Menu e a música volta. (R5.6, R4.4)
25. (Opcional) Com 10 vitórias melhores no ranking, vença com pontuação baixa → **esperado:** a caixa não mostra "Você entrou no Top 10!". (R5.4)

### Semente (R8)

26. Feche o jogo e rode `./gradlew :lwjgl3:run -Pmissaomarte.semente=42`. Comece uma partida `Médio` com o nome `Ana`, tire um print (`Cmd+Shift+4`) do mapa e aperte `D`, `W`, `A` anotando onde os inimigos ficam. Feche e rode de novo o mesmo comando com o mesmo nome, dificuldade e teclas → **esperado:** o mesmo mapa e as mesmas posições dos inimigos. (R8.1, R8.4)
27. Rode `./gradlew :lwjgl3:run -Pmissaomarte.semente=abc` → **esperado:** o terminal mostra `Semente inválida: abc; usando sorteio` e o jogo abre normalmente, com mapa sorteado. (R8.3)
28. Rode `./gradlew :lwjgl3:run` duas vezes sem a semente → **esperado:** mapas diferentes, sem aviso. (R8.2)
29. (Decisão D3) Rode `./gradlew :lwjgl3:run "-Pmissaomarte.semente= 42 "` → **esperado:** sem aviso e o mesmo mapa do passo 26.

### Decisões fora da spec, para o usuário confirmar

- **D1.** Na tarefa 5 foram removidos `ControlePartida.linhaFim()`, `ControlePartida.CONTINUAR` e `ControlePartida.estado()`, o `TextoPainel` e o `TextoPainelTest`, as 4 asserções de `linhaFim()` e o teste `r4_1_estadoDoPainel` do `ControlePartidaTest` (testavam o painel antigo, substituído pelo HUD e pela caixa final). Confirmar se aceita a remoção desses testes da Fase 3 copiados para a Fase 4.
- **D2.** Som "selecionar": toca na tecla 3 do Menu (pedir limpeza, tratada como escolher opção); **não** toca no `Enter` que passa do nome para a dificuldade; **não** toca no `Esc` fora do Ranking (Nova partida, confirmação de limpeza); toca nas setas da dificuldade mesmo na ponta da lista, sem troca real. Verificado nos passos 3 a 5. Confirmar se é isso que você quer.
- **D3.** A semente passa por `trim()` antes da conversão: `" 42 "` vale como 42 (passo 29). Não há teste para esse caso. Confirmar se mantém (e então vale um teste) ou se espaços devem dar aviso.

## Próximos passos

- APROVADA: QA pelo usuário (roteiro acima, incluindo D1 a D3), merge, e conclusão da spec (active/ → done/), ajustando a menção a `ControlePartida.CONTINUAR` no `design.md` se quiser.
- Se o QA rejeitar alguma das decisões D1 a D3 ou achar sobreposição no HUD, o ajuste vai para o Planejador como ajuste ou spec nova.
