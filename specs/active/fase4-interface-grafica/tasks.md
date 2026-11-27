# Tarefas: fase4-interface-grafica

- [x] 1. Desenhar a partida pelo `MundoRenderer`, com base, inimigos e propulsor animados e a nave girando pela direção
  - status: done
  - Fatia vertical: `RelogioAnimacao` e `DirecaoVisual` com TDD em `gdx/visual/`; `ControlePartida` guarda `ultimaAcao()`; `MundoRenderer` assume o desenho do mapa que a spec 15 deixou na `TelaPartida` (terreno, elementos pelo símbolo, nave por último com propulsor atrás, girados).
  - Conferir na janela: animações em laço, nave começa para cima, gira a cada movimento (também na borda), `E` não gira.
  - _Requisitos: R1, R9_
  - notas: Criados `RelogioAnimacao`, `DirecaoVisual` (testes R1.2, R1.3, R1.4), `ControlePartida.ultimaAcao()` (guarda também a tecla ignorada, vazia) e `MundoRenderer`; a `TelaPartida` perdeu o desenho do mapa e só repassa delta, relógio e direção. Desvio do design: como `MovimentoSuave` e `EfeitosPartida` são das tarefas 2 e 3, `MundoRenderer.desenhar(batch, missao, relogio, direcao)` usa a posição lógica e não desenha explosão; o construtor recebe `Recursos` e `MapaGeometria`. Propulsor desenhado antes da nave, com a mesma rotação. Parte manual (animação, giro, borda, `E`) não verificada em janela; R1.1 e R1.5 por revisão.

- [x] 2. Fazer a nave e os inimigos deslizarem entre as células sem a lógica esperar o desenho
  - status: done
  - `PosicaoVisual` e `MovimentoSuave` com TDD; `MapaGeometria` com `x(float)`/`y(float)` e testes fracionários; `MundoRenderer` passa a usar a posição desenhada.
  - Conferir na janela: teclas rápidas executam todos os turnos, e o desenho alcança sem passar do alvo.
  - _Requisitos: R2, R9_
  - notas: Criados `PosicaoVisual` e `MovimentoSuave` (testes R2.1, R2.2, R2.3, incluindo elemento novo e removido) e `MapaGeometria.x(float)`/`y(float)` (teste R2.4); `MundoRenderer.desenhar` passou a receber o `MovimentoSuave` e desenha na posição desenhada; `TelaPartida` sincroniza e avança o movimento a cada quadro. A lógica segue executando o turno na hora (R2.3 vale por construção, sem espera do desenho). Sem desvios do design. Parte manual (teclas rápidas, alcance sem passar do alvo) não verificada em janela. Observação: o teste R2.4 estava com a expectativa errada na 1ª rodada (esqueci o `min`); corrigi o teste novo antes do commit.

- [x] 3. Responder aos eventos do turno com o efeito sonoro e a explosão
  - status: done
  - `ReacaoTurno` e a parte de explosão do `EfeitosPartida` com TDD; a `TelaPartida` toca `recursos.som(...)` e o `MundoRenderer` desenha a explosão por cima; nave some ao fim da explosão na destruição.
  - Conferir na janela: sons de mover, embarcar, entregar e colisão; recusa de embarque sem som; explosão com nave visível; derrota por colisão.
  - _Requisitos: R3, R9_
  - notas: Criados `ReacaoTurno` (R3.1, R3.2, R3.3, R3.4, R3.6, R5.4) e `EfeitosPartida` só com a parte da explosão (R3.3, R3.4, R3.5; `caixaVisivel` e `consumirSomFinal` ficam para a tarefa 4), com TDD: red visto com stubs (10 testes falhando por comportamento) antes da implementação. `ControlePartida.ultimoResultado()` (vazio na tecla ignorada; teste R3.6). `TelaPartida` toca `recursos.som(...)` pelo efeito da reação e repassa a reação ao `EfeitosPartida`; `MundoRenderer.desenhar` recebe `EfeitosPartida`, esconde nave+propulsor quando `naveVisivel()` é falso e desenha a explosão por cima na célula da colisão. `ReacaoTurno` já expõe `somFinal()` e `causa()` (tarefa 4 os usa); `causa()` e `somFinal()` têm teste. Sem desvios do design. Parte manual (sons, explosão com nave visível, sumiço da nave na derrota, teclas durante a explosão) não verificada em janela; R3.7 por inspeção (nenhum import `com.badlogic` em `gdx/visual`).

- [x] 4. Tocar a música em laço, pausar no fim e mostrar a caixa final com o som de vitória ou derrota
  - status: done
  - `Trilha`, `ControleMusica`, `TrilhaGdx`, `TextoCaixaFinal` e o resto do `EfeitosPartida` (`caixaVisivel`, `consumirSomFinal`) com TDD; `ControlePartida` guarda a causa; `MissaoMarteGame` liga a música ao Menu; `TelaPartida` ignora `Enter` sem caixa; `HudRenderer` (só a caixa, nesta tarefa).
  - Conferir na janela: música desde o Menu sem recomeçar entre telas; vitória (caixa, som, Top 10, `Enter` → Ranking) e derrota por pontuação e por colisão (caixa depois da explosão, `Enter` → Menu, música volta); abandono mantém a música.
  - _Requisitos: R4, R5, R9_
  - notas: Criados com TDD (red visto com stubs: 14 testes falhando por comportamento) `Trilha`, `ControleMusica` (R4.1-R4.5, com `Trilha` falsa), `TextoCaixaFinal` (R5.1-R5.4), `EfeitosPartida.caixaVisivel/consumirSomFinal` (R5.5, R5.7) e `ControlePartida.causa()` (R5.2); `TrilhaGdx`, `HudRenderer` (só a caixa final) e a ligação em `MissaoMarteGame` (`aoAbrirMenu` em `create()` e `irParaMenu()`, `getMusica()`) e `TelaPartida` (`Enter` só navega com a caixa visível; `aoTerminarPartida` ao fim; som final ao `consumirSomFinal()`). Desvios do design: `TextoCaixaFinal.linhas` recebe também `int total`, porque o `ResumoPartida` não guarda o total de passageiros; `caixaVisivel(...)` memoriza o primeiro quadro em que ficou visível e é isso que libera `consumirSomFinal()` (sem argumentos, como no design); o `mm:ss` está privado em `TextoCaixaFinal` (a tarefa 5 pode unificar com `TextoHud.tempo`). A linha "Pressione Enter para continuar" saiu do painel antigo da `TelaPartida` (agora só na caixa). Parte manual (música desde o Menu, pausa e retomada, caixa, sons finais, Top 10, `Enter` ignorado antes da caixa, abandono) não verificada em janela; `HudRenderer` e `TrilhaGdx` por revisão. Rodada 2 (revisão 04-r1): acrescentados `EfeitosPartidaTest.r5_6_enterSoComCaixaVisivel` e `ControlePartidaTest.r5_6_destinoDoEnter` (R5.6 desta spec; só testes, sem mudar produção) e prefixo "Fase 4" no DisplayName de `r5_2_causaDaDerrota`. `ControlePartida.linhaFim()` ficou sem uso em produção; sai na tarefa 5 junto com o painel antigo. Sugestão: `ControlePartida` depender de `gdx.visual` só para a causa (extrair `causa(ResultadoTurno)` estático em `ReacaoTurno`).

- [x] 5. Montar o HUD com barra superior, painel lateral e rodapé
  - status: done
  - `TextoHud` com TDD (`GameSession` real, `Clock` fixo); `HudRenderer` desenha barra (ícones de vida, pontos, tempo), painel (textos, ícones de vaga, mensagens e alerta da Fase 3) e rodapé; remove o painel antigo da `TelaPartida` (o `TextoPainel` da Fase 3 sai se ficar sem uso, com o teste).
  - Conferir na janela: nada sobreposto em 800×600, tempo parado no fim, acentos completos (se faltar glifo, registrar nas notas e avisar).
  - _Requisitos: R6, R9_
  - notas: Criado `TextoHud` (barra, vidasCheias/Vazias, painel, vagasOcupadas/Livres, `RODAPE`, `tempo(long)`) com `TextoHudTest` (R6.1, R6.2, R6.3, R6.4 com relógio manual, R6.6); red visto com stubs (9 de 10 testes falhando por comportamento; o R6.6 passa de saída por ser teste de não-mutação). `HudRenderer.desenhar(sessao, mensagens, alerta)` desenha barra (ícones de vida cheia/vazia, pontos, tempo), painel (textos, ícones de vaga em linhas de 8, mensagens, alerta da Fase 3) e rodapé; a `TelaPartida` perdeu o painel antigo e só chama o HUD. Removidos `TextoPainel`, `TextoPainelTest`, `ControlePartida.estado()`, `linhaFim()` e `CONTINUAR`, com as asserções de `linhaFim()` (5 linhas) e o teste `r4_1_estadoDoPainel` do `ControlePartidaTest` (testavam código removido; nenhum outro teste alterado). `TextoCaixaFinal` agora usa `TextoHud.tempo` (unificação sugerida na tarefa 4). Layout 800x600 por coordenadas fixas (barra y 564-600, mapa em 16,36, painel x 560, rodapé y 24): não verificado em janela, assim como glifos acentuados (R6.5), sobreposição (R6.7) e o painel com mapas grandes (a barra só cabe se o mapa tiver no máximo 11 células por lado; não confirmei o tamanho máximo do formulário). Sem desvios do design.

- [x] 6. Desenhar o fundo e tocar "selecionar" no Menu, na Nova partida e no Ranking
  - status: done
  - `TelaBase.desenharFundo()` e `tocarSelecionar()`; chamadas nas três telas, sem mudar disposição nem textos; sem som ao digitar ou apagar o nome.
  - _Requisitos: R7_
  - notas: Criados `TelaBase.desenharFundo()` (`Imagem.FUNDO` em 0,0, com batch próprio) e `tocarSelecionar()`; Menu, Nova partida e Ranking chamam `desenharFundo()` antes dos textos. Som "selecionar": Menu nas teclas 1-4 fora da confirmação de limpeza; Nova partida em cima/baixo na etapa da dificuldade e ao iniciar; Ranking ao sair (Enter/Esc). Nenhum som ao digitar/apagar o nome. Todos os critérios de R7 são de verificação manual: sem teste automatizado (telas dependem de OpenGL), então não há red/green; o check.sh garante só compilação e que nada quebrou. Não verificado em janela. Decisões fora da spec: a tecla 3 (pedir limpeza) toca o som por ser escolher uma opção; Enter que só avança do nome para a dificuldade e Esc não tocam.

- [ ] 7. Aceitar a semente reproduzível `-Dmissaomarte.semente=N`
  - status: review
  - `Semente` com TDD (`SementeTest`: reprodução com duas sessões, ausente, inválido com aviso); `Lwjgl3Launcher` usa `Semente.random(...)`; `lwjgl3/build.gradle` repassa `-Pmissaomarte.semente` ao `run`.
  - Conferir: duas aberturas com `./gradlew :lwjgl3:run -Pmissaomarte.semente=42` mostram o mesmo mapa; valor inválido avisa e abre normalmente.
  - _Requisitos: R8, R9_
  - notas: Criado `gdx/visual/Semente.random(String, Consumer<String>)` com `SementeTest` (R8.1 duas sessões com mesma semente dão o mesmo mapa e as mesmas posições após 5 turnos; R8.2; R8.3 com aviso `Semente inválida: <valor>; usando sorteio`); red visto com stub (3 de 4 falhando por comportamento; o R8.2 passa de saída por ser o comportamento do stub). `Lwjgl3Launcher` usa `Semente.random(System.getProperty("missaomarte.semente"), System.err::println)` e `lwjgl3/build.gradle` repassa `-Pmissaomarte.semente` ao `run`. O valor passa por `trim()` antes do `parseLong` (decisão minha, não prevista). R8.4 (duas aberturas mostram o mesmo mapa; inválido avisa e abre) não verificado em janela. Sem desvios do design. O README com o comando fica na tarefa 8.

- [ ] 8. Escrever o README da Fase 4 e o `docs/fase-04-tutorial.md`
  - status: todo
  - README em `fases/fase-04-interface-grafica/README.md` (R10.1) e tutorial em `docs/fase-04-tutorial.md` (R10.2), no padrão de seções do `docs/fase-03-tutorial.md`, citando só arquivos que existem na Fase 4. Só documentação, nenhum código.
  - Commit sugerido: `docs: adiciona readme e tutorial da fase 4`.
  - _Requisitos: R10_
  - notas:
