# Missão Marte Unifor

Projeto Integrador da disciplina de Projeto de Arquitetura de Sistemas (Unifor, 2026.2).

O jogo **Missão Marte** começa como uma aplicação Java de console e evolui por fases até um jogo gráfico multiplataforma (desktop e Android, com libGDX), com servidor de ranking (Spring Boot) e uma melhoria própria da equipe.

O escopo completo, com o que implementar em cada sprint, está em [ESCOPO-PROJETO.md](ESCOPO-PROJETO.md).

## Estrutura

```text
fases/
  fase-00-console/    jogo original em modo texto (ponto de partida, não alterar)
docs/                 análises e decisões da equipe
ESCOPO-PROJETO.md     guia de escopo do projeto
```

Cada fase nova é criada numa pasta própria em `fases/`, sem alterar as anteriores.

## Requisitos

- JDK 17 (`java -version` deve mostrar 17)

## Como executar

### Fase 0 (console)

```bash
cd fases/fase-00-console
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

### Fase 2 (Gradle)

```bash
cd fases/fase-02-gradle
./gradlew clean build          # compila e roda os 75 testes
./gradlew run --console=plain  # joga no terminal
```

Precisa de JDK 17 (o Gradle 8.7 não roda em JDKs mais novos). Detalhes em [fases/fase-02-gradle/README.md](fases/fase-02-gradle/README.md).

Controles: `w`, `a`, `s`, `d` movem a nave, `c` embarca o passageiro e `q` aborta a missão.

O arquivo `ranking.json` é criado na pasta de onde o jogo é executado e não é versionado.

### Fase 5 (servidor e ranking global)

Dois projetos: suba o servidor e depois abra o jogo, cada um no seu terminal (JDK 17).

```bash
cd fases/fase-05-servidor-ranking/servidor && ./gradlew bootRun
```

```bash
cd fases/fase-05-servidor-ranking/cliente && ./gradlew :lwjgl3:run
```

No Menu, `4` abre Entrar / criar conta. Detalhes em [fases/fase-05-servidor-ranking/README.md](fases/fase-05-servidor-ranking/README.md) e [docs/fase-05-tutorial.md](docs/fase-05-tutorial.md).

### Fase 6 (Android)

O mesmo jogo num APK de debug, com botões de toque. Precisa de JDK 17 e, para o APK, do Android SDK (plataforma 35, `ANDROID_HOME`). Sem o SDK o módulo Android é ignorado e o desktop segue igual.

```bash
cd fases/fase-06-android/cliente && ./gradlew :lwjgl3:run                 # desktop
cd fases/fase-06-android/cliente && ./gradlew :android:assembleDebug      # APK
adb install -r fases/fase-06-android/cliente/android/build/outputs/apk/debug/android-debug.apk
```

Para o celular falar com o servidor no Mac, gere o APK com `-PservidorPadrao=http://<ip-do-mac>:8080` e suba o servidor com `SERVER_ADDRESS=0.0.0.0`. Detalhes em [fases/fase-06-android/README.md](fases/fase-06-android/README.md) e [docs/fase-06-tutorial.md](docs/fase-06-tutorial.md).

## Equipe

| Integrante | github |
|---|---|
| Matheus Correia |  |
| André Felipe |  |
| João Gabriel Rocha |  |

