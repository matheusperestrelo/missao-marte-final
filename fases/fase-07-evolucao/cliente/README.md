# Missão Marte Unifor — Fase 7 (escudo)

Cliente baseado integralmente no projeto da Fase 6: libGDX para desktop e
Android, modo toque, conta e ranking global. A melhoria desta fase adiciona
um escudo coletável sem colocar regras de jogo nas telas.

- O módulo `core` contém a regra: coletar o escudo guarda uma carga e a próxima
  colisão a consome sem reduzir as vidas.
- O placar mantém pontos, movimentos e disponibilidade do escudo.
- O HUD mostra `Escudo: carregado` ou `Escudo: sem carga`; no mapa, o item é
  representado por `S`.
- A geração sorteia o escudo por último, para não alterar os elementos já
  posicionados para uma mesma semente.
- Os testes do domínio/aplicação rodam na JVM, sem janela, OpenGL, áudio ou rede.

O servidor continua em [../servidor](../servidor/README.md). O tutorial da
melhoria está em [docs/fase-07-tutorial.md](../../../docs/fase-07-tutorial.md).

## Requisitos

- JDK 17 (`JAVA_HOME` apontando para ele).
- Para o APK: Android SDK (plataforma 35, build-tools 34.0.0) e `ANDROID_HOME`.
  Sem o SDK, o módulo Android é ignorado com um aviso.
- Para jogar online, o servidor rodando. Sem ele, o modo convidado continua disponível.

## Comandos

Execute a partir desta pasta (no Windows, use `gradlew.bat`):

```bash
./gradlew clean build
./gradlew test
./gradlew :lwjgl3:run
./gradlew :android:assembleDebug
```

## Controles

Os controles permanecem os da Fase 6: `W A S D` ou setas para mover,
`E` para embarcar e `Q`/`Esc` para abandonar. Ao passar pela célula `S`,
o escudo é coletado automaticamente. A próxima colisão é absorvida uma única vez.

Inimigos novos: patrulheiro `R` (ronda em linha reta), caçador `H` (persegue a
nave a cada 2 turnos; o HUD mostra a distância) e pirata espacial `$` (leva um
passageiro de bordo de volta ao mapa). Detalhes no [README da fase](../README.md).

Na tela Nova partida, as setas para a esquerda e para a direita escolhem o
cenário: Marte (clássico), Deserto de Sóis Gêmeos (ventania), Planeta Gelado
(gelo escorregadio) ou Fortaleza Orbital (pilares).

O modo de conta/ranking continua igual ao da Fase 6; consulte
[README do servidor](../servidor/README.md) para a API.