> **Concluída em 2026-12-01.** Diferenças do planejado: o JSON da coleção do Insomnia tinha uma quebra de linha crua dentro de uma string e foi corrigido (trocada por espaço) para importar; #24 e #25 foram fechadas neste ajuste (as notas da tarefa 3 dizem "já estavam fechadas"); os projects "untitled" vazios (nº 1 a 11) foram mantidos por decisão do usuário; a sugestão de redação em `docs/relatorio-tecnico.md:126-127` não foi aplicada; por decisão do usuário, os commits das tarefas foram feitos só no fim da spec.

# Tarefas: ajuste-fechamento-entrega

Ajuste da Sprint 5, alinhado com o usuário em 2026-12-01. Fecha o que a
revisão final contra o enunciado (`specs/referencia/enunciado-professor.md`)
apontou, exceto o que depende da Fase 7: higiene do repositório, lacunas
`<!-- preencher -->` dos documentos de entrega e estado do GitHub Project.
Nenhum código, teste ou configuração de build muda; o `check.sh` deve
continuar passando.

**Fora deste ajuste (fica para um ajuste depois do merge da Fase 7):**
seção 6 do relatório (Fase 7), menções a "Fase 7 adiada", contagens de
testes e de commits, linha 39 da retrospectiva (data da Fase 7), seção
"Como executar" da Fase 7 no README e a linha 20 do README ("em
andamento"). Não altere esses trechos.

Todo texto entre aspas abaixo veio do usuário ou foi aprovado por ele:
use-o como está (pode ajustar pontuação e concordância, não o conteúdo).
Não invente fatos, números ou opiniões além do que está aqui.

- [x] 1. Higiene: ignorar `bin/` e versionar a coleção do Insomnia
  - status: done
  - `.gitignore` da raiz: acrescentar `bin/` na seção "Compilação" (saída
    de IDE presente em todas as fases). Conferir antes com
    `git ls-files | grep '/bin/'` que nenhum arquivo versionado é afetado.
  - Mover com `git mv`
    `specs/active/ajuste-fechamento-entrega/insumos/rotas-insomnia.json`
    para `fases/fase-06-android/servidor/insomnia.json` (a pasta `insumos/`
    deve ficar vazia e sumir). Dentro do arquivo, trocar o nome do
    workspace `"Missão Marte — Fase 5 (QA)"` por `"Missão Marte — API"`;
    não mexer em requisições, ambientes nem nos `_id`. Conferir que não há
    token fixo (os tokens são referências `{% response ... %}`); as senhas
    `senha-boa-123`/`senha-boa-456` são dados de teste e podem ficar.
  - Linkar a coleção: em `fases/fase-06-android/servidor/README.md`, na
    linha "Exemplos prontos em [`requests.http`](requests.http)." (≈128),
    acrescentar "e na coleção do Insomnia [`insomnia.json`](insomnia.json)
    (Insomnia → Import)". No `README.md` da raiz (≈136), citar a coleção ao
    lado do `requests.http`, com link para o arquivo da Fase 6. Não alterar
    a Fase 5 (preservação de fases anteriores).
  - Commit: `chore: ignora bin/ e versiona a coleção do Insomnia`.
  - _Requisitos: nenhum (ajuste)_
  - notas: `bin/` ignorado (nenhum arquivo versionado afetado). Coleção movida com `git mv` para `fases/fase-06-android/servidor/insomnia.json`, workspace renomeado para "Missão Marte — API"; sem token fixo. Desvio mínimo: o JSON original tinha uma quebra de linha crua dentro de uma string (corpo da requisição de derrota, linha 58), o que o tornava JSON inválido; troquei a quebra por um espaço (o corpo é JSON, o espaço é irrelevante) para a importação funcionar. Links acrescentados nos READMEs da Fase 6 e da raiz; Fase 5 intacta. Tarefa sem critério testável; check.sh passou. Pasta `insumos/` removida.

- [x] 2. Preencher as lacunas do README, do relatório e da retrospectiva
  - status: done
  - Remover cada `<!-- preencher -->` tratado abaixo; os que tratam da
    Fase 7 ficam (ver "Fora deste ajuste").
  - **`README.md`, tabela "Equipe" (≈172-176):** coluna github com
    `matheusperestrelo` (Matheus Correia), `Felipepss27` (André Felipe) e
    `JoaoRochaC` (João Gabriel Rocha), como links para
    `https://github.com/<login>`.
  - **`docs/relatorio-tecnico.md`:**
    - Lacuna da seção 4 (≈127), substituir por texto com estes fatos:
      (a) o roteiro manual da **Fase 0** foi executado por Matheus Correia
      com JDK 17, 10 casos, todos OK, registrado em
      [`docs/analise-inicial.md`](analise-inicial.md), seção 6;
      (b) o roteiro manual da **Fase 1** (tutorial, seção 9) não foi
      executado à mão, porque o comportamento é coberto pelos testes
      automáticos da Fase 2; (c) Android: "os testes foram feitos somente
      no emulador, sem celular físico; o jogo demorou a carregar e, nas
      primeiras tentativas, a partida não abriu, sem nenhum erro no log;
      depois carregou e a partida funcionou normalmente." Ajustar a frase
      anterior ("Evidências registradas: o roteiro manual da Fase 1 …, com
      a coluna "Resultado" em branco") para não contradizer (a) e (b).
    - Lacuna das melhorias futuras (≈143): reescrever o parágrafo com
      prioridades, nesta ordem: 1) validar a partida no servidor
      (pontuação legítima); 2) HTTPS e limite de tentativas de login;
      3) toque completo e configuração do servidor no aparelho. As demais
      (tela "Meu histórico", fonte TTF, APK de release, guardas de estado
      na `GameSession`) ficam como "outras".
    - Tabela da seção 7, coluna "Outras contribuições":
      Matheus: "Configuração do repositório, do GitHub Project e das
      milestones (#1); revisão e merge dos PRs; README final, relatório e
      retrospectiva (Sprint 5)."
      André Felipe: "Fase 7 (escudo, #26)".
      João Gabriel Rocha: "Testes manuais do APK no emulador Android
      (Fase 6)".
      Linha "Fase 7": trocar "Um dos três integrantes, a definir" por
      "André Felipe (#26)"; a lacuna da terceira coluna dessa linha fica.
  - **`docs/retrospectiva.md`:**
    - Parágrafo de abertura (linha 3): as seções 2 e 3 deixam de ser
      rascunho; dizer que foram "revisadas pela equipe em 2026-12-01". A
      parte sobre a Fase 7 do parágrafo fica.
    - Seção 1, trocar a lacuna (linha 12) por um detalhe por dificuldade:
      1) Android: "O Matheus, que desenvolveu a Fase 6, não conseguiu
      subir o emulador na máquina dele e não tinha celular Android; os
      testes foram feitos em conjunto com o João, no emulador dele. Lá o
      jogo demorou a carregar e, nas primeiras tentativas, a partida não
      abriu, sem erro no log." 2) Fase 7: "Muitas ideias possíveis e
      pouco prazo; escolhemos o escudo por caber nos pontos de extensão
      da `GameSession`." 3) JPA/H2: "Primeiro contato com entidades,
      repositórios e banco em arquivo; a separação entre entidade e DTO
      exigiu atenção." 4) Camadas: "Cada fase nova (libGDX, rede, Android)
      puxava dependências para dentro do núcleo; o `grep` de imports no
      `check.sh` ajudou a barrar isso."
    - Seções 2 e 3: remover "_(sugestão — revisar)_" dos títulos; manter
      os itens.
    - Seção 3, item do Kanban: trocar a lacuna por "O quadro ficou atrás
      do trabalho real: as issues da Fase 6 continuaram em Backlog depois
      do merge e quase todas estavam sem responsável até 01/12, quando o
      quadro foi acertado."
    - Seção 3, acrescentar dois itens: "**Dar mais tempo e atenção à
      Fase 6**, a mais difícil por depender do Android." e "**Supabase
      como melhoria incremental.** Depois da versão pedida (Spring Boot,
      JPA e H2), integrar o banco e a autenticação do Supabase, por
      praticidade." (deixar claro que viria depois, não no lugar do que o
      enunciado exige).
    - Seção 5, trocar as três lacunas por estes comentários (corrigir só
      ortografia: "projeto", "dividindo", "Gradle", "H2"):
      Matheus Correia: "A parte do projeto em que mais aprendi foi
      coordenar o desenvolvimento geral, dividindo-o em fases e criando
      especificações de acordo com os requisitos. Também aprendi a usar
      ferramentas do ecossistema Java que eu não conhecia, como o Gradle e
      o H2."
      André Felipe: "Aprendi a modelar melhor as telas de um jogo, a
      dividir melhor as responsabilidades de um projeto e a subir e testar
      uma aplicação Java com servidor Spring Boot."
      João Gabriel Rocha: "Aprendi a gerenciar melhor um projeto de forma
      colaborativa, dependendo de outros integrantes para terminar o meu
      trabalho, e a discutir requisitos de um projeto. Também aprendi como
      funcionam os testes de uma função em Java, que antes eu só tinha
      visto na teoria."
  - Conferir no fim: `grep -n "preencher" README.md docs/*.md` só pode
    devolver as lacunas da Fase 7 (relatório, seção 6 e linha "Fase 7" da
    seção 7; retrospectiva, linha da data da Fase 7).
  - Commit: `docs: preenche lacunas do relatorio, retrospectiva e README`.
  - _Requisitos: nenhum (ajuste)_
  - notas: Lacunas preenchidas em `README.md` (tabela Equipe), `docs/relatorio-tecnico.md` (seções 4 e 7, melhorias futuras) e `docs/retrospectiva.md` (abertura, seções 1, 2, 3 e 5), com os textos do usuário. Na seção 4 do relatório, a frase "Evidências registradas" passou a citar o roteiro da Fase 0 em vez do da Fase 1. `grep preencher` só devolve as lacunas da Fase 7 (relatório linhas 149 e 162; retrospectiva linha 39). Sem código nem teste; check.sh passou. Sem commit, por decisão do usuário (commits só no final da spec).

- [x] 3. Acertar o GitHub Project e as issues
  - status: done
  - Sem commit de código: a mudança é no GitHub, via `gh`. Registrar em
    `notas:` o que foi executado e o estado final (o commit da tarefa é
    só a atualização deste `tasks.md`). Se a sessão não tiver permissão
    para escrever no GitHub, listar os comandos em `notas:` para o
    usuário rodar e seguir.
  - Repositório `matheusperestrelo/missao-marte-final` (conferir com
    `gh repo view`), Project nº 12 do usuário `matheusperestrelo`
    ("Missão Marte Final project"), campo Status com as opções Backlog,
    Em Andamento, Em Revisão, Concluído.
  - Responsáveis (`gh issue edit <n> --add-assignee <login>`, inclusive
    nas issues já fechadas):
    - `matheusperestrelo`: #1–#7, #13, #17–#21, #24, #25, #27, #28, #29,
      #43, #44
    - `JoaoRochaC`: #8, #9, #10, #22, #23
    - `Felipepss27`: #14, #15, #16, #26, #35
  - Status no Project e estado das issues:
    - #24 e #25 (Fase 6, entregue no PR #46): Concluído e fechar a issue
      com comentário "Entregue no PR #46 (spec fase6-android-build)".
    - #26 (Fase 7): Em Andamento. Não fechar.
    - #27 e #28 (README final e relatório): Em Revisão. Não fechar: o
      usuário fecha depois do ajuste da Fase 7 e da validação em clone
      limpo.
    - #29 (ensaio e fechamento do Kanban): Em Andamento. Não fechar.
  - Milestones: fechar "Fase 0" a "Fase 6" quando estiverem com 0 issues
    abertas (`gh api -X PATCH repos/<owner>/<repo>/milestones/<n> -f
    state=closed`). "Fase 7" e "Sprint 5" ficam abertas.
  - Projects vazios: listar os projects "untitled" do usuário (nº 3 a 11)
    com o número de itens de cada um. **Pedir confirmação explícita do
    usuário antes de apagar** (`gh project delete` não tem volta) e apagar
    só os que tiverem 0 itens. Nunca apagar o nº 12.
  - Pode exigir o escopo `project` no `gh` (`gh auth refresh -s project`);
    se faltar, avisar o usuário.
  - Commit: `docs: registra acerto do GitHub Project em ajuste-fechamento-entrega`.
  - _Requisitos: nenhum (ajuste)_
  - notas: Executado via `gh` (escopo `project` presente): responsáveis acrescentados nas 30 issues listadas (matheusperestrelo, JoaoRochaC, Felipepss27, inclusive fechadas). Status no Project nº 12: #24 e #25 Concluído; #26 e #29 Em Andamento; #27 e #28 Em Revisão. #24 e #25 já estavam fechadas (não foi preciso fechar); acrescentei o comentário "Entregue no PR #46 (spec fase6-android-build)" em ambas. #26-#29 seguem abertas. Milestones Fase 0 a Fase 6 fechadas (0 issues abertas cada); Fase 7 (1 aberta) e Sprint 5 (3 abertas) ficam abertas. Projects nº 3 a 11 ("untitled"): listados, todos com 0 itens; mantidos por decisão do usuário ("pode manter"), nada apagado (o nº 12, com 30 itens, também intacto). check.sh passou. Sem commit, por decisão do usuário (commits só no final da spec).
