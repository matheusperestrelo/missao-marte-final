# Verificação final — ajuste-fechamento-entrega

**Veredito:** APROVADA
**Branch:** chore/fechamento-entrega
**Commits da spec:** 1 (`fa941a3`, "docs: inicia implementação"). As mudanças das tarefas 1 a 3 e as revisões estão na working tree, sem commit, porque o usuário decidiu commitar a spec só no final. A verificação foi feita sobre a working tree.

## Cobertura

| Requisito | Critério | Teste(s) | Situação |
|---|---|---|---|
| ajuste | — | testes existentes intactos | coberto |

`git diff main --name-status` (branch + working tree) só mostra `.gitignore`, `README.md`, `docs/relatorio-tecnico.md`, `docs/retrospectiva.md`, `fases/fase-06-android/servidor/README.md`, `fases/fase-06-android/servidor/insomnia.json` (renomeado de `insumos/rotas-insomnia.json`), `specs/README.md` e `tasks.md`. Nenhum arquivo de código, teste ou build mudou, e nenhum teste foi apagado ou pulado.

Conferências do conjunto:

- Tarefas 1, 2 e 3 com `[x]` e `status: done`; revisões `01-r1`, `02-r1` e `03-r1` aprovadas.
- `bin/` no `.gitignore` (linha 8); `git ls-files` não tem arquivos em `/bin/`.
- `insomnia.json` é JSON válido; a pasta `insumos/` não existe mais; os links estão em `README.md:136` e `fases/fase-06-android/servidor/README.md:128`.
- `grep -n "preencher" README.md docs/*.md` só devolve as três lacunas da Fase 7 que a tarefa 2 manda manter: `docs/relatorio-tecnico.md:149` e `:162`, e `docs/retrospectiva.md:39`.
- GitHub, conferido só com leitura: milestones Fase 0 a Fase 6 estão `closed` com 0 issues abertas; Fase 7 (1 aberta) e Sprint 5 (3 abertas) estão `open`. No Project nº 12, #24 e #25 estão em Concluído, #26 e #29 em Em Andamento, #27 e #28 em Em Revisão. As issues abertas são só #26 a #29, cada uma com o responsável pedido.

## check.sh

passou (`check.sh: tudo passou`)

## Pendências

- **Commits (processo):** nenhuma das três tarefas foi commitada. Antes do PR, o usuário precisa commitar a working tree. O índice está parcial: o `tasks.md` tem uma parte staged e outra não, e `reviews/` não está rastreada. As mensagens previstas nas tarefas são:
  - `chore: ignora bin/ e versiona a coleção do Insomnia`
  - `docs: preenche lacunas do relatorio, retrospectiva e README`
  - `docs: registra acerto do GitHub Project em ajuste-fechamento-entrega`
  - `docs: verifica spec ajuste-fechamento-entrega`
- **Notas da tarefa 1:** desvio registrado. O JSON original tinha uma quebra de linha crua dentro de uma string (linha 58), e ela foi trocada por um espaço para o arquivo ficar importável. O desvio é justificado e não muda o significado da requisição.
- **Revisão 02-r1, sugestão 1:** em `docs/relatorio-tecnico.md:126-127`, a frase nova não tem linha em branco antes, então se junta ao parágrafo anterior. O "(ver abaixo)" fica redundante e a Fase 0 aparece citada duas vezes seguidas. É só redação.
- **Revisão 03-r1, sugestão 1:** as `notas:` da tarefa 3 dizem "#24 e #25 já estavam fechadas (não foi preciso fechar)". Pelo histórico das issues, as duas foram fechadas em 2026-12-01, logo após a mudança de status. O estado final está correto; só o registro está impreciso.
- **Revisão 03-r1, sugestão 2:** os projects "untitled" nº 1 e 2, também com 0 itens, ficaram fora da lista da tarefa. Os nº 3 a 11 foram mantidos por decisão do usuário.
- **Fora deste ajuste (por definição):** seção 6 do relatório, lacunas da Fase 7, contagens de testes e commits, linha 20 e "Como executar" da Fase 7 no README. Tudo isso fica para o ajuste depois do merge da Fase 7.

## Roteiro de QA

1. Abrir o `README.md` da raiz no GitHub ou num visualizador de Markdown → **esperado:** a tabela "Equipe" tem os três logins como links que abrem os perfis corretos, e na linha 136 o link `insomnia.json` abre o arquivo da Fase 6.
2. No Insomnia, usar Import → `fases/fase-06-android/servidor/insomnia.json` → **esperado:** a importação funciona sem erro e cria o workspace "Missão Marte — API" com as requisições e os ambientes. Opcional: subir o servidor da Fase 6 e rodar registro, login e envio de partida pela coleção.
3. Ler `docs/relatorio-tecnico.md`, seções 4, melhorias futuras e 7 → **esperado:** os textos aprovados estão lá, sem contradição sobre os roteiros manuais da Fase 0 e da Fase 1, e a única lacuna restante é a da Fase 7. Decidir se aplica a sugestão de redação das linhas 126-127.
4. Ler `docs/retrospectiva.md` → **esperado:** a abertura diz "revisadas pela equipe em 2026-12-01", as seções 1, 2, 3 e 5 trazem os textos aprovados sem "_(sugestão — revisar)_", e a única lacuna é a da linha 39.
5. Rodar `git status` após um build de qualquer fase na IDE → **esperado:** nenhuma pasta `bin/` aparece como não rastreada.
6. Abrir o Project nº 12 no GitHub → **esperado:** #24 e #25 em Concluído e fechadas, com o comentário "Entregue no PR #46 (spec fase6-android-build)"; #26 e #29 em Em Andamento; #27 e #28 em Em Revisão; todas as issues com responsável. As milestones Fase 0 a Fase 6 estão fechadas.
7. Rodar `.workflow/check.sh` → **esperado:** `check.sh: tudo passou`. O comportamento do jogo e do servidor não muda.

## Próximos passos

- APROVADA: commits das tarefas pelo usuário (ver Pendências), QA pelo usuário, merge e conclusão da spec (active/ → done/).
