# Retrospectiva da equipe

Escrita em 2026-11-29, antes da Fase 7. Por decisão da equipe, a Fase 7 foi movida para frente e a documentação considera só o que foi implementado até a Fase 6; ela será atualizada quando a Fase 7 terminar. A seção 1 vem do alinhamento com o integrante que conduziu o projeto; as seções 2 e 3 foram montadas a partir do repositório e **revisadas pela equipe em 2026-12-01**; a seção 4 só usa fatos do `git log` e das specs. Relatório técnico: [relatorio-tecnico.md](relatorio-tecnico.md).

## 1. O que foi difícil

1. **A Fase 6, por ter que rodar o Android** (SDK, APK, emulador). O Matheus, que desenvolveu a Fase 6, não conseguiu subir o emulador na máquina dele e não tinha celular Android; os testes foram feitos em conjunto com o João, no emulador dele. Lá o jogo demorou a carregar e, nas primeiras tentativas, a partida não abriu, sem erro no log.
2. **Decidir as melhorias extras** (Fase 7). Muitas ideias possíveis e pouco prazo; escolhemos o escudo por caber nos pontos de extensão da `GameSession`.
3. **Lidar com um banco local com JPA/Hibernate (H2), que nunca tinha sido usado** (servidor da Fase 5). Primeiro contato com entidades, repositórios e banco em arquivo; a separação entre entidade e DTO exigiu atenção.
4. **Continuar mantendo o critério de separação dos módulos nas últimas etapas**: libGDX, rede e Android sem contaminar `domain` e `application`. Cada fase nova (libGDX, rede, Android) puxava dependências para dentro do núcleo; o `grep` de imports no `check.sh` ajudou a barrar isso.

## 2. O que funcionou

- **Camadas desde a Fase 1.** Trocar a interface sem mexer nas regras: o `domain` do cliente da Fase 5 é idêntico ao da Fase 4, e o console, o libGDX e o Android usam a mesma `GameSession`. A Fase 2 só trocou o build, e o `comparar-hash.sh` confirmou 33 arquivos idênticos (tutorial da Fase 2, seção 10).
- **Regras de camadas no `check.sh`.** Um `grep` de `import` impede libGDX e Android em `domain`, `application` e `infrastructure` em todas as fases, e o mesmo script confere que a Fase 0 não mudou.
- **Specs com revisão por tarefa.** Cada tarefa foi revisada e o resultado ficou em `reviews/` (por exemplo, `specs/done/fase6-android-build/reviews/`), e as specs fecharam com uma verificação final.
- **Contagem de testes.** 452 testes automáticos na Fase 6 (341 no cliente e 111 no servidor), todos passando no `check.sh` de 2026-11-29 (origem e detalhe em [relatorio-tecnico.md](relatorio-tecnico.md), seção 4).

## 3. O que faríamos diferente

- **Instalar o Android SDK e decidir a melhoria na Sprint 1.** O próprio `ESCOPO-PROJETO.md` pedia o SDK antes da Sprint 4 e a decisão da melhoria no início dela; a Fase 7, prevista para a Sprint 4, não tinha começado no último dia dela (29/11).
- **Distribuir commits e PRs entre os integrantes.** Dos 150 commits sem merge, 143 são do Matheus, 6 de João Gabriel Rocha e 1 de "Andre Felipe" (identidade do commit, o André Felipe da tabela de participação); dos 17 PRs integrados, 16 foram mesclados pelo Matheus e 1 por "Felipepss27" (`git log`, 2026-11-29).
- **Mover o Kanban todo dia.** O quadro ficou atrás do trabalho real: as issues da Fase 6 continuaram em Backlog depois do merge e quase todas estavam sem responsável até 01/12, quando o quadro foi acertado.
- **Puxar todo trabalho pela fila de specs.** O cliente da Fase 5 (PR #45) foi feito fora dela, e a Fase 2 e a Fase 3 entraram por PRs de integrantes e foram regularizadas depois (`docs: inicia regularização de fase2-gradle e fase2-testes-junit`, 2026-11-21; `docs: conclui specs da fase 3 (8 a 12) e atualiza fila e contratos`, 2026-11-26).
- **Dar mais tempo e atenção à Fase 6**, a mais difícil por depender do Android.
- **Supabase como melhoria incremental.** Depois da versão pedida (Spring Boot, JPA e H2), integrar o banco e a autenticação do Supabase, por praticidade.

## 4. Fatos do período

**Fases contra as sprints do `ESCOPO-PROJETO.md`** (datas dos PRs integrados, `git log`):

| Sprint prevista | Fases previstas | O que o histórico mostra |
|---|---|---|
| 1: 03/11 a 08/11 | 0, 1, 2 | Repositório criado em 07/11 com a Fase 0. Análise e arquitetura da Fase 0 integradas em 14/11 (PRs #11 e #12). Fase 1 integrada em 20/11 (PRs #30 a #32). Fase 2 integrada em 21/11 (PR #33) |
| 2: 09/11 a 15/11 | 3, 4 | Fase 3 integrada em 26/11 (PR #38). Fase 4 em 27/11 e 28/11 (PRs #41 e #42) |
| 3: 16/11 a 22/11 | 5 | Servidor integrado em 26/11 (PRs #37 e #40); cliente em 29/11 (PR #45) |
| 4: 23/11 a 29/11 | 6, 7 | Fase 6 integrada em 29/11 (PR #46). Fase 7 não iniciada em 29/11 e adiada |

Ou seja, as fases 1 a 4 chegaram de 11 a 13 dias depois do fim da sprint prevista, e a Fase 5 de 4 dias (servidor) a 7 dias (cliente). A Fase 7, prevista no escopo para a Sprint 4, não tinha começado em 29/11 e foi adiada, por decisão da equipe ("a fase 7 está movida para frente e as documentações serão atualizadas depois de ela terminar"). A documentação considera só o que foi implementado até a Fase 6 e será atualizada quando a Fase 7 terminar. <!-- preencher: sprint ou data em que a Fase 7 será feita, quando a equipe definir -->

**Cortes de escopo por prazo** (alinhamento de 2026-11-29, registrado na spec `ajuste-relatorio-final`; limitações completas nos tutoriais):

- Fase 4: efeitos, repetição de tecla e tecla `M`.
- Fase 5: "Meu histórico" (o servidor tem a rota, o cliente não tem a tela).
- Fase 6: toque completo e configuração do servidor (a Fase 6 foi reduzida à spec 17).

## 5. Comentários pessoais

- Matheus Correia: A parte do projeto em que mais aprendi foi coordenar o desenvolvimento geral, dividindo-o em fases e criando especificações de acordo com os requisitos. Também aprendi a usar ferramentas do ecossistema Java que eu não conhecia, como o Gradle e o H2.
- André Felipe: Aprendi a modelar melhor as telas de um jogo, a dividir melhor as responsabilidades de um projeto e a subir e testar uma aplicação Java com servidor Spring Boot.
- João Gabriel Rocha: Aprendi a gerenciar melhor um projeto de forma colaborativa, dependendo de outros integrantes para terminar o meu trabalho, e a discutir requisitos de um projeto. Também aprendi como funcionam os testes de uma função em Java, que antes eu só tinha visto na teoria.
