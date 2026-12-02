# Retrospectiva final e avaliação de processo e colaboração — Rota Vital

**Equipe 05 · Projeto Integrador ADS 2026.2 · CESAR School**
**Período avaliado:** 03/08 a 04/12/2026 (7 sprints no Jira)
**Base:** dados do Jira e do git ([dossiê de evidências de gestão](evidencias-gestao.md)) e a rodada de retrospectiva com o time.

---

## 1. Resultado do semestre

- Produto entregue e no ar: Rota Vital v2.0 (tag `v2.0` na `main`, deploy no Render com health UP e teste de fumaça em produção na esteira).
- As entregas com data fixa saíram na data: Entregas 03 (19/10) e 04 (09/11) de POO, Infra U2 Partes 2 e 3 (24/11 e 01/12) e AED AV2 (04/12). Na U1 quatro itens fecharam até cinco dias depois da sprint (seção 2 do dossiê).
- Na U2 foram entregues os 163 story points comprometidos (10e11 a 16e18).

## 2. O que funcionou

| Prática | Evidência |
|---|---|
| Definition of Done ligada ao git (PR na `main` + CI verde + link no ticket) | Os resumos de sprint conferem a `main`, e não só o board; o professor consegue rastrear cada item até o commit |
| Esteira protegida: PR → testes → `main` → Render, com fumaça em produção | Teste vermelho barra o deploy e há rollback documentado: `pipeline-vermelho.png` e `rollback-render.png` em `doc/evidencias/` |
| Histórias divididas por disciplina com subtarefas para todos | Na 16e18 os 7 integrantes tiveram subtarefa nas entregas de Infra e AED |
| Débito registrado, não escondido | Itens não concluídos ficaram no nome de quem os tinha, com a pendência e o motivo no Jira (seção 3 do dossiê) |
| Bug tracker no GitHub, separado do board | Bugs fechados antes da tag (P4); nenhuma issue de bug aberta em 02/12 |

## 3. O que não funcionou

| Problema | Impacto | O que fizemos |
|---|---|---|
| Entregas concentradas nos 2 ou 3 últimos dias de cada sprint (platô no meio) | Risco alto perto de cada data; revisão de PR apertada | Prazos internos antes da data oficial (ex.: Parte 2 com pré-entrega em 17/11) |
| Status do Jira atualizado em lote na 06e07 e na 10e11 | Burndown dessas sprints não mostra o progresso real | A partir da 12e13, card movido no dia do merge |
| Carga entregue desigual entre integrantes (24 a 69 SP no semestre) | Sobrecarga de quem entrega mais e risco nas disciplinas com itens atrasados | Regra de WIP, exceção registrada na telemetria (01/11) e divisão de tarefas na 16e18 |
| Itens fechados depois do fim da sprint (26 no total) | Velocity "100%" esconde atraso de 1 a 5 dias | Passamos a registrar a data real nos resumos de sprint |
| Itens de apresentação final planejados para uma data que não existia no calendário (falha da gestão) | 12 itens (9 subtarefas e 3 histórias) criados em 17/10 e encerrados sem execução em 02/12 | Conferir cada item novo contra o plano de ensino antes de entrar no backlog |

## 4. Avaliação de colaboração por integrante

Os números vêm do Jira (seção 4 do dossiê). A coluna "Avaliação" é preenchida pelo time na rodada de retrospectiva.

| Integrante | Disciplina principal | SP concluídos | Destaques registrados | Avaliação do time |
|---|---|---|---|---|
| Luis Felipe Farias Nunes | POO · Gestão | 59 | Gestão do Jira e dos resumos de sprint; Infra U2 Parte 2 (seções A, B e C); camada de negócio | |
| Matheus Rodrigues Larré | AED · SO | 69 | Estruturas da U1 (Dijkstra, FEFO, hash); container; HU06; Seção E; regra de dependência e tag v2.0 | |
| João Pedro Cavalcanti de Souza | AED | 60 | Domínio e serviços da U1; HU04; contexto Estoque com DDD; AV2 em C | |
| Micaella Maria Barbosa Cabral | RSD | 59 | Contratos de API e topologia; telemetria (exceção de 01/11); painel de rede e benchmarking; Gherkin e testes do domínio | |
| Luis Lucena Wanderley Gallindo | EST | 44 | Indicadores e painel consolidado; ADRs; contextos Requisição e Expedição | |
| Lucas Henrique Gomes Medeiros | SO | 24 | CI inicial e Actuator; teste de carga concorrente; Big-O da AV2; correção de bugs antes da v2.0 | |
| Mariana Xavier Bezerra | POO · Front | 24 | Entrega 04 de POO; telas; Seção D e PDF da Parte 2; screencast final | |

## 5. Lições para o próximo semestre

1. Conferir o backlog contra o plano de ensino no início de cada sprint, para não planejar entregas que não existem.
2. Marcar um prazo interno no meio da sprint para toda entrega com data fixa, e não só para as maiores.
3. Revisar o board duas vezes por semana, no dia do merge, para o burndown refletir o trabalho real.
4. Distribuir a carga no planejamento olhando a velocity individual da sprint anterior, e não só a quantidade de itens.
5. Manter a DoD ligada ao git e a esteira com fumaça em produção: foram as práticas que mais evitaram retrabalho.

## 6. Rodada com o time

**Data:** ___/12/2026 · **Presentes:** ___

| Pergunta | Respostas do time |
|---|---|
| O que devemos continuar fazendo? | |
| O que devemos parar de fazer? | |
| O que devemos começar a fazer? | |
