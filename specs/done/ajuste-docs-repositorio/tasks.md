> **Concluída em 2026-11-29.** Diferenças do planejado: a coluna github da tabela da equipe no `README.md` ficou com `<!-- preencher -->`, pendente para o usuário; `fase-07-evolucao-livre/` aparece só como marcador, e os pontos de extensão da Fase 7 foram escritos a partir do código, sem consultar o `ESCOPO-PROJETO.md`; os commits foram feitos só no fim da spec.

# Tarefas: ajuste-docs-repositorio

**Issue:** a criar ("Documentação final do repositório") · **Depende de:** 17 (`fase6-android-build`) · **Branch:** `chore/docs-repositorio`

Ajuste só de documentação, para os entregáveis do repositório da seção 12
do `ESCOPO-PROJETO.md` ("Instruções para rodar cliente e servidor;
requisitos de ambiente; comandos de build/teste; documentação dos
endpoints e configurações"). Ele cria `docs/arquitetura.md` e completa o
`README.md` da raiz. A seção da Fase 6 no README já foi escrita pela spec
17 (tarefa 9): manter e encaixar, sem reescrever.

Pontos de partida: `docs/fase-00-arquitetura.md`, `docs/contratos.md`,
`fases/fase-01-refatoracao/docs/fase-01-tutorial.md`, `docs/fase-0{2..6}-tutorial.md`,
os READMEs de cada fase e as specs em `specs/done/` (requisitos, design e
"Decisões e alternativas descartadas").

- [x] 1. Escrever `docs/arquitetura.md` e completar o `README.md` da raiz
  - status: done
  - Não alterar nenhum arquivo fora desses dois: nada em `fases/`, `specs/` ou nos outros `docs/`. O `check.sh` deve continuar passando. Toda afirmação sobre o código cita a classe ou o arquivo real.
  - **`docs/arquitetura.md`:**
    1. Visão geral da evolução (console → camadas → Gradle → libGDX → interface gráfica → cliente/servidor → Android), com um diagrama Mermaid por etapa relevante: antes (Fase 0, reaproveitando o de `fase-00-arquitetura.md`), camadas (Fase 1), módulos `core`/`lwjgl3`/`tools`/`android` (Fases 3 a 6) e cliente ↔ servidor (Fase 5).
    2. Regras de dependência entre camadas e como são verificadas (grep do `check.sh`), com o motivo.
    3. ADRs curtos (contexto, decisão, consequências, alternativa descartada) para pelo menos: camadas e portas (`RankingRepository`, `ServidorDoJogo`); `MissaoFactory` com `Random` injetado; eventos do turno (`EventoJogo`); controles sem libGDX e telas finas; `Recursos` com `AssetManager` e assets gerados no `tools`; dois builds independentes (cliente Gradle 8.7, servidor 9.8.2); JWT sem estado + BCrypt + `ProblemDetail` + DTOs `record`; ranking global calculado por consulta; módulo `android` opcional por SDK e modo toque no `core`; troca das APIs da API 26. Tirar as alternativas descartadas dos `design.md` das specs.
    4. Pontos de extensão para a Fase 7 (`TipoElemento`, `TipoEvento`, `MissaoFactory`, símbolo → imagem).
  - **`README.md` da raiz:**
    1. Estrutura completa de `fases/` (0 a 6, com a 7 marcada como "em andamento") e de `docs/`, com links para cada README de fase e cada tutorial.
    2. Requisitos: JDK 17 (e o aviso do Gradle 8.7 em JDK mais novo), Android SDK só para a Fase 6, `-XstartOnFirstThread` no macOS já tratado pelo build.
    3. Como rodar cada fase (0 a 6): comandos de build, testes e execução. Na Fase 5 e 6, ordem servidor → cliente.
    4. Servidor: rotas (tabela curta, com link para o README do servidor e o `requests.http`), variáveis de ambiente (`MISSAOMARTE_JWT_SEGREDO`, `MISSAOMARTE_DADOS`, `SERVER_ADDRESS`, `SERVER_PORT`), porta, `/api/saude` e onde fica o banco H2.
    5. Propriedades do cliente (`missaomarte.servidor`, `missaomarte.semente`, `-PservidorPadrao` no Android).
    6. Equipe: manter a tabela e deixar a coluna "github" com `<!-- preencher -->` em cada linha vazia (não inventar usuários).
  - Commit sugerido: `docs: adiciona arquitetura e completa o readme da raiz`.
  - _Requisitos: nenhum (ajuste)_
  - notas: Criado `docs/arquitetura.md` (evolução com 4 diagramas Mermaid, regras de dependência e como o `check.sh` as verifica, 10 ADRs com alternativas tiradas dos `design.md`, pontos de extensão da Fase 7) e completado o `README.md` da raiz (estrutura de `fases/` 0 a 7, tabela de READMEs e tutoriais, requisitos, comandos das Fases 0 a 6, tabela de rotas e variáveis do servidor, propriedades do cliente, coluna github com `<!-- preencher -->`). A seção da Fase 6 foi mantida, só com a linha do servidor antes do cliente. Nenhum outro arquivo alterado; `check.sh` passou. Combinado com o usuário: sem commit até o fim da spec, mudanças fora do stage. Pendências para o revisor/usuário: a pasta `fase-07-*` do README é um marcador (ainda não existe); a descrição da Fase 7 em `ESCOPO-PROJETO.md` não foi consultada. Os comandos foram conferidos nos README e `build.gradle` das fases, não executados um a um (só o `check.sh` completo rodou). Rodada 2 (revisão 01-r1): linha da Fase 0 do README agora linka `fases/fase-00-console/src/README.md` (avisando que descreve a pasta original `fase-0-oopuro`); marcador da Fase 7 passou a `fase-07-evolucao-livre/` (nome do `ESCOPO-PROJETO.md:64`); seta `infra --> dom` do diagrama 1.4 trocada por `infra -. implementa .-> app`. Sugestões 3 e 4 ficam para o usuário: preencher a coluna github antes da entrega (o comentário HTML não aparece renderizado) e rodar no QA `./build.sh run` (Fase 1) e `./gradlew :tools:gerarAssets` (Fase 4). Sem commit, nada no stage (combinado: commits no final); `check.sh` passou.
