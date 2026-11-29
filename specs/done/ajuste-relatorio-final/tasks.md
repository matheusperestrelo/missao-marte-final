> **Concluída em 2026-11-29.** Diferenças do planejado: a Fase 7 foi adiada por decisão do usuário, e os documentos consideram só o que foi implementado até a Fase 6, a atualizar quando a Fase 7 terminar; ficaram `<!-- preencher -->` para o usuário e os integrantes (resultados de QA manual, Kanban, prioridades das melhorias, detalhes das dificuldades, contribuições e comentários pessoais, Fase 7); as contagens de commits e PRs são de antes do merge desta spec; os commits foram feitos só no fim da spec.

# Tarefas: ajuste-relatorio-final

**Issue:** a criar ("Relatório técnico e retrospectiva") · **Depende de:** 18 (`ajuste-docs-repositorio`) · **Branch:** `chore/relatorio-final`

Ajuste só de documentação, para o relatório técnico (seção 12 do
`ESCOPO-PROJETO.md`: 2 a 4 páginas com arquitetura e decisões com trechos
de código, padrões e princípios, testes e resultados, dificuldades,
limitações e melhorias futuras, participação de cada integrante) e a
retrospectiva da equipe. A Fase 7 ainda não existe: o relatório **não**
espera por ela e deixa a seção marcada. Alinhamento de 2026-11-29.

Pontos de partida: `docs/arquitetura.md` (ajuste 18), os tutoriais das
fases, as seções de limitações e cortes dos tutoriais, as `notas:` e os
`reviews/final.md` das specs em `specs/done/`, e o `git log`.

- [x] 1. Escrever `docs/relatorio-tecnico.md` e `docs/retrospectiva.md`
  - status: done
  - Não alterar nenhum arquivo fora desses dois. O `check.sh` deve continuar passando. Não inventar fatos: o que não vier do repositório ou deste arquivo fica marcado com `<!-- preencher: ... -->`.
  - **`docs/relatorio-tecnico.md`** (2 a 4 páginas; resumir e linkar `arquitetura.md` e os tutoriais em vez de repetir):
    1. Visão geral do projeto e da evolução por fase.
    2. Arquitetura e decisões técnicas, com 3 a 5 trechos curtos de código real (ex.: `GameSession.jogar`, porta `ServidorDoJogo`, `MapeadorTeclas`/`BotaoToque` gerando a mesma `Acao`, `SegredoJwt`).
    3. Padrões e princípios: SOLID, GRASP e padrões de projeto, onde e por quê (resumo do tutorial da Fase 1 atualizado com as fases seguintes).
    4. Testes e resultados: contagem **real** por projeto, tirada da saída do `./gradlew clean build`/`test` de cada fase no momento da escrita (registrar a data e o comando nas notas), o que é teste automático e o que é manual com evidência.
    5. Dificuldades (as quatro da retrospectiva, resumidas), limitações (consolidadas dos tutoriais: pontuação não verificável pelo servidor, login sem limite de tentativas, sem "Meu histórico", cortes da Fase 4, toque mínimo no Android, servidor fixado no build etc.) e melhorias futuras.
    6. **Fase 7 — Evolução livre:** seção com `<!-- preencher pelo integrante da Fase 7: melhoria, decisão de arquitetura que facilitou, testes, limitações -->`, citando o `specs/planned/briefing-fase7/` como ponto de partida.
    7. Participação de cada integrante, com esta tabela (confirmada pelo usuário) e uma coluna "Outras contribuições" com `<!-- preencher -->`:
       - Matheus Correia: Fase 0 (análise e arquitetura, #2, #3), Fase 1 (domain, application, console e infra, #4 a #6, contratos e tutorial), Fase 4 (specs 15 e 16), servidor da Fase 5 (specs 13 e 14), Fase 6 (spec 17), planejamento por specs e integração dos PRs.
       - André Felipe (commits também como "Felipepss27"): Fase 3 (libGDX, telas, ranking Top 10, tutorial; #14, #15, #16, #35, PR #38).
       - João Gabriel Rocha: Fase 2 (Gradle, JUnit 5, tutorial; #8, #9, #10) e cliente da Fase 5 (porta `ServidorDoJogo`, HTTP e JSON, tela de conta, envio e ranking global, tutorial; #21 a #23, PR #45).
       - Fase 7: um dos três integrantes, a definir (`<!-- preencher -->`).
  - **`docs/retrospectiva.md`:**
    1. **O que foi difícil** (obrigatório, nas palavras do usuário, sem suavizar):
       - a Fase 6, por ter que rodar o Android (SDK, APK, emulador);
       - decidir as melhorias extras (Fase 7);
       - lidar com um banco local com JPA/Hibernate (H2), que nunca tinha sido usado;
       - continuar mantendo o critério de separação dos módulos nas últimas etapas (libGDX, rede e Android sem contaminar `domain`/`application`).
    2. **O que funcionou** _(rascunho por evidência, marcado "sugestão — revisar")_: camadas desde a Fase 1 permitindo trocar a interface sem mexer nas regras (ex.: `domain` do cliente da Fase 5 idêntico ao da Fase 4); regras de camadas no `check.sh`; specs com revisão por tarefa; contagem de testes.
    3. **O que faríamos diferente** _(rascunho por evidência, marcado "sugestão — revisar")_: instalar o Android SDK e decidir a melhoria na Sprint 1; distribuir commits e PRs entre os integrantes; mover o Kanban todo dia; puxar todo trabalho pela fila de specs (o cliente da Fase 5 foi feito fora dela).
    4. **Fatos do período** (do `git log` e das specs): datas reais de cada fase contra as sprints do escopo e os cortes de escopo por prazo (Fase 4: efeitos, repetição de tecla e tecla `M`; Fase 5: "Meu histórico"; Fase 6: toque completo e configuração do servidor).
    5. Um campo `<!-- preencher -->` por integrante para comentários pessoais.
  - Commit sugerido: `docs: adiciona relatorio tecnico e retrospectiva`.
  - _Requisitos: nenhum (ajuste)_
  - notas: Criados `docs/relatorio-tecnico.md` e `docs/retrospectiva.md`; nenhum outro arquivo alterado além deste `tasks.md`. Números de testes: `bash .workflow/check.sh` em 2026-11-29 (`./gradlew clean build` em cada projeto, JDK 17, tudo passou), somando `tests/failures/errors/skipped` dos XML de `build/test-results/test`: Fase 2 = 75; Fase 3 core = 157; Fase 4 core 221 + tools 18; Fase 5 cliente core 281 + tools 18, servidor 107; Fase 6 cliente core 320 + tools 21, servidor 111 (0 falhas em todos); Fase 1 só compila com `javac` (0 testes). Commits e PRs vêm de `git log` (150 sem merge: 143 Matheus nas duas identidades, 6 João, 1 André; 17 PRs integrados, 16 pelo Matheus e o #38 por Felipepss27). Datas dos PRs: `git log`. Código dos trechos copiado de `fases/fase-06-android`. Retrospectiva: seção 1 só com as quatro dificuldades do usuário, sem detalhes inventados; seções 2 e 3 marcadas "sugestão — revisar". Pendências em `<!-- preencher -->`: resultado do QA manual no celular (Fase 6) e do roteiro manual da Fase 1 (nenhum resultado registrado no repositório), "mover o Kanban todo dia" (o repositório não prova), prioridades de melhorias, detalhes das dificuldades, seção da Fase 7, "Outras contribuições" e comentários pessoais. Sem commit, por combinado (commits no final); `git add` não usado, stage intocado (só `specs/README.md`). Rodada 2 (review 01-r1): corrigido o intervalo de atraso das fases (4 a 13 dias) e a Fase 7 na Sprint 5, restrito o ID do critério aos testes das specs, mensagem de commit completa e "Andre Felipe" explicado como identidade do commit. Sem commit nem `git add`, por combinado. Rodada 3 (review 01-r2): a frase sobre a Fase 7 na Sprint 5 foi removida; os dois documentos dizem, por decisão do usuário ("fase 7 está movida para frente e as documentações serão atualizadas depois de ela terminar, por hora considerar o que já foi implementado"), que a Fase 7, prevista para a Sprint 4, não tinha começado em 29/11 e foi adiada, e que a documentação vale até a Fase 6. Sem sprint ou data nova (`<!-- preencher -->`). `relatorio-tecnico.md`: frase do ID reescrita ("testes dos critérios das specs"). Sem commit nem `git add`, por combinado.
