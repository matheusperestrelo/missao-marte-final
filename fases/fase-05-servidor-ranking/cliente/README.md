# Missão Marte Unifor — Fase 4 (Interface gráfica)

A Fase 4 dá à janela do libGDX a aparência de jogo: imagens, animações,
movimento suave, efeitos sonoros, música, HUD e uma caixa de fim de partida.
As regras são as mesmas da Fase 3 (`domain`, `application` e `infrastructure`
não mudaram); tudo o que é novo está na apresentação (pacote `gdx`).
Detalhes e decisões: [docs/fase-04-tutorial.md](../../docs/fase-04-tutorial.md).

## Estrutura

| Módulo | O que tem |
|---|---|
| `core/` | O jogo: `domain`, `application`, `infrastructure` e o pacote `gdx` (`MissaoMarteGame`, telas, `MundoRenderer`, `HudRenderer`, `Recursos` e, em `gdx/visual`, a lógica de apresentação sem libGDX). Os assets ficam em `core/assets`. |
| `lwjgl3/` | Só o `Lwjgl3Launcher`: lê a semente, cria as dependências e abre a janela no desktop. |
| `tools/` | Ferramenta de build: gera as imagens e os sons de `core/assets` (`GeradorAssets`). Não entra no jogo. |

A versão do libGDX está em um único lugar: `ext { gdxVersion }` no `build.gradle` desta pasta.

## Requisitos

- **JDK 17.** O Gradle 8.7 não roda em JDKs mais novos. Se `java -version` não
  mostrar 17, aponte o `JAVA_HOME` para um JDK 17:
  - macOS: `brew install openjdk@17` e `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`
  - Windows/Linux: instale o Temurin 17 (adoptium.net) e ajuste o `JAVA_HOME`
- Não é preciso ter o Gradle instalado: o `./gradlew` baixa o 8.7 sozinho.
- Placa de vídeo/driver com OpenGL e saída de áudio (o libGDX desenha com OpenGL e toca os sons).

## Como rodar o jogo

Execute a partir de `fases/fase-04-interface-grafica` (no Windows, `gradlew.bat` ou Git Bash):

```bash
./gradlew :lwjgl3:run        # abre a janela do jogo
```

No **macOS**, o `run` já passa `-XstartOnFirstThread` à JVM (está no
`lwjgl3/build.gradle`). Isso é necessário porque o GLFW, usado pelo LWJGL3, exige
que as chamadas de janela rodem na primeira thread do processo; sem a opção a
janela não abre. Nos outros sistemas a opção não é usada.

## Como gerar os assets

As imagens (`core/assets/imagens/*.png`) e os sons (`core/assets/sons/*.wav`)
são gerados por programa, sem arte ou áudio de terceiros, e os arquivos
gerados **ficam commitados**: o jogo não precisa gerar nada para rodar.
Para gerá-los de novo (sobrescreve a pasta e reescreve o `CREDITOS.md`):

```bash
./gradlew :tools:gerarAssets
```

A geração é determinística: os testes do módulo `tools` falham se os arquivos
commitados forem diferentes do que o gerador produz.

## Como rodar os testes

```bash
./gradlew test               # core e tools; nenhum teste abre janela, usa OpenGL ou áudio
./gradlew clean build        # compila tudo e roda os testes
```

Relatórios: `core/build/reports/tests/test/index.html` e
`tools/build/reports/tests/test/index.html`.

## Semente reproduzível

Por padrão cada partida sorteia o mapa. Para repetir o mesmo mapa (útil para
depurar ou comparar), passe a semente ao `run` com `-P`:

```bash
./gradlew :lwjgl3:run -Pmissaomarte.semente=42
```

Duas aberturas com a mesma semente mostram o mesmo mapa e as mesmas posições
dos inimigos para a mesma sequência de teclas. Se o valor não for um inteiro
(por exemplo `abc`), o jogo escreve `Semente inválida: abc; usando sorteio` no
`System.err` e abre normalmente, com sorteio.

## Ranking

O ranking fica em **`ranking.json` na raiz desta fase** (`fases/fase-04-interface-grafica/`),
porque o `run` do `lwjgl3` usa essa pasta como diretório de trabalho. Guarda as
10 melhores vitórias e está no `.gitignore`. O formato é o mesmo das Fases 0 a 3.

## Controles

| Tela | Teclas |
|---|---|
| **Menu** | `1` Jogar · `2` Ranking · `3` Limpar ranking (depois `S` confirma, `N` ou `Esc` cancela) · `4` Sair |
| **Nova partida** | Digite o nome (até 20 caracteres) e `Enter`; nome vazio vira "Piloto Anônimo". Setas cima/baixo escolhem a dificuldade, `Enter` inicia, `Esc` volta (ao nome, ou ao Menu) |
| **Partida** | `W`/`A`/`S`/`D` ou setas movem a nave · `E` embarca · `Q` ou `Esc` abandona · Depois da vitória ou da derrota, `Enter` continua (só quando a caixa final aparece) |
| **Ranking** | `Enter` ou `Esc` volta ao Menu |

Cada toque de tecla na Partida é um turno, executado na hora; a animação só
acompanha. Teclas que não fazem nada (por exemplo `C` ou números) não gastam
turno. O mapa é fixo em 11×11 células.

## Limitações conhecidas

- O mapa é fixo em 11×11 e o HUD usa coordenadas fixas para a janela de 800×600;
  um mapa maior não cabe na barra superior sem ajustar o layout.
- Fonte padrão do libGDX: sem emoji nem caracteres fora do Latin-1.
- Parte do que é visual e sonoro (animações, giro da nave, sons, música, layout
  do HUD) não tem teste automático e foi conferida só por revisão e no QA manual.

A lista completa está na seção "Cortes de escopo e limitações reais" do tutorial.
