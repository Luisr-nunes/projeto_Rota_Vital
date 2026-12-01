# Roteiro — Trabalho U2 · Parte 3 (DDD em código) · 01/12

Até 10 minutos de demonstração ao vivo e 5 de perguntas. **Qualquer integrante pode ser chamado para explicar qualquer parte do código**, então todo o squad deve ensaiar os quatro blocos.

## Antes de começar (5 minutos antes)

- [ ] Terminal aberto em `rotavital/`, na `main` atualizada, com `mvn -q test-compile` já rodado (para os testes subirem rápido).
- [ ] IDE com estes arquivos abertos em abas: `estoque/negocio/dominio/Estoque.java`, `estoque/negocio/dominio/Bolsa.java`, `estoque/negocio/aplicacao/ReservarBolsas.java`, `requisicao/negocio/aplicacao/RequisicaoService.java`, `arquitetura/ArquiteturaContextosTest.java`.
- [ ] Navegador com três abas: o sistema em produção, já acordado (o plano gratuito do Render leva ~1 min no primeiro acesso); `https://rota-vital-jnmx.onrender.com/actuator/info`; a aba Actions do GitHub.
- [ ] Login do hemocentro testado (`hemocentro@rotavital.dev`), com pelo menos uma requisição PENDENTE e bolsas compatíveis no estoque.

## 1. Estrutura do código (2 min)

**Mostrar:** a árvore de pacotes.

```bash
find src/main/java/com/hemorede -maxdepth 3 -type d | sort
```

**Falar:**
- Um pacote por bounded context da Parte 2: Captação, Estoque, Requisição, Expedição, Telemetria, Indicadores e Identidade, mais o kernel `compartilhado` (TipoSanguineo, HemoComponente, TipoRefrigeracao).
- Dentro de cada um, as três camadas: `apresentacao` (controllers), `negocio/aplicacao` (casos de uso), `negocio/dominio` (regras, Java puro) e `dados` (JPA).
- **O agregado está em `estoque/negocio/dominio/Estoque.java`.** Abrir o arquivo e mostrar `reservar`, com os comentários I1 a I5.
- Abrir `Bolsa.java` e mostrar que os métodos `reservar`, `despachar` e `utilizar` **não são públicos**: só a raiz `Estoque` consegue mudar uma bolsa, e é o compilador que garante.
- Nenhum outro contexto toca nas tabelas do Estoque: a Requisição guarda só os **ids** das bolsas e pede a reserva por `ReservaEstoque`.

## 2. Testes rodando (2 min)

```bash
mvn -q test -Dtest='EstoqueTest,BolsaTest,ArquiteturaContextosTest,EstoqueDominioBddTest'
```

**Falar enquanto roda:**
- `EstoqueTest` e `BolsaTest`: testes do agregado e dos objetos de valor **sem Spring e sem banco**, um por invariante.
- `EstoqueDominioBddTest`: o cenário Gherkin da Parte 2 (`features-dominio/reservar_estoque.feature`) rodando direto contra o agregado, com Cucumber.
- `ArquiteturaContextosTest`: quebra o build se alguém importar o domínio ou as tabelas de outro contexto, ou se uma camada depender da de cima.
- Mostrar o ciclo de TDD no histórico:

```bash
git log --oneline | grep -E "vermelho|verde|só a raiz"
```

## 3. Fluxo de ponta a ponta (3 min)

**No sistema em produção, logado como hemocentro:**
1. Abrir uma requisição PENDENTE e **aprovar**. As bolsas reservadas aparecem por FEFO: a compatível que vence primeiro sai.
2. **Despachar** a requisição: as bolsas passam para EM_TRANSITO.
3. **Confirmar a entrega**: a requisição vira ENTREGUE e as bolsas, UTILIZADA.

**Mostrar o caminho no código (aprovar):**
`RequisicaoController` (apresentação) → `RequisicaoService.aprovar` (aplicação da Requisição) → `ReservaEstoque.reservar` (caso de uso público do Estoque) → `ReservarBolsas` → **`Estoque.reservar`** (raiz do agregado, onde ficam as regras) → `BolsaRepository` (interface do domínio) → `BolsaRepositoryJpa` (dados).

Na entrega e no despacho, o caminho é o mesmo, com `MovimentacaoBolsas` → `Estoque.confirmarEntrega` / `Estoque.despachar`.

## 4. Esteira e teste de fumaça (3 min)

**Na aba Actions:**
1. O run do **CI/CD - Rota Vital** no merge: `mvn verify` com unitários, Cucumber e PostgreSQL real (Testcontainers). Teste vermelho deixa o PR vermelho, e a `main` protegida não aceita o merge.
2. O Render publica só depois da CI verde e roda os testes de novo no `docker build`.
3. O run do **Fumaça em produção**: espera o commit do merge aparecer no ar e confere health `UP`, a página de login e a API protegida (401).

**No navegador:** abrir `/actuator/info` e mostrar que `app.versao` é o mesmo hash do último commit da `main`.

---

## Perguntas prováveis

| Pergunta | Resposta curta |
|---|---|
| Por que o Estoque é o agregado? | É o core (A.1) e as regras olham o conjunto de bolsas: FEFO e "tudo ou nada" não dá para garantir olhando uma bolsa só. |
| Onde está a invariante "tudo ou nada"? | `Estoque.reservar` confere a quantidade antes de mudar qualquer status (I4); `confirmarEntrega` faz o mesmo na entrega. |
| Como a Requisição reserva sem acessar o Estoque? | Pela interface `ReservaEstoque` (em `estoque/negocio/aplicacao`). Ela devolve um `BolsaResumo`, e a requisição guarda só os ids. |
| Por que `Requisicao` ainda tem `@Entity` no domínio? | Só o Estoque (core) separou domínio e JPA nesta entrega (ADR 0004); os demais seguem o ADR 0002 até serem migrados. Está no README, e o teste impede o Estoque de voltar atrás. |
| Ainda há dependência direta entre contextos? | Sim, documentada: Expedição ↔ Requisição (Rota e Requisição ligadas por JPA). O próximo passo seria o evento `RequisicaoAprovada`. O teste lista cada uma com o motivo e falha se surgir uma nova. |
| O que é objeto de valor aqui? | `Validade`, `Quantidade` e `PedidoDeReserva`: `record` imutável que valida no construtor (por exemplo, quantidade maior que zero). |
| O que acontece se um teste falhar? | O PR fica vermelho e não entra na `main`; o `docker build` do Render também roda os testes e não publica. |
| Como sabem que a versão nova subiu? | `/actuator/info` mostra o commit injetado pelo Render (`RENDER_GIT_COMMIT`), e o workflow de fumaça espera esse commit. |
| Onde entrou IA? | Seção "Uso de IA (Parte 3)" do README: ferramenta, finalidade e como cada uso foi validado. |
