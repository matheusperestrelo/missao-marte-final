# Missão Marte Unifor

Projeto Integrador da disciplina de Projeto de Arquitetura de Sistemas (Unifor, 2026.2).

O jogo **Missão Marte** começa como uma aplicação Java de console e evolui por fases até um jogo gráfico multiplataforma (desktop e Android, com libGDX), com servidor de ranking (Spring Boot) e uma melhoria própria da equipe.

O escopo completo, com o que implementar em cada sprint, está em [ESCOPO-PROJETO.md](ESCOPO-PROJETO.md).

## Estrutura

```text
fases/
  fase-00-console/            jogo original em modo texto (ponto de partida, não alterar)
  fase-01-refatoracao/        refatoração em camadas (domain, application, console, infrastructure)
  fase-02-gradle/             Gradle 8.7 e testes JUnit 5
  fase-03-libgdx/             janela libGDX (módulos core e lwjgl3), ranking Top 10
  fase-04-interface-grafica/  imagens, sons e animações; módulo tools gera os assets
  fase-05-servidor-ranking/   servidor Spring Boot (servidor/) e jogo conectado (cliente/)
  fase-06-android/            servidor/ e cliente/ com o módulo android (APK de debug)
  fase-07-evolucao/           melhoria própria: escudo que absorve a próxima colisão
docs/                         análises, arquitetura e tutoriais de cada fase
specs/                        specs do workflow de desenvolvimento (active, planned, done)
ESCOPO-PROJETO.md             guia de escopo do projeto
```

Cada fase nova é criada numa pasta própria em `fases/`, sem alterar as anteriores.

### Documentação

| Fase | README | Tutorial |
|---|---|---|
| 0 | [fases/fase-00-console/src/README.md](fases/fase-00-console/src/README.md) (descreve a pasta original `fase-0-oopuro`); análise em [docs/fase-00-arquitetura.md](docs/fase-00-arquitetura.md) | [docs/analise-inicial.md](docs/analise-inicial.md) |
| 1 | [fases/fase-01-refatoracao/README.md](fases/fase-01-refatoracao/README.md) | [fases/fase-01-refatoracao/docs/fase-01-tutorial.md](fases/fase-01-refatoracao/docs/fase-01-tutorial.md) |
| 2 | [fases/fase-02-gradle/README.md](fases/fase-02-gradle/README.md) | [docs/fase-02-tutorial.md](docs/fase-02-tutorial.md) |
| 3 | [fases/fase-03-libgdx/README.md](fases/fase-03-libgdx/README.md) | [docs/fase-03-tutorial.md](docs/fase-03-tutorial.md) |
| 4 | [fases/fase-04-interface-grafica/README.md](fases/fase-04-interface-grafica/README.md) | [docs/fase-04-tutorial.md](docs/fase-04-tutorial.md) |
| 5 | [fases/fase-05-servidor-ranking/README.md](fases/fase-05-servidor-ranking/README.md) (e [servidor](fases/fase-05-servidor-ranking/servidor/README.md), [cliente](fases/fase-05-servidor-ranking/cliente/README.md)) | [docs/fase-05-tutorial.md](docs/fase-05-tutorial.md) |
| 6 | [fases/fase-06-android/README.md](fases/fase-06-android/README.md) (e [servidor](fases/fase-06-android/servidor/README.md), [cliente](fases/fase-06-android/cliente/README.md)) | [docs/fase-06-tutorial.md](docs/fase-06-tutorial.md) |
| 7 | [fases/fase-07-evolucao/README.md](fases/fase-07-evolucao/README.md) (e [servidor](fases/fase-07-evolucao/servidor/README.md), [cliente](fases/fase-07-evolucao/cliente/README.md)) | [docs/fase-07-tutorial.md](docs/fase-07-tutorial.md) |

Outros documentos em `docs/`: [arquitetura.md](docs/arquitetura.md) (evolução, regras de dependência e decisões de arquitetura), [contratos.md](docs/contratos.md) (contratos entre as trilhas) e [fase-00-arquitetura.md](docs/fase-00-arquitetura.md) (análise da Fase 0 e proposta de camadas).

## Requisitos

- **JDK 17** (`java -version` deve mostrar 17). Aponte o `JAVA_HOME` para ele quando o do `PATH` for outro (no macOS: `brew install openjdk@17` e `export JAVA_HOME=$(/usr/libexec/java_home -v 17)`).
- O Gradle 8.7 (Fases 2 a 7, cliente) **não roda em JDKs mais novos**: no JDK 25 ou 26 falha com "Unsupported class file major version". O servidor (Gradle 9.8.2) também deve ser rodado com o JDK 17.
- Não é preciso instalar o Gradle: o `./gradlew` de cada projeto baixa a versão certa.
- **Android SDK** (plataforma 35, build-tools 34.0.0 e `ANDROID_HOME`) só para gerar os APKs das Fases 6 e 7. Sem o SDK o módulo `android` é ignorado com um aviso e o resto compila.
- Placa de vídeo/driver com OpenGL e saída de áudio para as Fases 3 a 7 (desktop).
- No macOS, o `-XstartOnFirstThread` que o libGDX exige já é passado pelo `run` do `lwjgl3/build.gradle`; não é preciso fazer nada.

## Como executar

Os comandos partem da raiz do repositório. No Windows, use `gradlew.bat` ou o Git Bash.

### Fase 0 (console)

```bash
cd fases/fase-00-console
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

### Fase 1 (console em camadas)

```bash
cd fases/fase-01-refatoracao
./build.sh        # compila para out/
./build.sh run    # compila e executa o jogo
```

### Fase 2 (Gradle)

```bash
cd fases/fase-02-gradle
./gradlew clean build          # compila e roda os 75 testes
./gradlew test                 # só os testes
./gradlew run --console=plain  # joga no terminal
```

Controles: `w`, `a`, `s`, `d` movem a nave, `c` embarca o passageiro e `q` aborta a missão. Detalhes em [fases/fase-02-gradle/README.md](fases/fase-02-gradle/README.md).

O arquivo `ranking.json` é criado na pasta de onde o jogo é executado e não é versionado.

### Fase 3 (libGDX)

```bash
cd fases/fase-03-libgdx
./gradlew :lwjgl3:run     # abre a janela
./gradlew test            # testes (sem janela)
./gradlew clean build     # compila e testa
```

Detalhes em [fases/fase-03-libgdx/README.md](fases/fase-03-libgdx/README.md).

### Fase 4 (interface gráfica)

```bash
cd fases/fase-04-interface-grafica
./gradlew :lwjgl3:run          # abre a janela
./gradlew test                 # testes de core e tools
./gradlew clean build          # compila e testa
./gradlew :tools:gerarAssets   # só se quiser gerar de novo as imagens e os sons
```

Detalhes em [fases/fase-04-interface-grafica/README.md](fases/fase-04-interface-grafica/README.md).

### Fase 5 (servidor e ranking global)

Dois projetos: suba o servidor e depois abra o jogo, cada um no seu terminal (JDK 17).

```bash
cd fases/fase-05-servidor-ranking/servidor && ./gradlew bootRun
```

```bash
cd fases/fase-05-servidor-ranking/cliente && ./gradlew :lwjgl3:run
```

Para testar e compilar cada projeto, rode `./gradlew test` ou `./gradlew clean build` dentro da pasta dele. No Menu, `4` abre Entrar / criar conta. Sem servidor o jogo funciona como convidado. Detalhes em [fases/fase-05-servidor-ranking/README.md](fases/fase-05-servidor-ranking/README.md) e [docs/fase-05-tutorial.md](docs/fase-05-tutorial.md).

### Fase 6 (Android)

Ordem: servidor, depois cliente (o jogo também funciona sem servidor, como convidado). O mesmo jogo num APK de debug, com botões de toque. Precisa de JDK 17 e, para o APK, do Android SDK (plataforma 35, `ANDROID_HOME`). Sem o SDK o módulo Android é ignorado e o desktop segue igual.

```bash
cd fases/fase-06-android/servidor && ./gradlew bootRun                    # 1º: servidor
cd fases/fase-06-android/cliente && ./gradlew :lwjgl3:run                 # 2º: desktop
cd fases/fase-06-android/cliente && ./gradlew :android:assembleDebug      # APK
adb install -r fases/fase-06-android/cliente/android/build/outputs/apk/debug/android-debug.apk
```

Para o celular falar com o servidor no Mac, gere o APK com `-PservidorPadrao=http://<ip-do-mac>:8080` e suba o servidor com `SERVER_ADDRESS=0.0.0.0`. Detalhes em [fases/fase-06-android/README.md](fases/fase-06-android/README.md) e [docs/fase-06-tutorial.md](docs/fase-06-tutorial.md).

### Fase 7 (evolução livre: escudo)

A Fase 7 é uma cópia independente da Fase 6. A melhoria adiciona um escudo
coletável que absorve uma única colisão e três inimigos novos, cada um com um
comportamento próprio: patrulheiro `R` (ronda previsível), caçador `H` (persegue
a nave) e pirata espacial `$` (rouba passageiros em vez de vidas). Na Nova
partida, o jogador também escolhe o cenário: Marte (clássico), Deserto de Sóis
Gêmeos, Planeta Gelado ou Fortaleza Orbital, cada um com uma regra de movimento
própria. A regra fica em `domain`/`application`;
o cliente continua disponível para desktop e Android, e o servidor/ranking
permanece compatível.

```bash
cd fases/fase-07-evolucao/cliente
./gradlew clean build
./gradlew :lwjgl3:run
./gradlew :android:assembleDebug       # opcional, requer Android SDK
```

O servidor continua sendo um projeto Gradle separado:

```bash
cd fases/fase-07-evolucao/servidor
./gradlew clean build
./gradlew bootRun
```

Detalhes em [fases/fase-07-evolucao/README.md](fases/fase-07-evolucao/README.md),
[docs/fase-07-escopo.md](docs/fase-07-escopo.md) e
[docs/fase-07-tutorial.md](docs/fase-07-tutorial.md).

### Servidor (Fases 5 e 6)

API REST em Spring Boot 4 (Java 17, H2 em arquivo). O README do servidor traz todos os detalhes ([Fase 5](fases/fase-05-servidor-ranking/servidor/README.md), [Fase 6](fases/fase-06-android/servidor/README.md)) e o `requests.http` da pasta tem exemplos prontos de cada chamada (também há a coleção do Insomnia, [`insomnia.json`](fases/fase-06-android/servidor/insomnia.json)).

| Método | Rota | Token | O que faz |
|---|---|---|---|
| GET | `/api/saude` | não | `{"status":"ok"}` |
| POST | `/api/usuarios` | não | cadastra (nome de 3 a 20 caracteres, senha de 8 caracteres a 72 bytes) |
| POST | `/api/auth/login` | não | devolve o JWT (válido por 2 horas) |
| POST | `/api/partidas` | sim | registra uma partida (vitória ou derrota) |
| GET | `/api/partidas/minhas` | sim | histórico paginado do jogador |
| GET | `/api/ranking` | sim | Top 10 global, uma linha por jogador |

O token vai em `Authorization: Bearer <token>`. Erros saem como `application/problem+json`.

| Variável de ambiente | Efeito | Se ausente |
|---|---|---|
| `MISSAOMARTE_JWT_SEGREDO` | Segredo de assinatura dos tokens, mínimo de 32 bytes | Segredo aleatório (os tokens deixam de valer ao reiniciar) |
| `MISSAOMARTE_DADOS` | Pasta do arquivo H2 (`missaomarte.mv.db`) | `./dados`, relativo à pasta de onde o servidor é iniciado |
| `SERVER_ADDRESS` | Endereço de escuta | `127.0.0.1` (só a própria máquina) |
| `SERVER_PORT` | Porta HTTP | `8080` |

Com o servidor no ar, `curl http://127.0.0.1:8080/api/saude` confere a saúde. O banco H2 é o arquivo `missaomarte.mv.db` dentro de `dados/` (ou da pasta de `MISSAOMARTE_DADOS`); `dados/` não é versionada, e dois servidores não podem usar o mesmo arquivo ao mesmo tempo. Para gerar um segredo:

```bash
export MISSAOMARTE_JWT_SEGREDO="$(head -c 48 /dev/urandom | base64)"
```

### Propriedades do cliente

| Propriedade | Para que serve | Como passar |
|---|---|---|
| `missaomarte.servidor` | Endereço do servidor (padrão `http://localhost:8080`) | `./gradlew :lwjgl3:run -Pmissaomarte.servidor=http://outro-pc:8080` (ou `-Dmissaomarte.servidor=...` ao rodar o jar) |
| `missaomarte.semente` | Semente do sorteio, para repetir o mesmo mapa (inteiro; valor inválido volta ao sorteio com um aviso no `System.err`) | `./gradlew :lwjgl3:run -Pmissaomarte.semente=42` (Fases 4 a 7) |
| `servidorPadrao` | Endereço do servidor embutido no APK (padrão `http://10.0.2.2:8080`, o Mac visto do emulador) | `./gradlew :android:assembleDebug -PservidorPadrao=http://<ip-do-mac>:8080` |

## Equipe

| Integrante | github |
|---|---|
| Matheus Correia | [matheusperestrelo](https://github.com/matheusperestrelo) |
| André Felipe | [Felipepss27](https://github.com/Felipepss27) |
| João Gabriel Rocha | [JoaoRochaC](https://github.com/JoaoRochaC) |

