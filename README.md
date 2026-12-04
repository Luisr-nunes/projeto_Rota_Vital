<h1 align="center">Rota Vital</h1>

<p align="center">
  <b>Gestão e distribuição de hemocomponentes na rede de sangue</b>
</p>

<p align="center">
  <a href="README.en.md">Read in English</a>
</p>

<p align="center">
  <img src="https://img.shields.io/github/actions/workflow/status/Luisr-nunes/projeto_Rota_Vital/ci.yml?branch=main&style=for-the-badge&logo=github&label=CI%2FCD" alt="CI/CD"/>
  <img src="https://img.shields.io/badge/Java-Spring%20Boot-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot"/>
  <img src="https://img.shields.io/badge/HTML-CSS-E34F26?style=for-the-badge&logo=html5&logoColor=white" alt="HTML/CSS"/>
  <img src="https://img.shields.io/badge/License-MIT-blue?style=for-the-badge" alt="License"/>
  <img src="https://img.shields.io/badge/Status-Em%20Desenvolvimento-yellow?style=for-the-badge" alt="Status"/>
</p>

<p align="center">
  <b>Acesse o sistema online:</b> <a href="https://rota-vital-jnmx.onrender.com"><b>rota-vital-jnmx.onrender.com</b></a>
  · <a href="https://rota-vital-jnmx.onrender.com/login.html">Entrar</a>
  · <a href="https://rota-vital-jnmx.onrender.com/actuator/health">Status</a>
  <br><sub>Hospedado no plano gratuito do Render: o primeiro acesso depois de um tempo parado pode levar cerca de 1 minuto para acordar.</sub>
</p>

<p align="center">
  <a href="#sobre-o-projeto">Sobre</a> •
  <a href="#problema">Problema</a> •
  <a href="#solução">Solução</a> •
  <a href="#tecnologias-utilizadas">Tecnologias</a> •
  <a href="#como-rodar-localmente">Como rodar localmente</a> •
  <a href="#arquitetura--ddd-em-código-trabalho-u2--parte-3">Arquitetura (DDD)</a> •
  <a href="#entregas">Entregas</a> •
  <a href="#integrantes">Integrantes</a>
</p>

---

## Sobre o Projeto

O **Rota Vital** é o Projeto Integrador do 3º semestre do curso de **Análise e Desenvolvimento de Sistemas** da **CESAR School (2026.2)**. Trata-se de uma aplicação web em **Java/Spring Boot** que apoia a rede de sangue na **gestão e distribuição de hemocomponentes**.

O sistema é inspirado no fluxo da **Hemorrede/SUS** (centros de coleta e doação → hemocentro de processamento e controle → estoque → hospitais) e utiliza exclusivamente **dados sintéticos**.

### Disciplinas envolvidas

| Disciplina | Contribuição no Projeto |
|---|---|
| **Programação Orientada a Objetos (POO)** | Núcleo da aplicação web em Java/Spring Boot |
| **Algoritmos e Estruturas de Dados (AED)** | Roteirização (Dijkstra e vizinho mais próximo), compatibilidade ABO/Rh, FEFO, índice por hash |
| **Estatística e Probabilidade (EST)** | Indicadores, painéis e análise probabilística |
| **Infraestrutura de Software (SO)** | CI/CD, deploy em nuvem, concorrência (threads) |
| **Infraestrutura de Comunicação (RSD)** | Arquitetura de rede, telemetria, monitoramento |
| **Projeto 3** | Gestão de processo, integração e apresentação final |

---

## Problema

A rede de sangue precisa garantir o **componente certo** (compatível e dentro da validade), **no lugar certo**, **no tempo certo** e **na temperatura certa**. Falhas nesse processo geram:

- Desabastecimento de hemocomponentes
- Descarte por vencimento de validade
- Risco direto ao paciente

**Falta uma plataforma que integre estoque, compatibilidade, roteirização e monitoramento da cadeia fria.**

---

## Solução

O **Rota Vital** é uma aplicação web que:

- **Gerencia o estoque** de hemocomponentes por tipo e componente sanguíneo
- **Recebe requisições** dos hospitais
- **Aloca bolsas compatíveis** (ABO/Rh) priorizando a validade (**FEFO** — *First Expired, First Out*)
- **Calcula rotas de distribuição** respeitando a cadeia fria e as janelas de tempo (Dijkstra)
- **Monitora temperatura e rede** em painéis de indicadores

---

## Tecnologias Utilizadas

| Tecnologia | Uso |
|---|---|
| **Java** | Linguagem principal |
| **Spring Boot** | Framework web (Controllers, Services, Repositories) |
| **HTML / CSS / JavaScript** | Interface web estática (`index.html`, `login.html`, `hemocentro/*.html`, `gestor/*.html`, `operacao.html` e `indicadores.html`) consumindo a API REST |
| **PostgreSQL / H2** | PostgreSQL no Docker e em produção (Supabase); H2 em memória no desenvolvimento local e nos testes rápidos |
| **Cucumber + Testcontainers** | Testes de aceitação em Gherkin e integração com PostgreSQL real |
| [**Jira**](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2) | Gestão e controle de atividades do projeto — [quadro do projeto](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2) |
| **GitHub** | Versionamento de código e Issue/Bug Tracker |
| **Figma** | Prototipação Lo-Fi |
| **YouTube** | Screencasts das entregas |

> **Observação:** O uso de Lombok ou qualquer outro mecanismo de geração de código boilerplate **NÃO é permitido**.

---

## Como rodar localmente

### Pré-requisitos
- **Java 17+** (JDK 17 ou superior)
- **Maven 3.8+** (ou através de extensão na sua IDE — VS Code, IntelliJ IDEA ou Eclipse)
- **Git**

### Passo a Passo de Execução

1. **Clone o repositório:**
   ```bash
   git clone https://github.com/Luisr-nunes/projeto_Rota_Vital.git
   ```

2. **Acesse o diretório do backend:**
   ```bash
   cd projeto_Rota_Vital/rotavital
   ```

3. **Execute a aplicação:**
   * **Via Maven:**
     ```bash
     mvn spring-boot:run
     ```
   * **Ou gerando o pacote JAR e executando:**
     ```bash
     mvn clean package -DskipTests
     java -jar target/hemorede-0.0.1-SNAPSHOT.jar
     ```

### Acessos e Endpoints Principais
* **Home (nova interface):** `http://localhost:8080`
* **Login:** `http://localhost:8080/login.html`
* **Painel do hemocentro:** `http://localhost:8080/hemocentro/painel.html`
* **Painel gerencial (gestor):** `http://localhost:8080/gestor/painel.html`
* **Página operacional anterior (HU04 e HU05):** `http://localhost:8080/operacao.html`
* **Painel Web de Indicadores:** `http://localhost:8080/indicadores.html`
* **Health Check (Spring Boot Actuator):** `http://localhost:8080/actuator/health`
* **Console H2 (Banco em Memória):** `http://localhost:8080/h2-console`
  * **JDBC URL:** `jdbc:h2:mem:hemorede`
  * **Usuário:** `sa`
  * **Senha:** *(vazia)*

### Como rodar com Docker

Sobe a API e o PostgreSQL juntos, sem instalar Java, Maven nem banco na máquina.

**Pré-requisito:** Docker com Compose v2 (`docker compose version`).

```bash
cp .env.example .env          # 1. cria o arquivo de variáveis (o .env não vai para o Git)
# edite o .env e troque POSTGRES_PASSWORD
docker compose up -d --build  # 2. constrói a imagem (roda os testes) e sobe os dois serviços
docker compose ps             # 3. db e api devem ficar "healthy"
curl http://localhost:8080/actuator/health   # {"status":"UP"}
docker compose logs -f api   # acompanha os logs da aplicação
```

Para parar: `docker compose down` (os dados continuam no volume `pgdata`). Para apagar também os dados: `docker compose down -v`.

Com a API no ar, abra `http://localhost:8080`. Veja [Como acessar a interface](#como-acessar-a-interface).

**Se algo der errado:**

| Sintoma | Causa provável | Como resolver |
|---|---|---|
| `Bind for 0.0.0.0:8080 failed: port is already allocated` | Outro container ou programa já usa a porta (por exemplo, uma cópia antiga do projeto) | `docker ps` para achar quem está na 8080 e `docker stop <nome>`; ou suba em outra porta com `API_PORT=8081 docker compose up` |
| Aparece a página antiga ou 404 em `/login.html` | O container que responde é de outra versão, ou a branch local é outra | Confira `git branch --show-current`, pare containers antigos e rode `docker compose up --build` |
| A API reinicia com `Unable to determine Dialect without JDBC metadata` | A API não conseguiu conectar ao banco, quase sempre por um `.env` antigo ou incompleto | `cp .env.example .env`, depois `docker compose down -v` e `docker compose up` |
| A tela muda pouco depois de atualizar o código | Cache do navegador | Recarregue com `Ctrl+Shift+R` |

### Como acessar a interface

Especificação e testes: [SDD](doc/SDD.md) · [TDD](doc/TDD.md) · [Regras de negócio](doc/regras-de-negocio.md) · [Big O dos fluxos](doc/big-o.md).

As telas de acesso e da jornada do hemocentro ficam em `rotavital/src/main/resources/static/` e são servidas pela própria API.

- **Perfis:** o sistema tem 3 perfis, com autenticação real no backend (JWT). Cada perfil só acessa a própria área da API.
  - **Doador:** cria a própria conta em `/criar-conta.html` (tipo sanguíneo, sexo, nascimento, peso) e vê se pode doar, quando pode doar de novo e o histórico.
  - **Hospital:** a conta é criada pelo hemocentro em **Contas**. Solicita bolsas, vê só as próprias requisições, acompanha a entrega no mapa e confirma o recebimento.
  - **Hemocentro:** controla tudo (estoque, doações, alocação FEFO, despacho, rastreamento, indicadores, rede e contas).
- **Contas de demonstração:** com a variável `DEMO_SENHA` definida, a primeira subida cria `hemocentro@rotavital.dev`, `hospital.norte@rotavital.dev` e `doador@rotavital.dev`, todas com essa senha. Rodando localmente sem `DEMO_SENHA`, a senha é gerada e aparece no log da aplicação. Em produção sem `DEMO_SENHA`, nenhuma conta demo é criada.
- **Fluxo completo:** hospital solicita → hemocentro aloca por FEFO e despacha → hospital e hemocentro acompanham o veículo no mapa (com botão para abrir a rota no Google Maps) → hospital confirma o recebimento.
- **Dados:** são os dados sintéticos carregados na primeira subida (`HEMOREDE_SEED_ENABLED=true`).

| Tela | Endereço |
|---|---|
| Home pública (Quem somos · Contato) | `/` |
| Login · Criar conta · Recuperar senha | `/login.html` · `/criar-conta.html` · `/recuperar-senha.html` |
| Painel do hemocentro | `/hemocentro/painel.html` |
| Consulta de estoque (HU02) | `/hemocentro/estoque.html` |
| Fila de requisições | `/hemocentro/requisicoes.html` |
| Alocação por FEFO (HU04) | `/hemocentro/requisicao.html?id=<id>` |
| Despacho e acompanhamento da entrega | `/hemocentro/requisicao.html?id=<id>` · `/rastreamento.html?id=<id>` |
| Contas de acesso (hospitais e equipe) | `/hemocentro/usuarios.html` |
| Painel do hospital (solicitar e acompanhar) | `/hospital/painel.html` |
| Painel do doador | `/doador/painel.html` |
| Painel gerencial (HU07) | `/gestor/painel.html` |
| Risco de desabastecimento e descarte | `/gestor/indicadores.html` |
| Painel de rede | `/gestor/rede.html` |

| Variável (`.env`) | Para quê | Padrão |
|---|---|---|
| `POSTGRES_PASSWORD` | Senha do banco. **Obrigatória**: sem ela o Compose se recusa a subir | — |
| `POSTGRES_DB` / `POSTGRES_USER` | Nome do banco e do usuário | `rotavital` |
| `API_PORT` | Porta da API no seu computador | `8080` |
| `HEMOREDE_SEED_ENABLED` | Carga de dados sintéticos na primeira subida | `true` |
| `JWT_SECRET` | Assina os tokens de login (mínimo de 32 caracteres; gere com `openssl rand -base64 48`). **Obrigatória** no perfil `prod` | — (sem padrão) |
| `DEMO_SENHA` | Senha das 3 contas de demonstração | vazia (sem contas demo em produção) |
| `RASTREAMENTO_FATOR_TEMPO` | Acelera o veículo no mapa na demonstração (1 = tempo real) | `1` |

**Decisões deste setup** (a tabela completa está em [Decisões](#decisões)):

- **Dockerfile multi-stage:** o primeiro estágio (Maven + JDK 17) compila e roda os testes; a imagem final leva só a JRE e o `.jar`, e a aplicação roda sem ser root.
- **`depends_on` com `condition: service_healthy`:** a API só inicia depois que o Postgres responde ao `pg_isready`, evitando erro de conexão na subida.
- **Volume nomeado `pgdata`:** os dados sobrevivem a `docker compose down`.
- **Banco sem `ports`:** o Postgres só é acessível pela rede interna do Compose; só a API é exposta.
- **Segredos fora do código:** a senha vem do `.env` (ignorado pelo Git) e o `.env.example` mostra quais variáveis existem. Em produção elas ficam nas variáveis de ambiente do Render.
- **Dois perfis de banco:** rodando localmente sem Docker a aplicação usa H2 em memória; no Docker e em produção usa o perfil `prod`, com PostgreSQL.
- **Dados de demonstração fictícios:** a carga sintética não contém informações pessoais reais.

---

## Arquitetura — DDD em código (Trabalho U2 · Parte 3)

O código segue o planejamento da Parte 2 ([`docs/arquitetura/`](docs/arquitetura/)): um pacote por **bounded context** ([Seção A.2](docs/arquitetura/secao-a-ddd.md)) e, dentro de cada um, as **três camadas** ([Seção C](docs/arquitetura/secao-c-tres-camadas.md)). Continua um monolito modular, com um deploy só ([ADR 0003](docs/arquitetura/adr/0003-decomposicao-modular-parte2.md)).

### Contextos e camadas

```
com.hemorede
├── compartilhado/dominio   kernel compartilhado: TipoSanguineo, HemoComponente, TipoRefrigeracao
├── captacao                doadores e doações
├── estoque  (core)         bolsas, validade, compatibilidade e reserva FEFO  ← agregado Estoque
├── requisicao              pedidos dos hospitais, aprovação e entrega
├── expedicao (core)        rotas, veículos, motoristas e rastreamento
├── telemetria              leituras de temperatura dos veículos (fila em memória)
├── indicadores             painéis de gestão, estatística e previsão (só leitura)
└── identidade              login, perfis e JWT (subdomínio genérico)

cada contexto
├── apresentacao            controllers REST e DTOs só de HTTP
├── negocio
│   ├── aplicacao           casos de uso (orquestram, abrem a transação) e seus comandos/resultados
│   └── dominio             entidades, objetos de valor, regras e interfaces dos repositórios
└── dados                   implementação dos repositórios (JPA) e adaptadores (simulador)
```

| Contexto | Onde está o modelo | Fala com os outros por |
|---|---|---|
| **Estoque** (core) | Agregado [`Estoque`](rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/Estoque.java) (raiz), [`Bolsa`](rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/Bolsa.java), objetos de valor [`Validade`](rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/Validade.java), [`Quantidade`](rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/Quantidade.java), [`PedidoDeReserva`](rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/PedidoDeReserva.java) e [`BolsaColetada`](rotavital/src/main/java/com/hemorede/estoque/negocio/dominio/BolsaColetada.java). Java puro; a JPA fica em `estoque/dados` ([ADR 0004](docs/arquitetura/adr/0004-anotacoes-jpa-camada-dados.md)). | Casos de uso públicos em `estoque/negocio/aplicacao`: `ReservaEstoque`, `MovimentacaoBolsas`, `RegistrarBolsa`, `BolsasDoDoador` e o resumo `BolsaResumo` |
| Requisição | `Requisicao`, `ItemRequisicao`, `Hospital`, `RegraTransicaoRequisicao` | Reserva e movimenta bolsas só pelo Estoque público; guarda apenas os **ids** das bolsas |
| Expedição (core) | `Rota`, `Veiculo`, `Motorista`, `GrafoRotas` (Dijkstra), `RegraRefrigeracao` | Despacha as bolsas por `MovimentacaoBolsas` |
| Captação | `Doador`, `RegraElegibilidadeDoador` | Entrega a bolsa coletada por `RegistrarBolsa`; consulta e corrige por `BolsasDoDoador` |
| Telemetria | Fila e agregador em `negocio/aplicacao`; simulador em `dados` (anticorrupção) | — |
| Indicadores | `Estatistica`, `RegistroHistoricoRequisicao` | Lê os outros contextos (conformista, A.4) |
| Identidade | `Usuario`, `Perfil` | — |

Fora dos contextos ficam só o bootstrap (`HemoredeApplication`, `config/DataInitializer`), o tratamento de erros (`exception`, com o `GlobalExceptionHandler`), a segurança HTTP (`seguranca`) e as estruturas da disciplina de AED (`algoritmos`, `estruturas`).

### Agregado Estoque: a raiz é o único ponto de alteração

O `Estoque` é a raiz e protege as invariantes da [Seção B](docs/arquitetura/secao-b-agregado-estoque.md): I1 bolsa vencida nunca é reservada, I2 só bolsa compatível ABO/Rh, I3 FEFO, I4 tudo ou nada e I5 só bolsa `DISPONIVEL` é reservada. Toda mudança numa bolsa passa por um método da raiz: `registrar`, `reservar`, `despachar`, `confirmarEntrega`, `expurgarVencidas` e `corrigirTipoDoDoador`. Os métodos que mudam a `Bolsa` não são públicos, então nenhum caso de uso consegue alterá-la por fora; quem garante isso é o compilador. Os objetos de valor `Validade`, `Quantidade` e `PedidoDeReserva` são `record` imutáveis e validam os dados no construtor; a `BolsaColetada` também é imutável, e as datas dela são conferidas pelo `Estoque.registrar` (RN-03).

Ciclo de TDD visível no histórico (vermelho → verde → refatoração): os commits `test(estoque): a raiz Estoque despacha, confirma a entrega e corrige o tipo (vermelho)`, `feat(estoque): ... (verde)` e `refactor(estoque): só a raiz Estoque altera uma Bolsa`.

### Como a regra de dependência é garantida

[`ArquiteturaContextosTest`](rotavital/src/test/java/com/hemorede/arquitetura/ArquiteturaContextosTest.java) lê os imports de todos os contextos a cada `mvn test` (e, portanto, a cada push na esteira). Ele falha quando:

- o domínio importa Spring, ou outra camada do próprio contexto (no Estoque, também JPA);
- a dependência sobe de camada (aplicação → apresentação, apresentação → dados);
- alguém fora do Estoque usa o domínio ou as tabelas do Estoque, em vez dos casos de uso públicos;
- aparece uma dependência nova entre contextos que não passa por `negocio.aplicacao`.

Também rodam [`ArquiteturaEstoqueTest`](rotavital/src/test/java/com/hemorede/estoque/ArquiteturaEstoqueTest.java) (camadas do Estoque) e [`ControllerSemRepositorioTest`](rotavital/src/test/java/com/hemorede/arquitetura/ControllerSemRepositorioTest.java). Este último confere por reflexão, nas classes compiladas, que nenhum controller recebe repositório e que nenhuma classe de `negocio.dominio` usa Spring, web (Servlet, JAX-RS, Jackson) ou JPA/Hibernate em anotações, campos, assinaturas ou herança. Assim, ele também pega um nome qualificado escrito sem import. JPA e Jackson só são tolerados nos contextos da dívida do ADR 0002 (Captação, Requisição, Expedição e Identidade).

### Diferenças em relação ao plano da Parte 2 (C.3)

| Plano | No código | Por quê |
|---|---|---|
| Entidades sem `@Entity` em todos os contextos | Só o **Estoque** separou domínio e JPA. Captação, Requisição, Expedição e Identidade ainda têm as anotações JPA nas entidades do domínio (sem Spring). | A C.3 previa migrar o Estoque primeiro; os demais seguem o [ADR 0002](docs/arquitetura/adr/0002-mapeamento-jpa-nas-entidades.md) até serem migrados. O teste impede que o Estoque volte atrás. |
| Nenhuma dependência direta entre contextos | O Estoque está isolado. Continuam diretas: Expedição ↔ Requisição (`Rota` e `Requisicao` ligadas por JPA), Telemetria → veículos da Expedição, Identidade → Doador/Hospital, e Indicadores lendo Requisição e Estoque. | Desfazer o vínculo JPA entre Rota e Requisição pede o evento `RequisicaoAprovada` (A.4) e mudança de esquema. A lista está no teste, com o motivo de cada item, e qualquer dependência nova quebra o build. |
| `Hospital` sem contexto próprio | `Hospital` fica na Requisição (hospital solicitante); o Estoque guarda só o `hospital_id`. | Cada contexto guarda só o que precisa (A.2). |
| `BolsaColetada` na Captação | Fica no domínio do Estoque; a Captação manda dados simples para `RegistrarBolsa`. | A invariante de entrada (RN-03) é do agregado Estoque. |
| Identidade não aparecia na árvore | Virou o pacote `identidade`, com as mesmas camadas. | Subdomínio genérico (A.1); antes estava espalhado nos pacotes técnicos. |
| Pacote `aed` | Mantidos `algoritmos` e `estruturas`. | Os relatórios de AED já citam esses caminhos. |
| DTOs na apresentação | DTOs que são entrada ou saída de um caso de uso ficam em `negocio/aplicacao`; os só de HTTP ficam na apresentação. | Assim a aplicação não depende da apresentação (C.2). |

O esquema do banco não mudou: a requisição continua usando a tabela `item_requisicao_bolsa`, e as colunas `doador_id` e `hospital_id` são as mesmas, agora lidas como número.

### Como rodar os testes

```bash
cd rotavital
mvn test     # unitários do domínio, arquitetura, integração com H2 e BDD (Cucumber)
mvn verify   # + testes *IT com PostgreSQL real (Testcontainers; precisa de Docker)
```

- Domínio sem Spring nem banco: `src/test/java/com/hemorede/estoque/negocio/dominio` (`EstoqueTest`, `BolsaTest`, `MatrizCompatibilidadeTest`, `RegraFEFOTest`, `RegraValidadeBolsaTest`).
- Cenário Gherkin direto no agregado: [`features-dominio/reservar_estoque.feature`](rotavital/src/test/resources/features-dominio/reservar_estoque.feature), executado por `EstoqueDominioBddTest`.
- Cenários de aceitação pela API: `src/test/resources/features`, executados por `AceitacaoBddTest`.

---

### Evidências da Parte 3

Prints em [`doc/evidencias/parte3/`](doc/evidencias/parte3/), de 01/12/2026, depois do merge do PR #125 (commit `6f5b6da`).

| Item | Evidência | Arquivo |
|---|---|---|
| C | Esteira: CI no PR, CI na `main` e fumaça em produção, todos verdes e em sequência | [`00-actions-resumo.png`](doc/evidencias/parte3/00-actions-resumo.png) |
| C | CI na `main` no commit do merge (`mvn verify`: unitários, H2, Cucumber e PostgreSQL) | [`02-ci-main-verde.png`](doc/evidencias/parte3/02-ci-main-verde.png) |
| D | Teste de fumaça: versão nova no ar, health `UP`, login 200 e API 401 sem login | [`03-fumaca-verde.png`](doc/evidencias/parte3/03-fumaca-verde.png) |
| D | `/actuator/info` em produção com `versao` igual ao commit do merge | [`04-actuator-info.png`](doc/evidencias/parte3/04-actuator-info.png) |
| B | Fluxo em produção: requisição aprovada com bolsa reservada por FEFO | [`07-requisicao-aprovada.png`](doc/evidencias/parte3/07-requisicao-aprovada.png) |
| B | Fluxo em produção: entrega confirmada, bolsas UTILIZADA | [`08-entrega-confirmada.png`](doc/evidencias/parte3/08-entrega-confirmada.png) |
| B | Fluxo em produção: doação registrada gera bolsa no estoque | [`09-doacao-registrada.png`](doc/evidencias/parte3/09-doacao-registrada.png) |

### Uso de IA (Parte 3)

Política PO-CESAR-021, categoria **Condicionado**: a IA pode ser usada desde que o squad revise, teste e assuma cada mudança. Só código e dados sintéticos do Rota Vital passaram pela ferramenta.

| Ferramenta | Finalidade | Como foi validado |
|---|---|---|
| Claude (Anthropic) | Reorganizar o código em contextos e camadas (passo 1), isolar o Estoque atrás dos casos de uso públicos e escrever o `ArquiteturaContextosTest` | `mvn clean verify` completo (unitários, H2, Cucumber e PostgreSQL via Testcontainers) na máquina do squad em 01/12, antes do push. O build local revelou 3 problemas, todos corrigidos antes do push: o `EstruturasU1Test` ainda usava a API antiga da `Bolsa`, dois testes de telemetria estavam fora do pacote das classes e um `@MethodSource` apontava para o pacote antigo. Revisão do diff no PR por quem não fez a mudança. |
| Claude (Anthropic) | Ciclo de TDD do agregado (raiz `Estoque` como único ponto de alteração) | Testes escritos antes do código, em commit separado (vermelho), depois implementação (verde) e refatoração; suíte completa verde. |
| Claude (Anthropic) | Teste de fumaça pós-deploy (`fumaca.yml`) e versão em `/actuator/info` | `VersaoNoArIntegrationTest` no `mvn test`; execução real do workflow depois do merge na `main` (print em `doc/evidencias/`). |
| Claude (Anthropic) | Rascunho desta seção e do roteiro da apresentação | Conferidos com o código e o histórico de commits pelo squad. |

Registro detalhado: [`docs/arquitetura/uso-de-ia.md`](docs/arquitetura/uso-de-ia.md).

Roteiro da apresentação de 01/12: [`doc/apresentacao/roteiro-parte3-ddd.md`](doc/apresentacao/roteiro-parte3-ddd.md).

---

## Desafio de Infra — Container, TDD e Deploy

Entrega da disciplina de Infraestrutura de Software (Unidade 2). As seções abaixo seguem o enunciado do desafio.

Subir do zero com Docker (API + PostgreSQL): veja [Como rodar com Docker](#como-rodar-com-docker). O banco fica só na rede interna do Compose ([`compose.yaml`](compose.yaml)).

### Testes

```bash
cd rotavital
mvn clean test      # rápido: unitários, integração com H2 e BDD. Não precisa de Docker
mvn clean verify    # tudo isso + testes *IT com PostgreSQL real (Testcontainers). Precisa de Docker rodando
```

| Nível | O que cobre | Onde |
|---|---|---|
| Unitário | Estruturas de AED (FEFO, índice de estoque, grafo/Dijkstra), intervalo entre doações, indicadores e telemetria | `src/test/java/.../algoritmos`, `estruturas`, `service` |
| Integração (Spring Boot + banco H2) | Endpoints de doação, requisição, estoque, rotas, indicadores e o fluxo de alocação gravando no banco | `src/test/java/.../controller`, `RequisicaoFluxoIntegrationTest` |
| Integração com PostgreSQL real (Testcontainers) | Fluxo de requisição e alocação (ABO/Rh, FEFO, validade, rollback) conferido com SQL direto no Postgres, API de aprovação (200 e 422) e carga de dados sintéticos | `src/test/java/.../integration` (`*IT`, rodam com `mvn verify`) |
| Aceitação (BDD em Gherkin) | HU08 (alocação compatível + FEFO + rota, 6 cenários) e HU06 (confirmação de entrega, escrita antes do código) | `src/test/resources/features`, runner `AceitacaoBddTest` |

- Os testes `*IT` sobem um container `postgres:16-alpine` (a mesma imagem do `compose.yaml`) e o compartilham entre as classes. Rodam pelo Maven Failsafe, por isso só entram no `mvn verify`.

- Story map, histórias da Release 1 quebradas em tarefas, regras testadas primeiro e o que ficou sem teste: [`doc/desafio-infra/story-map.md`](doc/desafio-infra/story-map.md).
- Detalhes dos cenários BDD: [`doc/testes-bdd.md`](doc/testes-bdd.md).
- Histórico red → green: commits `test:` antes do `feat:` correspondente (convenção adotada a partir da sprint 12e13).

### Pipeline e deploy

```text
pull request ──> GitHub Actions: mvn verify (unitários + H2 + BDD + PostgreSQL/Testcontainers) ──> vermelho marca o PR como falho
merge na main ─> GitHub Actions: mvn verify ──> verde
              └> Render: docker build (roda mvn verify -DskipITs) ──> teste falhou: deploy falha e a versão anterior fica no ar
                                                                  └> passou: nova versão no ar
```

- **Ferramenta:** GitHub Actions (`.github/workflows/ci.yml`), rodando em `push` e `pull_request`.
- **Gate no PR:** o check `build-and-test` roda `mvn -B verify` em todo pull request para a `main`, incluindo os testes com PostgreSQL real (Testcontainers, PI2-191). Demonstrado no PR #36: run #58 vermelho (erro proposital no intervalo de doação), run #59 verde depois da correção.
- **Gate no deploy:** o `rotavital/Dockerfile` roda `mvn -B verify -DskipITs` no build. Se um teste falhar, o Render não gera a imagem e a versão anterior continua no ar. Os `*IT` ficam de fora ali porque não há Docker dentro de um `docker build`; eles só barram o deploy se o Render esperar o CI (veja o próximo item).
- **Deploy:** Render com Auto-Deploy a cada commit na `main` (run #60 → deploy `b14e58c` live em 20/10).
- **URL no ar:** https://rota-vital-jnmx.onrender.com
- **Gates ligados em 20/10:** a `main` é protegida (merge só por pull request, com o check `build-and-test` verde e a branch atualizada); o Render publica só depois do CI verde (Auto-Deploy "After CI Checks Pass"), o que inclui os testes `*IT` com PostgreSQL, e só troca o tráfego quando `/actuator/health` responde 200.
- **Evidências** (execução vermelha, execução verde, rollback): [`doc/evidencias/`](doc/evidencias/README.md).
- **Teste de fumaça depois do deploy (Parte 3):** o workflow [`fumaca.yml`](.github/workflows/fumaca.yml) roda quando a CI termina verde na `main`. Ele espera o Render colocar no ar o commit do merge (lido em `/actuator/info`, que mostra o `RENDER_GIT_COMMIT`) e confere que `/actuator/health` responde `UP`, que `/login.html` carrega e que a API sem login responde 401. Se a versão nova não subir em ~25 minutos ou alguma checagem falhar, o job fica vermelho. Também dá para rodar à mão em Actions → Fumaça em produção → Run workflow.
- **Rollback:** Render → Events → Rollback, ou `git revert <hash>` + push. Passo a passo em [`doc/pipeline-deploy.md`](doc/pipeline-deploy.md).

### Decisões

| Decisão | Escolha | Alternativas | Por quê |
|---|---|---|---|
| Imagem base | `maven:3.9-eclipse-temurin-17` no build e `eclipse-temurin:17-jre` no runtime | `openjdk:17`, `amazoncorretto:17` | Multi-stage: o primeiro estágio compila e roda os testes (`mvn verify`); a imagem final leva só a JRE e o `.jar`, roda com usuário sem privilégios e fica menor e com menos pacotes vulneráveis. |
| Dados | PostgreSQL (Supabase em produção, container no Compose) com volume nomeado | MySQL, MongoDB; bind mount | Modelo relacional (bolsa, doador, requisição, rota); o volume nomeado mantém os dados após `docker compose down`. |
| Banco nos testes | H2 em memória nos testes rápidos (`mvn test`) e PostgreSQL real via Testcontainers nos `*IT` (`mvn verify`) | Só H2; Postgres instalado na máquina ou no runner | O H2 dá feedback em segundos, mas não é o banco de produção: o Postgres de verdade pega diferença de schema, enum e transação. O Testcontainers sobe o mesmo `postgres:16-alpine` do Compose, sem instalar nada. O custo é precisar de Docker para o `verify`. |
| Testes | Compatibilidade ABO/Rh e FEFO primeiro | Começar pelas telas ou pelo CRUD | Um erro de compatibilidade põe um paciente em risco; um erro de validade aumenta o descarte. |
| Fluxo de branch | GitHub Flow: branch curta por tarefa, pull request e `main` protegida | Git Flow, GitLab Flow | Grupo pequeno, uma versão no ar e deploy a cada merge; Git Flow teria branches demais para o tamanho do projeto. |
| CI/CD e deploy | GitHub Actions + Render | GitLab CI, Jenkins; Railway, Fly.io | O código já está no GitHub; o Render tem plano gratuito com deploy por Dockerfile, e o `mvn verify` no build impede publicar versão com teste falhando. |
| Segredos | Senha do banco nas variáveis de ambiente do Render e nos GitHub Secrets; `.env.example` no repositório e `.env` no `.gitignore` | Arquivo de configuração versionado | Nenhuma credencial no histórico do Git; quem clona sabe quais variáveis precisa. |

### Uso de IA

A equipe usou o **Claude (Anthropic)** como assistente. A IA rascunha; a equipe revisa, testa e assina cada entrega.

| Para quê | Prompt principal (resumo) | Como foi revisado |
|---|---|---|
| Planejamento das sprints e do Jira | "Faça o levantamento do que os professores pediram e distribua as tarefas de forma igual entre os 7 membros, com commits diários." | O Gerente de Projetos ajustou a distribuição e os prazos com o grupo. |
| Screencasts da Entrega 03 | "Grave o screencast do sistema e do código das HU01 e HU03, com legenda." | Vídeos assistidos e aprovados antes de publicar no YouTube. |
| Documentação do desafio | "Monte o story map da Release 1 e as seções Testes, Pipeline e deploy, Decisões e Uso de IA do README a partir do que existe no repositório." | Conferido com o código, os testes e o pipeline reais; itens pendentes marcados como pendentes. |
| Testes e código | Pedidos pontuais de testes e correções (por exemplo, mensagens de validação por campo). | Todo código passou pela suíte (`mvn test`) antes do commit. |

---

## Desafio de Observabilidade — Actuator, Prometheus e Grafana

Entrega da disciplina de Infraestrutura de Comunicação. Detalhes de código em
[`doc/observabilidade.md`](doc/observabilidade.md), decisões de arquitetura no
[ADR 0005](docs/arquitetura/adr/0005-observabilidade-stack.md) e o ambiente completo em
[`observabilidade/`](observabilidade/README.md).

### Arquitetura

A aplicação expõe métricas (Actuator/Micrometer), logs (push pro Loki) e traces (OTLP pro Tempo).
Um `docker-compose.yml` dedicado em `observabilidade/` sobe a aplicação de novo — separada do
deploy de produção no Render, que continua só com `/actuator/health` exposto — junto com
Prometheus, Grafana, Loki, Tempo, Node Exporter e cAdvisor, numa VM só para a janela de correção.

### Como rodar

```bash
cd observabilidade
cp .env.example .env   # edite as senhas
docker compose up -d --build
```

Passo a passo completo (setup da VM, portas, dashboards) em
[`observabilidade/README.md`](observabilidade/README.md).

### Acesso remoto

Grafana exposto por **Cloudflare Tunnel** (a capacidade gratuita de VM na nuvem esgotou no
momento desta entrega — ver [ADR 0005](docs/arquitetura/adr/0005-observabilidade-stack.md)), com
usuário **Viewer** para o professor. URL e credenciais informadas só pelo PDF da entrega ou pela
atividade do Google Classroom — nunca no repositório.

### Métricas de negócio

| Métrica | Tipo | O que mede |
|---|---|---|
| `hemorede_requisicoes_criadas_total` | Counter | Requisições hospitalares registradas |
| `hemorede_requisicoes_alocacao_seconds` | Timer | Tempo de reserva das bolsas compatíveis de uma requisição |
| `hemorede_estoque_bolsas_disponiveis` | Gauge | Bolsas disponíveis em estoque, na rede toda |

### Decisões

| Decisão | Escolha | Alternativas | Por quê |
|---|---|---|---|
| Coleta de métricas | Prometheus + Grafana | VictoriaMetrics, InfluxDB, Mimir, Thanos, Graphite, Zabbix | Já era a escolha existente (`micrometer-registry-prometheus`); nenhuma alternativa resolve algo que falte aqui. |
| Traces | Micrometer Tracing + bridge OTel, via OTLP para o Tempo | Spring Cloud Sleuth | Sleuth está descontinuado; Micrometer Tracing é o sucessor oficial e já vem gerenciado pelo BOM do Spring Boot. |
| Logs | Push direto da aplicação pro Loki (Loki4j/Logback) | Promtail + socket do Docker | Evita mais um contêiner com acesso ao socket do Docker; funciona igual local ou na VM. |
| Ambiente de observabilidade | Máquina própria da equipe, separada do Render | VM dedicada (Oracle Cloud Always Free), rodar contra o Render de produção | VM era a escolha original, mas a capacidade gratuita esgotou na região disponível. Rodar contra produção arriscaria o deploy real por uma entrega de curso. |
| Acesso remoto | Cloudflare Tunnel | Porta liberada em VM, ngrok | Sem VM disponível (ver acima), o túnel expõe o Grafana sem precisar de nuvem nem abrir porta no roteador. |

Detalhamento completo das alternativas consideradas: [ADR 0005](docs/arquitetura/adr/0005-observabilidade-stack.md).

---

## Entregas

### Entrega 01

**Data de entrega:** 31/08/2026

#### Artefatos

- [x] **Histórias de Usuário** — Mínimo de 7 histórias bem definidas (formato BDD, arquivo `.md` no GitHub)
  - [Link para as Histórias](doc/historias_de_usuario.md)
- [x] **Protótipo Lo-Fi (Figma)** — Mínimo de 5 histórias prototipadas
  - [Link para o Figma](https://www.figma.com/site/snA4pKexELM7gW9JGih8iu/rota-vital-lofi?t=bL7QBDZxJXV2m1Pe-6)
- [x] **Screencast do Protótipo** — Vídeo no YouTube explicando o protótipo Figma (com áudio ou legenda)
  - [Assistir no YouTube](https://www.youtube.com/watch?v=-Tl4rPthJ5Q) <!-- inserir link do YouTube -->

---

### Entrega 02

**Data de entrega:** 21/09/2026

#### Histórias Implementadas

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 1 — HU04: Alocar bolsas compatíveis por FEFO                        │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Profissional do hemocentro                                            │
│ QUERO: Alocar bolsas de sangue compatíveis a uma requisição hospitalar,     │
│           priorizando estritamente as de validade mais próxima              │
│ PARA QUE: Seja possível atender aos hospitais com segurança e reduzir o     │
│              descarte de hemocomponentes por vencimento                     │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • Apenas bolsas compatíveis (matriz ABO/Rh) e dentro da validade são       │
│    alocadas.                                                                │
│  • Ordenação FEFO (First Expired, First Out) via Min-Heap (FilaFEFO).       │
│  • A bolsa alocada passa para o status RESERVADA.                           │
│  • Caso o estoque não supra a quantidade total solicitada, a transação      │
│    é revertida (rollback) e a requisição permanece com status PENDENTE.     │
│ Módulos: RequisicaoController, RequisicaoService, AlocacaoService,          │
│             FilaFEFO, IndiceEstoque, BolsaRepository.                       │
└─────────────────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 2 — HU05: Planejar rota de entrega de menor custo                   │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Operador de logística da Hemorrede                                    │
│ QUERO: Calcular a rota de menor custo (tempo/distância) do Hemocentro       │
│           até o hospital solicitante                                        │
│ PARA QUE: A entrega de hemocomponentes seja rápida, eficiente e             │
│              respeite a cadeia de temperatura de transporte                 │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • Roteirização parte obrigatoriamente do Hemocentro (N0) para o hospital.  │
│  • Menor caminho computado pelo algoritmo de Dijkstra manual sobre a        │
│    malha viária sintética de 6 nós (N0 a N5).                               │
│  • Retorno com nós visitados, distância total (km) e tempo estimado (min).  │
│  • Se o hospital não possuir nó alcançável no grafo, retorna HTTP 422       │
│    (RotaIndisponivelException).                                             │
│ Módulos: RotaController (POST /api/rotas/calcular), RoteirizacaoService,    │
│             GrafoRotas, DadosSinteticos.                                    │
└─────────────────────────────────────────────────────────────────────────────┘
```

#### Artefatos

- [x] Ao menos **2 histórias implementadas** (Spring Boot rodando com **HU04** e **HU05**)
- [x] **Ambiente de versionamento atuante** (commits frequentes de código semanais na branch principal `main`)
- [x] **Issue/Bug Tracker atualizado (GitHub Issues)**
  - *Histórico de Issues Fechadas:*
    
    ![GitHub Issues Fechadas](doc/img/github_issues_closed.png)

  - *Issues Abertas / Backlog das Sprints:*
    
    ![GitHub Issues Abertas](doc/img/github_issues_open.png)

- [x] **Screencast do sistema** — Vídeo no YouTube demonstrando as histórias implementadas
  - [Assistir no YouTube](https://youtu.be/GGAWzfbqRF8)
- [x] **Screencast do código** — Vídeo no YouTube explicando o código Spring Boot (legenda embutida via CC)
  - [Assistir no YouTube](https://youtu.be/SCN13gswS3U)

---

### Entrega U1

**Fechamento integrado da Unidade 1 — Sprint 08e09 (21/09 a 02/10/2026)**

#### Links de evidência

| Item | Link |
|------|------|
| Screencast do sistema (U1) | Pendente — PI2-131 (depende do deploy no Render) |
| Screencast do código | [Assistir no YouTube](https://youtu.be/SCN13gswS3U) |
| URL de produção (Render) | [rota-vital-jnmx.onrender.com](https://rota-vital-jnmx.onrender.com) ([health](https://rota-vital-jnmx.onrender.com/actuator/health)) |
| Board Jira | [csprj-adsr-3p-e5.atlassian.net/browse/PI2](https://csprj-adsr-3p-e5.atlassian.net/browse/PI2) |
| Histórias de usuário | [doc/historias_de_usuario.md](doc/historias_de_usuario.md) |
| Protótipo Lo-Fi (Figma) | [Abrir no Figma](https://www.figma.com/site/snA4pKexELM7gW9JGih8iu/rota-vital-lofi?t=bL7QBDZxJXV2m1Pe-6) |
| Screencast do protótipo | [Assistir no YouTube](https://www.youtube.com/watch?v=-Tl4rPthJ5Q) |

#### Evidências por disciplina

| Disciplina | Evidência |
|------------|-----------|
| **POO** | Controllers REST em [`rotavital/src/main/java/com/hemorede/controller`](rotavital/src/main/java/com/hemorede/controller) e testes de integração em [`rotavital/src/test/java/com/hemorede`](rotavital/src/test/java/com/hemorede) (HU01 doação, HU03 requisição, HU05 rota, indicadores) |
| **AED** | **Entrega U1:** estruturas em C com malloc/free em [`aed/u1/c`](aed/u1/c), reimplementação Java em [`com.hemorede.estruturas`](rotavital/src/main/java/com/hemorede/estruturas) e [tradução comentada C → Java](doc/aed-u1/Relatorio_AED_U1_Rota_Vital.pdf). Material de apoio: [complexidade Big-O](doc/aed-complexidade.md) e [escopo do grafo](doc/escopo-grafo.md) |
| **EST** | [Relatório de análise descritiva](doc/relatorio-analise-descritiva-u1.md) e [indicadores estatísticos](doc/indicadores-estatisticos.md) |
| **SO** | [Relatório histórico com threads](rotavital/doc/entrega-so-concorrencia.md), [pipeline CI/CD](.github/workflows/ci.yml) e [documentação do pipeline e do deploy](doc/pipeline-deploy.md) |
| **RSD** | [Topologia de rede](doc/topologia.md) (com URL de produção e canal de telemetria), [contratos de API](doc/contratos-api.md) e [canal de telemetria](doc/telemetria.md) — endpoint `GET /api/telemetria/temperatura` |

---

### Entrega 03

**Data de entrega:** 19/10/2026

#### Histórias Implementadas

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 1 — HU01: Registrar doação e cadastrar bolsa no estoque             │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Atendente do hemocentro                                               │
│ QUERO: Registrar uma doação e cadastrar a bolsa coletada                    │
│ PARA QUE: A bolsa fique disponível no estoque para atender os hospitais     │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • O doador informado deve existir e estar ativo (inativo → HTTP 422).      │
│  • Intervalo mínimo de 60 dias entre doações do mesmo doador (HTTP 422).    │
│  • Doação e bolsa são salvas na mesma transação (@Transactional).           │
│  • A bolsa entra no estoque com status DISPONIVEL.                          │
│  • Coleta não pode estar no futuro e a validade deve ser futura (HTTP 400). │
│ Módulos: DoacaoController (POST /api/doacoes), DoacaoService,               │
│             DoacaoRequest, Bolsa (Builder), DoadorController, index.html.   │
└─────────────────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 2 — HU03: Registrar requisição hospitalar                           │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Profissional de um hospital                                           │
│ QUERO: Solicitar hemocomponentes informando tipo, quantidade e prioridade   │
│ PARA QUE: O hemocentro possa atender à necessidade do hospital              │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • A requisição deve estar vinculada a um hospital existente (HTTP 404).    │
│  • A quantidade deve ser maior que zero (HTTP 400 com a mensagem do campo). │
│  • A requisição é salva com status PENDENTE e recebe um identificador.      │
│  • Status e data da solicitação são definidos pelo servidor.                │
│ Módulos: RequisicaoController (POST /api/requisicoes),                      │
│             RequisicaoService, RequisicaoRequest, ItemRequisicaoRequest,    │
│             GlobalExceptionHandler, index.html.                             │
└─────────────────────────────────────────────────────────────────────────────┘
```

#### Artefatos

- [x] Mais **2 histórias implementadas** (**HU01** e **HU03**, lendo e gravando no banco)
- [x] Commits frequentes de código (mínimo semanais) direto na `main`
- [x] **Issue/Bug Tracker atualizado (GitHub Issues)**
  - *Print do Bug Tracker:*

    ![GitHub Issues — Entrega 03](doc/img/github_issues_entrega03.png)

- [x] **Screencast do sistema** — HU01 e HU03 rodando, com legenda embutida
  - [Assistir no YouTube](https://www.youtube.com/watch?v=YsbCOH_n_zY)
- [x] **Screencast do código** — Explicação do código de HU01 e HU03, com legenda embutida
  - [Assistir no YouTube](https://www.youtube.com/watch?v=5QhViFcMsw4)

---

### Entrega 04

**Data de entrega:** 09/11/2026

#### Histórias Implementadas

As três histórias desta entrega fecham o fluxo da bolsa: o hemocentro consulta o estoque (HU02), reserva as bolsas compatíveis que vencem primeiro e calcula a rota (HU08) e o hospital confirma o recebimento (HU06). Todas leem e gravam no PostgreSQL. O painel gerencial (HU07) acompanha essa operação com indicadores calculados a partir dos mesmos dados.

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 1 — HU02: Consultar estoque                                         │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Profissional do hemocentro                                            │
│ QUERO: Consultar o estoque por tipo sanguíneo, hemocomponente e validade    │
│ PARA QUE: Saber quais bolsas estão disponíveis para atendimento             │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • Só aparecem bolsas DISPONIVEL e dentro da validade.                      │
│  • Resultado ordenado pela validade mais próxima (FilaFEFO).                │
│  • Filtro sem resultado: HTTP 200, lista vazia e mensagem na tela.          │
│  • Filtro opcional venceEmDias: só as que vencem em até N dias.             │
│  • Tipo, componente ou venceEmDias inválido: HTTP 400.                      │
│  • A tela mostra o resumo por tipo e marca as bolsas que vencem em breve.   │
│ Módulos: EstoqueController (GET /api/v1/estoques/bolsas),                   │
│             EstoqueService, IndiceEstoque, FilaFEFO,                        │
│             hemocentro/estoque.html.                                        │
└─────────────────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 2 — HU08: Alocar bolsa compatível (ABO/Rh) por FEFO                 │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Profissional do hemocentro                                            │
│ QUERO: Reservar bolsas compatíveis que vencem primeiro e calcular a rota    │
│ PARA QUE: Atender o hospital no tempo certo e com menor descarte            │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • Só reserva bolsas compatíveis com o receptor (matriz ABO/Rh 8x8).        │
│  • Entre as compatíveis, reserva a que vence primeiro, mesmo de outro tipo. │
│  • Bolsas vencidas são ignoradas.                                           │
│  • Sem bolsa compatível ou sem rota até o hospital: HTTP 422.               │
│  • Quantidade insuficiente: HTTP 409; nada é reservado (tudo ou nada).      │
│  • Sucesso: requisição ALOCADA, bolsas RESERVADA, rota e custo (Dijkstra).  │
│ Módulos: AlocacaoController (POST /api/v1/requisicoes/{id}/alocacao),       │
│             AlocacaoService, MatrizCompatibilidade, RoteirizacaoService,    │
│             GrafoRotas, alocar_bolsa.feature (6 cenários BDD).              │
└─────────────────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 3 — HU06: Confirmar entrega ao hospital                             │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Profissional responsável pela entrega                                 │
│ QUERO: Confirmar que as bolsas reservadas chegaram ao hospital              │
│ PARA QUE: Concluir a requisição e tirar as bolsas do estoque                │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • Só confirma requisição já alocada (ALOCADA, APROVADA ou EM_ROTA).        │
│  • Requisição pendente ou já entregue: HTTP 409, nada é alterado.           │
│  • Requisição inexistente: HTTP 404.                                        │
│  • Sucesso: requisição ENTREGUE e bolsas UTILIZADA, na mesma transação.     │
│  • Botão Confirmar entrega na lista de requisições aprovadas.               │
│ Módulos: RequisicaoController (PATCH /api/v1/requisicoes/{id}/entrega),     │
│             RequisicaoService, confirmar_entrega.feature,                   │
│             hemocentro/requisicoes.html.                                    │
└─────────────────────────────────────────────────────────────────────────────┘
```

```
┌─────────────────────────────────────────────────────────────────────────────┐
│ POST-IT 4 — HU07: Visualizar painel gerencial                               │
├─────────────────────────────────────────────────────────────────────────────┤
│ COMO: Gestor da rede simulada                                               │
│ QUERO: Ver indicadores de estoque, requisições e entregas                   │
│ PARA QUE: Acompanhar a operação e decidir com base nos dados                │
├─────────────────────────────────────────────────────────────────────────────┤
│ CRITÉRIOS DE ACEITE & REGRAS DE NEGÓCIO:                                    │
│  • Indicadores calculados a partir dos dados armazenados no banco.          │
│  • Estoque por tipo sanguíneo, requisições pendentes e entregas.            │
│  • Estatística descritiva: média, mediana, mínimo, máximo e desvio.         │
│  • Aviso visível de que os dados são sintéticos.                            │
│  • Sem registros: estado vazio, sem valores fictícios.                      │
│  • Análises da U2 no mesmo painel: risco e taxa de descarte.                │
│ Módulos: IndicadoresController (GET /api/indicadores),                      │
│             IndicadoresService, gestor/painel.html, js/gestor.js.           │
└─────────────────────────────────────────────────────────────────────────────┘
```

Histórias completas com cenários BDD em [`doc/historias_de_usuario.md`](doc/historias_de_usuario.md). Testes de aceitação em Gherkin: [`alocar_bolsa.feature`](rotavital/src/test/resources/features/alocar_bolsa.feature) (HU08) e [`confirmar_entrega.feature`](rotavital/src/test/resources/features/confirmar_entrega.feature) (HU06).

#### Artefatos

- [x] Mais **3 histórias implementadas** (**HU02**, **HU08** e **HU06**, lendo e gravando no banco), além do painel gerencial (**HU07**)
- [x] Commits frequentes (mínimo semanais)
- [x] **Issue/Bug Tracker atualizado (GitHub Issues)**
  - *Print do Bug Tracker:*

    ![GitHub Issues — Entrega 04](doc/img/github_issues_entrega04.png)

- [x] **Screencast do sistema** — HU02, HU08 e HU06 rodando, mais o painel gerencial (HU07), com legenda embutida ([roteiro](doc/apresentacao/roteiro-demo.md))
  - [Assistir no YouTube](https://www.youtube.com/watch?v=aqQ9OXByu1w)
- [x] **Screencast do código** — Explicação do código de HU02, HU08 e HU06, com legenda ou áudio
  - [Assistir no YouTube](https://youtu.be/elh8MVJKxs4)

---

### Entrega U2

**Fechamento integrado da Unidade 2 — Sprints W10e11 a W16e18 (05/10 a 04/12/2026)**

Versão final: tag [`v2.0`](https://github.com/Luisr-nunes/projeto_Rota_Vital/releases/tag/v2.0) na `main`, publicada em [rota-vital-jnmx.onrender.com](https://rota-vital-jnmx.onrender.com) ([status](https://rota-vital-jnmx.onrender.com/actuator/health)), com CI e teste de fumaça em produção verdes ([print](doc/evidencias/parte3/00-actions-resumo.png)).

**Screencast final da U2:** [Assistir no YouTube](https://www.youtube.com/watch?v=LQljTnBC3_Q)

#### Evidências por disciplina

| Disciplina | Evidência |
|------------|-----------|
| **POO** | Entregas [03](#entrega-03) (HU01 e HU03) e [04](#entrega-04) (HU02, HU06 e HU08) com screencasts; [screencast final do sistema em produção](https://www.youtube.com/watch?v=LQljTnBC3_Q) (PI2-206); [histórias de usuário](doc/historias_de_usuario.md) e [testes BDD](doc/testes-bdd.md); bugs do GitHub fechados antes da `v2.0` (PI2-207) |
| **AED** | [Relatório U2](doc/aed-u2-relatorio.md) com Big-O da matriz ABO/Rh, do matching, da fila FEFO e do Dijkstra e medição empírica com 1k, 10k e 100k bolsas ([gráfico](doc/graficos/aed-u2/benchmark_aed.png), [dados](doc/evidencias/aed-u2/)) (PI2-193); [cenários de compatibilidade e incompatibilidade em Gherkin](rotavital/src/test/resources/features/compatibilidade_sanguinea.feature) e [roteiro da demo de alocação compatível](doc/apresentacao/roteiro-demo-compatibilidade.md) (PI2-194); **AV2 do P.I.** em [`aed/u2/`](aed/u2/README.md): [versão em C](aed/u2/c) (PI2-247), versão equivalente em Java (PI2-248), [tradução comentada C ↔ Java](doc/aed-y3-traducao-c-java.md) (PI2-249), [Big-O com medição](doc/aed-y4-complexidade.md) (PI2-250) e [atendimento integrado](rotavital/src/main/java/com/hemorede/algoritmos/AtendimentoPedidos.java) (hash + matriz ABO/Rh + FEFO + vizinho mais próximo sobre o grafo da aplicação, em Java e [C](aed/u2/c/atendimento.c)) com [complexidade dos quatro algoritmos](doc/aed-av2-complexidade.md) |
| **SO** | [Arquitetura em três cenários (baixo, moderado e alto) com diagramas, portas e orçamento](doc/so-u2-arquitetura-cenarios.md) (PI2-190), [agregador sincronizado e teste de condição de corrida](doc/so-u2-sincronizacao.md), teste de carga concorrente nos 3 cenários (PI2-192) e [pipeline com deploy contínuo](doc/pipeline-deploy.md); **Trabalho U2** de Infraestrutura de Software: [Parte 2 — planejamento DDD](docs/arquitetura/) (seções A a E, ADRs e [PDF](docs/arquitetura/InfraSoftware_U2_Parte2_Entrega-final.pdf)) e [Parte 3 — Rota Vital refatorado com DDD e publicado](#arquitetura--ddd-em-código-trabalho-u2--parte-3) ([evidências](#evidências-da-parte-3)) |
| **RSD** | [Benchmarking final nos três cenários contra o Render, com latência, vazão, perda e jitter interpretados](doc/rsd-benchmarking.md) (PI2-199) e [painel de rede integrado à telemetria real](rotavital/src/main/resources/static/gestor/rede.html): leituras/s, atraso e leituras perdidas em `GET /api/v1/metricas/rede` (PI2-198, [print](doc/evidencias/painel-rede-telemetria.png)); [plano de implantação e migração](doc/rsd-plano-implantacao.md) do Render Free + Supabase Free para o cenário moderado, com portas, protocolos, riscos e rollback (PI2-200) |
| **EST** | [Relatório final de achados](doc/est-u2-relatorio.md) com probabilidade de desabastecimento, taxa de descarte, previsão simples e estoque-alvo por tipo, calculados sobre a base de produção (PI2-196); [método probabilístico](doc/est-u2-probabilidade.md); painel consolidado com os dados finais de produção (PI2-211) |
| **Gestão** | [Jira do projeto](https://csprj-adsr-3p-e5.atlassian.net/jira/software/projects/PI2/boards/2); [dossiê de evidências de gestão](doc/evidencias-gestao.md) com velocity e burndown de todas as sprints (PI2-220); [retrospectiva final e avaliação de colaboração](doc/retrospectiva-final.md) (PI2-219); resumos das sprints [W12e13](doc/resumo-sprint-W12e13.md), [W14e15](doc/resumo-sprint-W14e15.md) e [W16e18](doc/resumo-sprint-W16e18.md) |

---

### Apresentação Final

**Data:** 09/11 a 13/11/2026 (dia da aula)

Resumo de até **8 minutos** abordando:

| Tópico | Descrição |
|---|---|
| **O Problema** | O que o produto busca resolver |
| **A Solução** | Características, público-alvo, histórias implementadas, diferencial |
| **Fluxo de Trabalho** | Planejamento, requisitos, desenvolvimento, gerência de configuração, testes |
| **Ferramentas** | Ferramentas utilizadas (incluindo links) |
| **Lições Aprendidas** | O que aprendemos com o processo |
| **Demonstração** | Demonstração rápida do produto funcionando |

> **Todos os membros do grupo devem estar presentes na apresentação.**

#### Material da apresentação

- [x] **Roteiro com tempo e fala de cada integrante** — [`doc/apresentacao/roteiro-apresentacao-final.md`](doc/apresentacao/roteiro-apresentacao-final.md)
- [x] **Slides** (19 slides, com notas de quem fala em cada um) — [PDF](doc/apresentacao/slides-apresentacao-final.pdf) · [PowerPoint](doc/apresentacao/slides-apresentacao-final.pptx)
- [x] **Vídeo de demonstração** (HU03 → HU02 → HU08 → HU05 → HU06) — [roteiro](doc/apresentacao/roteiro-demo.md) · [Assistir no YouTube](https://www.youtube.com/watch?v=aqQ9OXByu1w)
- [x] **Checklist do ensaio** com tempo por fala, itens do dia e plano B — [`doc/apresentacao/checklist-ensaio.md`](doc/apresentacao/checklist-ensaio.md)
- [x] **Resumo da sprint W14e15** com entregas e burndown — [`doc/resumo-sprint-W14e15.md`](doc/resumo-sprint-W14e15.md)

---

## Integrantes

| Função | Matrícula | Responsável | E-mail |
|---|---|---|---|
| Tech Lead | 2025200261 | Lucas Henrique Gomes Medeiros | lhgm@cesar.school |
| Gerente de Projetos | 2025200183 | Luis Felipe Farias Nunes | lffn@cesar.school |
| Desenvolvedor Backend | 2025200142 | João Pedro Cavalcanti Souza | jpcs2@cesar.school |
| Desenvolvedor Backend | 2025200197 | Luis Lucena Wanderley G. | llwg@cesar.school |
| Desenvolvedor Backend | 2025200043 | Matheus Rodrigues Larré | mrl2@cesar.school |
| Engenheira de Dados | 2025200311 | Micaella Maria Barbosa Cabral | mmbc2@cesar.school |
| Desenvolvedor Frontend | 2025200139 | Mariana Xavier Bezerra | mxb@cesar.school |

---

## Histórico de Membros

| Nome | E-mail | Data de Entrada | Data de Saída | Observação |
|---|---|---|---|---|
| — | — | — | — | *Nenhuma alteração até o momento.* |

---

## Referências

- [A crash course on writing a better README](https://hackernoon.com/a-crash-course-on-writing-a-better-readme-d796d1f6b352)
- [Make a README](https://www.makeareadme.com/)
- [Hall of Fame — Sourcerer](https://github.com/sourcerer-io/hall-of-fame)

---

<p align="center">
  <b>CESAR School — ADS 2026.2 — 3º Semestre</b><br/>
  Projeto Integrador — Rota Vital
</p>

