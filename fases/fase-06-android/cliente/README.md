# Missão Marte Unifor — Fase 6 (Android)

O jogo da Fase 5 (conectado ao servidor do ranking global) agora também roda
no Android, com toque. O `domain` e as regras são os mesmos; o que é novo:

- o módulo `android` (`AndroidLauncher`, manifestos, ícone), que monta as mesmas
  dependências do desktop e gera o APK de debug;
- o modo de entrada `ModoEntrada.TOQUE`, com botões na partida, navegação por
  toque no Menu, no Ranking local e na Nova partida, e o botão Voltar do Android;
- as APIs ausentes na API 26 trocadas no `core` (sem `List.of`, `isBlank` etc.).

No desktop nada muda. Detalhes e decisões: [docs/fase-06-tutorial.md](../../../docs/fase-06-tutorial.md).
O servidor está em [`../servidor`](../servidor/README.md) e a instalação no
celular, em [`../README.md`](../README.md).

## Requisitos

- **JDK 17** (`JAVA_HOME` apontando para ele). O Gradle 8.7 não roda em JDKs mais novos.
- Para o APK: Android SDK (plataforma 35, build-tools 34.0.0) e `ANDROID_HOME`.
  Sem o SDK, o módulo `android` é ignorado com um aviso.
- Para jogar online, o servidor rodando (`../servidor`, `./gradlew bootRun`).
  Sem ele, o jogo funciona como convidado.

## Comandos

Execute a partir desta pasta (no Windows, `gradlew.bat` ou Git Bash):

```bash
./gradlew :lwjgl3:run                                              # abre o jogo (servidor em http://localhost:8080)
./gradlew :lwjgl3:run -Pmissaomarte.servidor=http://outro-pc:8080  # outro endereço do servidor
./gradlew :android:assembleDebug                                   # APK de debug (servidor padrão http://10.0.2.2:8080)
./gradlew :android:assembleDebug -PservidorPadrao=http://<ip-do-mac>:8080  # APK para o celular falar com o Mac
./gradlew test                                                     # testes (sem janela, sem OpenGL, sem rede)
./gradlew clean build                                              # o que o gate executa
```

Rodando o jar direto, o endereço vai por propriedade do sistema:
`-Dmissaomarte.servidor=http://localhost:8080`.

## Controles

| Tela | Convidado | Logado |
|---|---|---|
| Menu | `1` Jogar, `2` Ranking local, `3` Limpar ranking local (pede confirmação), `4` Entrar / criar conta, `5` Sair | `1` Jogar, `2` Ranking global, `3` Sair da conta, `4` Sair |
| Nova partida | Digita o nome, depois escolhe a dificuldade | Usa o nome da conta; só escolhe a dificuldade |
| Partida | `W A S D` ou setas movem, `E` embarca, `Q`/`Esc` abandona | Igual |
| Fim da partida | Vitória vai para o ranking local; `Enter` continua | Vitória e derrota vão para o servidor; `Enter` é ignorado durante o envio; se falhar, `R` tenta de novo |
| Ranking | Local (Top 10 em `ranking.json`) | Global (Top 10 do servidor): carregando, pronto ou erro; `R` recarrega depois de um erro |

Tela **Entrar / criar conta**: `Tab` ou setas trocam entre nome e senha (a
senha aparece como `****`), `F2` alterna entre entrar e criar conta, `Enter`
confirma, `Esc` volta ao Menu. Criar a conta já entra.

## Erros e sessão

- Servidor desligado: aparece "Não foi possível conectar ao servidor." e o jogo continua.
- A mensagem de erro vem do `ProblemDetail` do servidor (por exemplo "Nome ou
  senha inválidos.") ou de um texto padrão pelo código HTTP; o corpo bruto nunca aparece.
- Um 401 fora do login (token expirado ou inválido) descarta a sessão e o
  jogador volta ao modo convidado.
- A sessão (nome e token) fica só em memória: fechar o jogo desloga. O token
  nunca é gravado em arquivo nem em log.

## Mudanças da Fase 6 em relação à Fase 5

1. Módulo `android` e APK de debug; no celular, botões e toques em vez de teclado.
2. No Android, Menu, Ranking local e Nova partida funcionam por toque; Entrar / criar
   conta e Ranking global exigem teclado (veja o tutorial).
3. O Menu tem passo fixo de 50 entre as opções, então no desktop elas mudaram
   alguns pixels de posição (texto, cores e comportamento iguais).

## Mudanças em relação à Fase 4 (feitas na Fase 5)

1. Menu com modos convidado e logado (no convidado, `4` agora é "Entrar / criar conta" e `5` é "Sair").
2. Logado, a derrota também é registrada (no servidor); abortar continua sem registro.
3. Caixa de fim de partida com o status do envio e a posição no Top 10 global.
4. Novas telas: Entrar / criar conta e Ranking global.
