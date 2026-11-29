# Verificação final — ajuste-docs-repositorio

**Veredito:** APROVADA
**Branch:** chore/docs-repositorio
**Commits da spec:** 0. O usuário combinou que ninguém commita até o fim da spec, e todo o trabalho aprovado está no stage: `README.md`, `docs/arquitetura.md`, `specs/README.md`, `tasks.md`, `reviews/01-r1.md` e `reviews/01-r2.md`. A verificação cobriu o `git diff --cached`.

## Cobertura

| Requisito | Critério | Teste(s) | Situação |
|---|---|---|---|
| ajuste | — | testes existentes intactos | coberto |

No stage não há nenhum arquivo de teste nem de código, e nada em `fases/`. Também não há alterações fora do stage nem arquivos não rastreados. A tarefa 1 está `[x]` com `status: done`. Ela foi aprovada na rodada 2 (`reviews/01-r2.md`), depois que o único bloqueante da rodada 1 foi resolvido. Nenhum comportamento observável mudou, porque a spec só mexe em documentação.

Conferências automáticas feitas nesta verificação:
- Todos os links relativos de `README.md` e `docs/arquitetura.md` apontam para arquivos que existem.
- `docs/arquitetura.md` tem os 4 blocos Mermaid que a tarefa pede.

## check.sh

Passou ("check.sh: tudo passou", saída 0), das Fases 0 a 6. A execução não deixou arquivos novos na working tree.

## Pendências

- Notas da tarefa 1 e revisões 01-r1/01-r2 (sugestão repetida): a coluna github da tabela da equipe (`README.md:174-176`) está com `<!-- preencher -->`. Como o comentário HTML não aparece renderizado, as células parecem vazias. O usuário precisa preencher antes da entrega.
- Notas da tarefa 1 e revisões 01-r1/01-r2 (sugestão repetida): os comandos do README foram conferidos contra os `build.gradle` e o `build.sh`, mas não foram executados um a um. O `check.sh` não roda `./build.sh run` (Fase 1), `./gradlew :tools:gerarAssets` (Fase 4), os `:lwjgl3:run`, os `bootRun` e o `:android:assembleDebug`.
- Notas da tarefa 1: `fase-07-evolucao-livre/` no README é um marcador de uma pasta que ainda não existe, marcado como "em andamento". Quando a Fase 7 existir, conferir se o nome bate.
- Notas da tarefa 1: a descrição da Fase 7 em `ESCOPO-PROJETO.md` não foi consultada para os pontos de extensão em `docs/arquitetura.md`. Eles foram escritos a partir do código (`TipoElemento`, `TipoEvento`, `MissaoFactory`, `Imagem.doSimbolo`).

## Roteiro de QA

Rodar a partir da raiz do repositório, com JDK 17.

1. Fase 0: `cd fases/fase-00-console && javac -encoding UTF-8 -d out src/*.java && java -cp out Main` → **esperado:** o jogo de console abre e aceita comandos. Depois, apague `out/` e confira que `git status` não mostra nada novo em `fases/fase-00-console/src`.
2. Fase 1: `cd fases/fase-01-refatoracao && ./build.sh run` → **esperado:** compila em `out/` e abre o jogo de console em camadas, jogável até o fim de uma partida. O `check.sh` não roda este comando.
3. Fase 2: `cd fases/fase-02-gradle && ./gradlew run --console=plain` → **esperado:** o jogo roda no terminal.
4. Fase 3 e Fase 4: `./gradlew :lwjgl3:run` em cada pasta → **esperado:** a janela abre (no macOS, sem precisar passar `-XstartOnFirstThread` à mão).
5. Fase 4: `cd fases/fase-04-interface-grafica && ./gradlew :tools:gerarAssets` → **esperado:** a tarefa termina com BUILD SUCCESSFUL e gera de novo as imagens e os sons. Depois, rode `git status`: se aparecerem assets alterados, avalie se o README deve avisar que o comando sobrescreve arquivos versionados. O `check.sh` não roda este comando.
6. Fase 5, na ordem servidor → cliente: `cd fases/fase-05-servidor-ranking/servidor && ./gradlew bootRun` e, em outro terminal, `curl http://127.0.0.1:8080/api/saude` → **esperado:** a resposta de saúde, com o banco H2 criado em `./dados`. Depois, `cd fases/fase-05-servidor-ranking/cliente && ./gradlew :lwjgl3:run` → **esperado:** o cliente conecta, faz cadastro/login e mostra o ranking global.
7. Fase 6: os três comandos do README na ordem (servidor, desktop e, se houver Android SDK, `./gradlew :android:assembleDebug`) → **esperado:** o servidor sobe, o desktop conecta e o APK é gerado.
8. Variáveis e propriedades: suba o servidor com `SERVER_PORT=8081` e rode o cliente com `-Pmissaomarte.servidor=http://127.0.0.1:8081` → **esperado:** o cliente conecta na porta nova, como o README descreve.
9. Links: no GitHub, clique em cada link do `README.md` (estrutura, tabela de READMEs e tutoriais, link do servidor e do `requests.http`) e do `docs/arquitetura.md` → **esperado:** nenhum leva a 404. A existência dos caminhos já foi conferida localmente, mas não a navegação.
10. Diagramas: abra `docs/arquitetura.md` no GitHub, depois do push → **esperado:** os 4 diagramas Mermaid aparecem como diagramas, sem erro de sintaxe: Fase 0, camadas da Fase 1, módulos `core`/`lwjgl3`/`tools`/`android` e cliente ↔ servidor. No diagrama 1.4, a seta pontilhada "implementa" vai de `infra` para `app`.
11. Equipe: preencha a coluna github em `README.md:174-176`, trocando cada `<!-- preencher -->` pelo usuário real → **esperado:** a tabela renderizada não tem células vazias.

## Próximos passos

- APROVADA: o usuário faz o QA acima e preenche a coluna github. Depois vêm os commits combinados para o fim da spec, o merge e a conclusão da spec (active/ → done/).
