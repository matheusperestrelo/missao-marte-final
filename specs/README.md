# Specs

## Fila de implementação (active/)

> **Divisão do trabalho:** as specs 8 a 12 (Fase 3), do André Felipe, já
> foram entregues (PR #38). As specs 13 e 14 (servidor da Fase 5) são do
> Matheus, assim como as specs 15 e 16 (Fase 4). Cada orquestrador só
> pega as specs do próprio integrante, mesmo que outra esteja elegível
> antes na fila. A spec 17 (Fase 6) é do Matheus; a Fase 7 será de outro
> integrante, depois dela.

| Ordem | Spec | Issue | Trilha | Depende de | Status | Resumo |
|---|---|---|---|---|---|---|

## Backlog (planned/)

Um briefing por fase: decisões já tomadas, specs previstas e perguntas em
aberto. Cada briefing vira specs em `active/` quando a fase for planejada.

| Spec | Resumo |
|---|---|
| briefing-fase7 | Melhoria: spec `fase7-escudo`, mecânica ainda a alinhar; copia a Fase 6, depois da spec 17; será planejada por outro integrante |

## Concluídas (done/)

| Ordem | Spec | Concluída em | Resumo |
|---|---|---|---|
| 1 | fase1-domain | 2026-11-20 | Cria a pasta da Fase 1 e a camada `domain` (posição, mapa, nave, passageiros, perigos, missão) |
| 2 | fase1-application | 2026-11-20 | `Acao`, `Dificuldade` com parâmetros, `MissaoFactory`, `GameSession` com eventos do turno, regra do Top 5 |
| 3 | fase1-console-infra | 2026-11-20 | Console com as frases da Fase 0, ranking em arquivo JSON, `Main` de composição e `build.sh` |
| 4 | fase2-gradle | 2026-11-21 | Fase 1 movida para o layout Gradle (Wrapper 8.7, plugin `application`, Java 17), fontes idênticos conferidos por `comparar-hash.sh` |
| 5 | fase2-testes-junit | 2026-11-21 | JUnit 5 (BOM 5.10.x) e testes de domínio, ação, dificuldade, fábrica, sessão e ranking, sem alterar `src/main/java` |
| 6 | ajuste-fase1-contratos | 2026-11-22 | `docs/contratos.md`: contratos da Fase 1 como implementados e proposta da API/porta da Fase 5 (só documentação) |
| 7 | ajuste-fase1-tutorial | 2026-11-22 | `fases/fase-01-refatoracao/docs/fase-01-tutorial.md`: SOLID, GRASP, padrões, diagramas, limitações e roteiro manual (só documentação) |
| 8 | fase3-estrutura-libgdx | 2026-11-26 | Fase 3 multi-módulo (`core` + `lwjgl3`, libGDX 1.12.1): regras e testes da Fase 2 em `core` (sem console), `Game`, `TelaBase` e janela 800×600 abrindo |
| 9 | fase3-ranking-service | 2026-11-26 | `application.ranking` com `RankingService` Top 10 (só vitória, > 0, lista cheia só aceita maior que o 10º); remove o `RankingTop5` e migra os testes |
| 10 | fase3-telas-menu | 2026-11-26 | Menu (1 Jogar, 2 Ranking, 3 Limpar com confirmação, 4 Sair), Nova partida (nome até 20, dificuldade por setas, mapa fixo 11×11) e Ranking Top 10 com resumo |
| 11 | fase3-partida | 2026-11-26 | Partida na janela: tecla → `Acao` (só `E` embarca), mapa 11×11 com `MapaGeometria`, painel e mensagens, fim com `Enter` e registro único no Top 10 |
| 12 | ajuste-fase3-tutorial | 2026-11-26 | README da Fase 3 e `docs/fase-03-tutorial.md`: módulos, ciclo de vida, telas, composição, mudanças (Top 10, mapa fixo, `E`, sem console) e limitações (só documentação) |
| 13 | fase5-servidor-usuarios | 2026-11-24 | Servidor da Fase 5 (Spring Boot 4.1.2, Wrapper 9.8.2, H2 em arquivo): `/api/saude` pública, cadastro com BCrypt e 409 por nome normalizado, login JWT HS256 de 2 h, demais rotas protegidas com 401 em `ProblemDetail`, segredo < 32 bytes não sobe |
| 14 | fase5-servidor-partidas-ranking | 2026-11-26 | `POST /api/partidas` (usuário do token, validação, `posicaoRanking`), histórico paginado (`pagina` 0, `tamanho` 1–50) e ranking global Top 10 (melhor vitória por jogador, desempates); limitação da pontuação no README |
| 15 | fase4-assets-recursos | 2026-11-27 | Cria a Fase 4 copiando a Fase 3; módulo `tools` gera e commita imagens (PNG, animações em faixa) e sons (WAV sintetizados, música de ~8 s) em `core/assets`; catálogo `Imagem`/`Som` sem libGDX, símbolo → imagem (genérica se desconhecido), `Recursos` com `AssetManager` carregado uma vez; partida desenhada com imagens |
| 16 | fase4-interface-grafica | 2026-11-28 | `MundoRenderer` com animações e nave girando, movimento suave (~12 células/s), um som por turno e explosão por cima, música em laço (pausa no fim, volta no Menu), caixa final, HUD (barra, painel, rodapé), fundo e "selecionar" nas outras telas, semente `-Dmissaomarte.semente=N`; README e `docs/fase-04-tutorial.md` |
| 17 | fase6-android-build | 2026-11-29 | Fase 6 copiada da Fase 5: troca de APIs da API 26, módulo `android` opcional por SDK com APK de debug, toque mínimo (botões na partida em `ExtendViewport`, Menu, Nova partida com caixa nativa, Ranking, Voltar), servidor no build (`-PservidorPadrao`, padrão `10.0.2.2`), servidor com `SERVER_ADDRESS`/`SERVER_PORT`, JAR fixo e encerramento gracioso; README e `docs/fase-06-tutorial.md` |
| 18 | ajuste-docs-repositorio | 2026-11-29 | `docs/arquitetura.md` (evolução da Fase 0 à 6, 4 diagramas Mermaid, regras de dependência, 10 ADRs, pontos de extensão da Fase 7) e `README.md` da raiz completo (estrutura, comandos de todas as fases, variáveis, rotas, equipe) (só documentação) |
| 19 | ajuste-relatorio-final | 2026-11-29 | `docs/relatorio-tecnico.md` (4 páginas em A4, testes com números reais — 452 na Fase 6 —, commits e PRs pelo `git log`, participação, Fase 7 adiada) e `docs/retrospectiva.md` (as quatro dificuldades do usuário + rascunho por evidência marcado como sugestão) (só documentação) |
| 20 | ajuste-fechamento-entrega | 2026-12-01 | Sprint 5: `bin/` no `.gitignore`, coleção do Insomnia em `fases/fase-06-android/servidor/insomnia.json` (linkada nos READMEs), lacunas do README/relatório/retrospectiva preenchidas (exceto Fase 7), GitHub Project acertado (responsáveis, status, milestones Fase 0–6 fechadas; projects vazios mantidos) |
