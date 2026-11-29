# Verificação final — ajuste-relatorio-final

**Veredito:** APROVADA
**Branch:** chore/relatorio-final
**Commits da spec:** 0. Por exceção combinada com o usuário, nada foi commitado até o final. O trabalho aprovado está no stage: `docs/relatorio-tecnico.md`, `docs/retrospectiva.md`, `specs/README.md` (status "em andamento"), `tasks.md` e `reviews/01-r1.md` a `01-r3.md`. Verifiquei com `git diff --cached main`.

## Cobertura

| Requisito | Critério | Teste(s) | Situação |
|---|---|---|---|
| ajuste | — | testes existentes intactos | coberto |

O stage contra `main` tem só os dois documentos novos e arquivos da spec. Nenhum arquivo de código, teste ou o `check.sh` foi alterado, apagado ou pulado, e não há arquivos fora do stage. A única tarefa está `[x]` com `status: done`, aprovada na revisão `01-r3`.

Também conferi por amostragem, em 2026-11-29, os números citados nos documentos:
- **Commits:** `git log --no-merges` dá 150: 140 de "Matheus Perestrelo Correia", 3 de "Matheus Correia", 6 de João Gabriel Rocha e 1 de "Andre Felipe".
- **PRs:** 17 merges de PR, 16 de Matheus Perestrelo Correia e 1 de Felipepss27.
- **Testes,** contados nos XML depois do `check.sh`: Fase 6 `core` 320, `tools` 21 e servidor 111; Fase 2 com 75; Fase 3 `core` com 157.
- **Marcadores:** os `<!-- preencher -->` estão presentes, 7 no relatório e 6 na retrospectiva.

## check.sh

passou (`bash .workflow/check.sh` em 2026-11-29, saída `check.sh: tudo passou`)

## Pendências

- Decisão do usuário (registrada pelo orquestrador e nas `notas:` da tarefa 1): a Fase 7 foi adiada. A documentação considera só o que foi implementado até a Fase 6 e será atualizada quando a Fase 7 terminar. Os dois documentos dizem isso (relatório, linhas 3, 18 e 147; retrospectiva, linhas 3, 23, 37 e 39). A seção 6 do relatório e a linha "Fase 7" da tabela de participação ficam com `<!-- preencher -->` até lá.
- Revisão 01-r1, sugestão 1, repetida em 01-r2 e 01-r3: o relatório está no limite. Ele dá 4 páginas em A4 com Times 11/12 pt e margens de 2,5/2 cm, mas passa para 5 com formatação ABNT (Arial 12, entrelinha 1,5, margens de 3/2 cm). Se for preciso cortar, a revisão 01-r1 sugeriu a tabela da seção 3 (linhas 92-103) ou juntar "Cortes por prazo" às limitações.
- Revisão 01-r3, sugestão 1, ainda não aplicada: em `docs/retrospectiva.md:39`, a citação entre aspas começa com "a fase 7 está movida [...]", mas a fala registrada nas `notas:` começa com "fase 7 está movida". Copiar o texto exato ou tirar as aspas.
- Revisão 01-r3, sugestão 2, ainda não aplicada: em `docs/relatorio-tecnico.md:3` e `:147` e em `docs/retrospectiva.md:3` e `:39`, o texto diz "por decisão da equipe", mas quem registrou a decisão foi o usuário. Confirmar se a equipe toda decidiu, ou trocar por "a Fase 7 foi adiada".
- Notas da tarefa 1: campos que dependem do usuário e dos integrantes, todos em `<!-- preencher -->`:
  - resultado do QA manual no celular (Fase 6) e do roteiro manual da Fase 1;
  - Kanban;
  - prioridades das melhorias;
  - detalhes das dificuldades;
  - seção da Fase 7 e a sprint ou data dela;
  - "Outras contribuições";
  - comentários pessoais.
- Os números de commits e PRs são do estado em 2026-11-29, antes do commit desta spec. Depois do commit e do merge do PR desta branch, o `git log` vai mostrar mais commits e 18 PRs. O texto não fica errado, porque informa a data da contagem, mas vale decidir se atualiza os números antes da entrega.

## Roteiro de QA

1. Ler `docs/relatorio-tecnico.md` inteiro, de preferência renderizado (GitHub ou preview de Markdown) → **esperado:** seções 1 a 7 presentes, 4 trechos de código legíveis, links para `arquitetura.md`, os tutoriais e `specs/planned/briefing-fase7/` abrindo os arquivos certos, e nenhum fato que você não reconheça.
2. Ler `docs/retrospectiva.md` inteiro → **esperado:**
   - a seção 1 traz as quatro dificuldades nas suas palavras;
   - as seções 2 e 3 estão marcadas "sugestão — revisar". Revise o texto delas e tire a marca quando concordar;
   - a tabela da seção 4 bate com o que você lembra das datas.
3. Conferir as contagens de testes. Rodar `bash .workflow/check.sh` e depois, para cada projeto, somar o atributo `tests` dos XML. Exemplo: `cat fases/fase-06-android/cliente/core/build/test-results/test/*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ - | bc`. → **esperado:** Fase 2 = 75; Fase 3 `core` = 157; Fase 4 `core` 221 + `tools` 18; Fase 5 cliente `core` 281 + `tools` 18 e servidor 107; Fase 6 cliente `core` 320 + `tools` 21 e servidor 111. Isso dá 452 na Fase 6 (relatório, seção 4).
4. Conferir commits e PRs.
   - `git log --no-merges --format=%an | sort | uniq -c` → **esperado:** 150 no total (140 + 3 do Matheus, 6 do João, 1 do Andre Felipe), antes do commit desta spec.
   - `git log --merges --format='%an|%s' | grep 'pull request'` → **esperado:** 17 PRs, 16 do Matheus e o #38 por Felipepss27.
   - As datas dos merges devem bater com a tabela da retrospectiva, seção 4.
   - Decidir se atualiza os números depois do commit e do merge desta spec.
5. Preencher os campos `<!-- preencher -->` que dependem de você e dos integrantes (`grep -n preencher docs/relatorio-tecnico.md docs/retrospectiva.md`):
   - resultado do QA manual no celular (Fase 6) e do roteiro da Fase 1 (relatório, linha 127);
   - prioridades das melhorias (relatório, linha 143);
   - "Outras contribuições" de cada integrante e o integrante da Fase 7 (relatório, linhas 159-162);
   - detalhes das dificuldades (retrospectiva, linha 12);
   - Kanban (retrospectiva, linha 25);
   - comentários pessoais de cada integrante (retrospectiva, linhas 49-51).

   A seção 6 do relatório e a sprint ou data da Fase 7 (retrospectiva, linha 39) ficam para quando a Fase 7 terminar.
   **Esperado:** os marcadores que sobrarem são só os da Fase 7.
6. Exportar o relatório com a formatação exigida na entrega (fonte, tamanho, entrelinha e margens do AVA ou do professor) → **esperado:** entre 2 e 4 páginas. Se passar de 4, cortar como sugerido nas Pendências.
7. Decidir as duas sugestões de texto da revisão 01-r3 ("decisão da equipe" e a citação literal na linha 39 da retrospectiva).

## Próximos passos

- APROVADA: QA pelo usuário com o roteiro acima, depois o commit de tudo o que está no stage (pela exceção combinada), o merge e a conclusão da spec (active/ → done/).
- Quando a Fase 7 terminar: atualizar a seção 6 do relatório, a tabela de participação e a seção 4 da retrospectiva. Isso fica numa nova spec ou ajuste, pelo Planejador.
