# Fase 5: servidor e ranking global

Issues: #20 (servidor), #21 (testes do servidor e documentação), #22 (porta, adaptador HTTP e JSON do cliente) e #23 (telas online).

Código: [`fases/fase-05-servidor-ranking/`](../fases/fase-05-servidor-ranking/), com o [`servidor/`](../fases/fase-05-servidor-ranking/servidor/README.md) e o [`cliente/`](../fases/fase-05-servidor-ranking/cliente/README.md).

## 1. Visão geral

```mermaid
flowchart LR
    subgraph Cliente["cliente/ (libGDX, Gradle 8.7)"]
        Telas["Telas (gdx/telas)"] --> Controles["Controles sem libGDX<br/>ControleConta · EnvioPartida · ControleRankingGlobal"]
        Controles --> Porta["ServidorDoJogo<br/>(porta, application)"]
        Http["ServidorHttp + JsonServidor<br/>(adaptador, gdx/rede)"] -. implementa .-> Porta
    end
    subgraph Servidor["servidor/ (Spring Boot, Gradle 9.8.2)"]
        Filtro["Spring Security<br/>valida o JWT"] --> Api["Controllers (api)<br/>DTOs em record"]
        Api --> App["Services (application)"]
        App --> Dom["domain<br/>Usuario · Partida · RankingGlobal"]
        App --> Repo[("H2 em arquivo<br/>JPA")]
    end
    Http -- "HTTP + JSON<br/>Authorization: Bearer" --> Filtro
```

Fluxo demonstrável: **cadastro → login → partida → ranking global**. No jogo: Menu `4` (criar conta com `F2`), `1` para jogar, o fim da partida é enviado sozinho, e `Enter` mostra o Top 10 global.

## 2. O servidor

| Rota | Token | O que faz |
|---|---|---|
| `POST /api/usuarios` | não | Cadastra (201 `{id, nome}`; 409 nome repetido, sem diferenciar caixa; 400 inválido) |
| `POST /api/auth/login` | não | Devolve o JWT (200) ou 401 com a mesma mensagem para usuário inexistente e senha errada |
| `POST /api/partidas` | sim | Registra vitória ou derrota do dono do token; devolve `posicaoRanking` (1–10 ou `null`) |
| `GET /api/partidas/minhas` | sim | Histórico do dono, paginado |
| `GET /api/ranking` | sim | Top 10: a melhor vitória de cada jogador; empate por menor duração, depois a mais antiga |
| `GET /api/saude` | não | `{"status":"ok"}` |

Camadas como no jogo: `domain` (entidades, `RankingGlobal` com a regra do ranking), `application` (services, sem HTTP), `api` (controllers, DTOs e erros) e `infrastructure` (JWT). Tudo é protegido por padrão; só cadastro, login, saúde e `/error` ficam liberados. A tabela completa, as variáveis de ambiente e o `requests.http` estão no [README do servidor](../fases/fase-05-servidor-ranking/servidor/README.md).

## 3. Decisões

**Dois builds independentes.** O servidor usa Spring Boot 4, que exige Gradle 9.8.2; o cliente continua no 8.7 das fases anteriores. Mais importante: o servidor não depende do código do jogo nem do libGDX. Quando precisa de algo do jogo (o enum de dificuldade), duplica. O contrato entre os dois é só a API (rotas e JSON). Assim cada lado compila, testa e evolui sozinho, e uma mudança no jogo não quebra o servidor.

**DTO em vez de entidade.** Os controllers recebem e devolvem `record`s (`CadastroRequest`, `PartidaRegistradaResponse`...), nunca as entidades JPA. Assim a resposta tem exatamente os campos combinados: o hash da senha nunca vaza por acidente, e mudar a tabela não muda a API. Os DTOs de login e cadastro ainda sobrescrevem o `toString` para não imprimir a senha.

**Hash de senha com BCrypt.** A senha nunca é guardada; só o hash BCrypt (custo 10). O BCrypt tem sal aleatório (a mesma senha gera hashes diferentes) e é lento de propósito, o que encarece ataques de força bruta. O limite de 72 bytes da senha vem do próprio BCrypt, que ignora o resto. No login, um usuário inexistente também passa por um hash falso, para a resposta e o tempo serem parecidos com os de uma senha errada (não dá para descobrir quais nomes existem).

**JWT e API sem estado.** O login devolve um JWT HS256 com `sub` = id do usuário, válido por 2 horas, assinado com o segredo de `MISSAOMARTE_JWT_SEGREDO` (que nunca vai para o repositório). Não há sessão nem cookie: cada requisição prova quem é pelo cabeçalho `Authorization: Bearer`. Por isso o CSRF pode ficar desligado: esse ataque depende de o navegador anexar sozinho um cookie, e aqui o token é colocado à mão. O usuário da partida vem do token, nunca do corpo.

**`ddl-auto=update` não serve para produção.** Ele altera o esquema do banco sozinho a cada início, sem histórico, sem revisão e sem volta: renomear um campo pode virar "apagar a coluna e criar outra", perdendo dados. Serve para estudo. Em produção usaríamos migrações versionadas (Flyway ou Liquibase) e `ddl-auto=validate`.

**Erros em `ProblemDetail`.** Todo erro sai no formato RFC 9457 (`application/problem+json`), com `detail` e, na validação, a lista `erros` (`{campo, mensagem}`). O cliente mostra esse `detail` ao jogador.

## 4. A integração com o cliente

### 4.1 Porta e adaptador

As telas não sabem que existe HTTP. Elas falam com a interface `ServidorDoJogo` (cadastrar, entrar, enviar partida, carregar ranking), que fica em `application/servidor` junto com os tipos de apoio, todos sem libGDX:

| Tipo | Papel |
|---|---|
| `Callback<T>` | Recebe o resultado depois (a chamada volta na hora) |
| `Resposta<T>` | Valor **ou** mensagem de erro pronta, com a marca `naoAutorizado` para o 401 |
| `Sessao` | Nome e token, só em memória; o `toString` mostra `token=***` |
| `PartidaConcluida` | O que é enviado; abortar não vira partida concluída |
| `PartidaRegistrada` | O id e a posição no Top 10 (ou vazio) |

O adaptador `ServidorHttp` (em `gdx/rede`) implementa a porta com `Gdx.net.sendHttpRequest`. Isso é o padrão **Ports and Adapters** (arquitetura hexagonal) e a inversão de dependência do SOLID: a regra depende da interface, e só o launcher conhece a classe concreta. Nos testes, um `ServidorFalso` toma o lugar do HTTP.

### 4.2 Rede sem travar a tela

O `sendHttpRequest` do libGDX não bloqueia: ele volta na hora, e a resposta chega depois, numa thread de rede. Ler o resultado logo depois da chamada não funciona, e mexer na tela pela thread de rede quebra o libGDX. Por isso o adaptador lê o corpo na thread de rede e entrega **todo** resultado (sucesso, erro, falha de conexão ou cancelamento) com `Gdx.app.postRunnable`, que roda o callback na thread da interface, no próximo quadro. Cada requisição tem tempo limite de 10 s, `Content-Type: application/json` e, nas rotas protegidas, `Authorization: Bearer`.

As telas mostram sempre um estado: **carregando**, **pronto** ou **erro** (nunca uma tela em branco). A navegação depois de uma resposta (por exemplo, voltar ao Menu depois de entrar) acontece no quadro seguinte, não dentro do callback.

### 4.3 JSON sem concatenação

`JsonServidor` monta os corpos com o `JsonWriter` do libGDX e lê as respostas com o `JsonReader`. Nunca concatena texto: uma senha como `a"b\c` vira `"a\"b\\c"` no JSON, escapada pelo próprio escritor. Concatenar (`"{\"senha\":\"" + senha + "\"}"`) quebraria o JSON ou permitiria injetar campos.

### 4.4 Mensagens de erro

O jogador vê o `detail` do `ProblemDetail` (por exemplo "Nome ou senha inválidos.") ou, se o corpo não for um ProblemDetail legível, um texto padrão pelo código: 400 "Dados inválidos.", 409 "Esse nome já está em uso.", 5xx "O servidor encontrou um erro...". O corpo bruto (HTML de um proxy, por exemplo) nunca aparece na tela. Sem resposta nenhuma: "Não foi possível conectar ao servidor." (ou "não respondeu a tempo").

### 4.5 Modos e telas

| | Convidado | Logado |
|---|---|---|
| Menu | 1 Jogar, 2 Ranking local, 3 Limpar local, 4 Entrar/criar conta, 5 Sair | 1 Jogar, 2 Ranking global, 3 Sair da conta, 4 Sair |
| Nova partida | Digita o nome | Usa o nome da conta |
| Fim | Vitória no ranking local | Vitória **e** derrota enviadas; `Enter` ignorado durante o envio; falhou → motivo e `R` tenta de novo |
| Ranking | Local, síncrono | Global, assíncrono |

- **Entrar / criar conta:** senha mascarada, `Tab`/setas trocam o campo, `F2` alterna o modo, `Enter` confirma, `Esc` volta. Criar a conta faz o cadastro e, em seguida, o login (o cadastro não devolve token). Se o cadastro der certo e o login falhar, aparece "Conta criada. Não foi possível entrar agora", e a tela volta ao modo Entrar com o nome preenchido.
- **401 = sessão expirada:** fora do login, qualquer 401 descarta a sessão e o jogador volta a convidado.
- **Servidor desligado não derruba o jogo:** aparece a mensagem e o convidado continua jogando.
- **Top 10:** depois de uma vitória logada, a caixa final e a tela de ranking mostram a `posicaoRanking` devolvida pelo envio, sem pedir o ranking de novo só para isso.

A lógica de cada tela fica numa classe sem libGDX e testada (`FormularioConta`, `ControleConta`, `EnvioPartida`, `ControleRankingGlobal`, `ControleMenu`, `TextosRankingGlobal`). As telas só repassam teclas e desenham.

## 5. Testes

| Lado | Como | Resultado (2026-11-29, JDK 17) |
|---|---|---|
| Servidor | MockMvc + H2 em memória + propriedades de teste: cadastro (BCrypt, sal, 409 com outra caixa, 400, 72 bytes), login (mesmo 401 nos dois erros), proteção (sem token, inválido e **expirado** = 401), partidas (usuário do corpo ignorado, faixas, histórico só do dono, paginação), ranking (desempates, limite 10, sem dados sensíveis) e `/api/saude` sem token | `./gradlew test`: **107 testes, 0 falhas** |
| Cliente | JUnit sem janela, OpenGL ou rede: JSON (escape de `a"b\c`, negativos, token, ranking, lista vazia, `posicaoRanking` nula), mensagens de erro por código, formulário de conta, controles com servidor falso (login, criar conta, envio, R, 401, servidor desligado), menus dos dois modos e formatação de data | `./gradlew clean build`: **299 testes, 0 falhas** (inclui os da Fase 4) |

Ponta a ponta, com o servidor rodando: cadastro (201), login (token), envio de vitória (201, `posicaoRanking: 1`), envio de derrota com pontuação negativa (201, `posicaoRanking: null`) e ranking (200 com a linha), usando os mesmos formatos de JSON que o cliente envia.

## 6. Limitações

1. **O servidor não executa a lógica do jogo** e não consegue provar que a pontuação enviada é legítima: quem tem um token pode mandar a pontuação que quiser. As validações só barram valores absurdos (faixas numéricas, enums, campos obrigatórios). Resolver de verdade exigiria rodar a partida no servidor ou enviar os movimentos para ele reproduzir.
2. **Login sem limite de tentativas:** dá para testar muitas senhas seguidas. Em produção, limitaríamos as tentativas por nome e por IP.
3. **Sem publicação em nuvem:** o servidor roda localmente (`127.0.0.1`, ou a rede local com `SERVER_ADDRESS=0.0.0.0`). Publicar exigiria HTTPS (hoje o token trafega em HTTP puro), segredo e banco gerenciados e migrações; fica para o caso de o professor exigir.
4. **A sessão não sobrevive ao fechar o jogo:** é de propósito (o token não é gravado em disco), mas obriga a entrar de novo a cada abertura.
5. **Sem tela de histórico no cliente:** o servidor tem `GET /api/partidas/minhas`, testado, mas o time cortou a tela "Meu histórico" do escopo do cliente.
6. **O ranking global é recalculado a cada consulta**, em memória; serve para o porte do projeto, não para muitos jogadores.
