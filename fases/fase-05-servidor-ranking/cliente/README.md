# Missão Marte Unifor — Fase 5 (cliente online)

O jogo da Fase 4 conectado ao servidor do ranking global. O `domain` é idêntico
ao da Fase 4; o que é novo:

- a porta `ServidorDoJogo` (em `application/servidor`) e o adaptador HTTP
  `ServidorHttp` (em `gdx/rede`), com o JSON lido e escrito por `JsonServidor`;
- os modos **convidado** e **logado**, a tela **Entrar / criar conta**, o envio
  da partida ao servidor e a tela de **ranking global**.

Detalhes e decisões: [docs/fase-05-tutorial.md](../../../docs/fase-05-tutorial.md).
O servidor está em [`../servidor`](../servidor/README.md).

## Requisitos

- **JDK 17** (`JAVA_HOME` apontando para ele). O Gradle 8.7 não roda em JDKs mais novos.
- Para jogar online, o servidor rodando (`../servidor`, `./gradlew bootRun`).
  Sem ele, o jogo funciona como convidado.

## Comandos

Execute a partir desta pasta (no Windows, `gradlew.bat` ou Git Bash):

```bash
./gradlew :lwjgl3:run                                              # abre o jogo (servidor em http://localhost:8080)
./gradlew :lwjgl3:run -Pmissaomarte.servidor=http://outro-pc:8080  # outro endereço do servidor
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

## Mudanças em relação à Fase 4

1. Menu com modos convidado e logado (no convidado, `4` agora é "Entrar / criar conta" e `5` é "Sair").
2. Logado, a derrota também é registrada (no servidor); abortar continua sem registro.
3. Caixa de fim de partida com o status do envio e a posição no Top 10 global.
4. Novas telas: Entrar / criar conta e Ranking global.
