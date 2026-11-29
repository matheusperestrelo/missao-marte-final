# Fase 6 — Android

O jogo da Fase 5 ganha um APK de debug para Android, jogável só com o dedo
como convidado. O desktop continua igual. A pasta tem dois projetos:

| Pasta | O que é | Build |
|---|---|---|
| [`servidor/`](servidor/README.md) | API REST em Spring Boot (a da Fase 5), agora com endereço configurável, JAR com nome fixo e encerramento gracioso | Gradle 9.8.2 |
| [`cliente/`](cliente/README.md) | O jogo libGDX com os módulos `core`, `lwjgl3` (desktop), `android` e `tools` | Gradle 8.7 |

Detalhes e decisões: [docs/fase-06-tutorial.md](../../docs/fase-06-tutorial.md).

## Dois builds independentes

Cliente e servidor são dois projetos Gradle separados, cada um com o seu
Wrapper (o servidor usa Spring Boot 4, que exige o Gradle 9.8.2; o cliente
herda o Gradle 8.7). O servidor não depende do código do jogo.

## Requisitos

- **JDK 17** (`JAVA_HOME` apontando para ele).
- Para gerar o APK: **Android SDK** com a plataforma **35** e as build-tools
  **34.0.0**, e `ANDROID_HOME` apontando para ele (ou `sdk.dir` no
  `cliente/local.properties`).
- Para instalar: um celular Android 8.0 (API 26) ou mais novo e o `adb`
  (`$ANDROID_HOME/platform-tools`).

Sem o SDK, o módulo `android` é ignorado com um aviso, e `clean build` e
`:lwjgl3:run` funcionam normalmente.

## Comandos

No `cliente/`:

```bash
./gradlew clean build                  # testes e build (sem SDK, o android fica de fora)
./gradlew :lwjgl3:run                  # abre o jogo no desktop (teclado, como na Fase 5)
./gradlew :android:assembleDebug       # gera o APK de debug
./gradlew :android:assembleDebug -PservidorPadrao=http://<ip-do-mac>:8080   # APK com outro servidor
```

O APK sai em `cliente/android/build/outputs/apk/debug/android-debug.apk`. O
padrão do servidor embutido é `http://10.0.2.2:8080` (o Mac visto de dentro
do **emulador**); para um celular físico use `-PservidorPadrao` com o IP do
Mac. O endereço é fixado no build: para mudar, gere o APK de novo.

## Instalar no celular (USB)

1. No celular, ative as Opções do desenvolvedor (toque 7 vezes em "Número da
   versão") e a **Depuração USB**. Conecte o cabo e aceite a chave RSA.
2. Confira que o aparelho aparece:
   ```bash
   adb devices
   ```
3. Instale (o `-r` reinstala por cima, mantendo os dados):
   ```bash
   adb install -r cliente/android/build/outputs/apk/debug/android-debug.apk
   ```

Sem `adb`, copie o APK para o aparelho e abra o arquivo pelo gerenciador de
arquivos (é preciso permitir a instalação de apps dessa origem).

Num emulador, o mesmo `adb install -r` vale, e o padrão `10.0.2.2` já
alcança o servidor no Mac.

## Servidor para o celular falar com o Mac

O servidor escuta só em `127.0.0.1` por padrão. Para o celular alcançá-lo:

1. Descubra o IP do Mac na rede do celular (`ipconfig getifaddr en0`); o
   celular e o Mac precisam estar na mesma rede Wi-Fi.
2. Gere o APK com esse IP e instale:
   `./gradlew :android:assembleDebug -PservidorPadrao=http://<ip-do-mac>:8080`.
3. Suba o servidor em todas as interfaces:
   ```bash
   cd servidor
   ./gradlew clean build
   SERVER_ADDRESS=0.0.0.0 java -jar build/libs/missao-marte-servidor.jar
   ```
4. No macOS, libere o **Java** no firewall (Ajustes do Sistema > Rede >
   Firewall) ou aceite o aviso "Aceitar conexões de entrada" quando aparecer.
5. Teste do celular (navegador) em `http://<ip-do-mac>:8080/api/saude`: deve
   responder `{"status":"ok"}`.

O APK de debug permite HTTP puro (sem TLS) só por causa do manifesto de
`debug`. Sem servidor, o jogo funciona como convidado, com o ranking local.

## Dica: digitar na tela de conta pelo `adb`

A tela Entrar / criar conta exige teclado. Com o celular no USB, dá para
digitar do Mac:

```bash
adb shell input text 'meunome'      # digita no campo atual (espaço: %s)
adb shell input keyevent 61         # Tab (troca nome/senha)
adb shell input text 'minhasenha'
adb shell input keyevent 66         # Enter (confirma)
adb shell input keyevent 111        # Esc (volta)
```

## Como jogar no celular

- **Menu:** toque na opção. Na confirmação de limpar o ranking, toque em Sim ou Não.
- **Nova partida:** toque no nome (abre a caixa de texto do Android), na dificuldade (cada toque troca) e em Começar.
- **Partida:** setas, Embarcar e Abortar na tela; cada toque é um turno.
- **Voltar do Android:** volta como o `Esc`; no Menu, fecha o jogo.

## Jogar online no desktop

Como na Fase 5 (JDK 17), em dois terminais:

```bash
cd fases/fase-06-android/servidor && ./gradlew bootRun
cd fases/fase-06-android/cliente && ./gradlew :lwjgl3:run
```

No Menu, `4` abre **Entrar / criar conta** (`F2` alterna para "Criar conta").
