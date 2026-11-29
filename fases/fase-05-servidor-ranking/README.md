# Fase 5 — Servidor e ranking global

O jogo ganha contas e um ranking global. A pasta tem dois projetos:

| Pasta | O que é | Build |
|---|---|---|
| [`servidor/`](servidor/README.md) | API REST em Spring Boot: cadastro, login com JWT, partidas, histórico, ranking global e saúde | Gradle 9.8.2 |
| [`cliente/`](cliente/README.md) | O jogo da Fase 4 falando com o servidor: tela Entrar/Criar conta, envio da partida e ranking global | Gradle 8.7 |

Detalhes e decisões: [docs/fase-05-tutorial.md](../../docs/fase-05-tutorial.md).

## Dois builds independentes

Cliente e servidor são dois projetos Gradle separados, cada um com o seu
Wrapper:

- o cliente herda o Gradle 8.7 das fases anteriores;
- o servidor usa Spring Boot 4, que exige o Gradle 9.8.2.

O servidor não depende do código do jogo: se precisar de algo, duplica (por
exemplo, o enum de dificuldade). O cliente só conhece a API (rotas e JSON).
Assim cada lado evolui, compila e é testado sozinho, e o servidor nem precisa
do libGDX.

## Como jogar online (fluxo completo)

Os dois precisam de JDK 17 (`JAVA_HOME` apontando para ele).

1. Num terminal, suba o servidor:
   ```bash
   cd fases/fase-05-servidor-ranking/servidor
   ./gradlew bootRun
   ```
2. Em outro terminal, abra o jogo:
   ```bash
   cd fases/fase-05-servidor-ranking/cliente
   ./gradlew :lwjgl3:run
   ```
3. No Menu, `4` abre **Entrar / criar conta**. `F2` alterna para "Criar conta";
   digite nome e senha (`Tab` troca o campo) e `Enter`. Criar a conta já entra.
4. Logado, `1` joga com o nome da conta. No fim (vitória **ou** derrota) a
   partida vai para o servidor; depois de uma vitória, `Enter` mostra o Top 10
   global e a sua posição.
5. `2` no Menu logado mostra o ranking global a qualquer momento.

Sem servidor o jogo continua funcionando no modo convidado (ranking local),
como na Fase 4.
