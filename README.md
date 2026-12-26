# Caderno de Arquitetura de Software e Qualidade

Este é um de cinco cadernos de estudo. A [Trilha dos cadernos](https://flaviolovatti.github.io/) diz por onde começar e onde um continua o outro.

Arquitetura de software e técnicas de teste implementadas em Java puro, sem dependências. Cada exemplo tem:

- o **código antes**: o problema acontecendo, sem a técnica;
- o **código depois**: a técnica aplicada, e quando faz sentido a versão com Java atual (records, sealed, pattern matching, lambdas);
- uma **demo executável** (`XxxDemo.java`) que roda os cenários lado a lado e imprime o que acontece;
- uma **página em `docs/`** com simulador interativo, diagramas, limites da técnica, técnicas vizinhas e perguntas de entrevista.

Nos exemplos deste caderno, as versões antes e depois ficam em subpacotes `before/` e `after/` quando há várias classes por versão, e em classes aninhadas da própria demo quando o exemplo é pequeno. As páginas trazem cópias dos trechos marcados com `// <region>` nos arquivos Java, e o `scripts/check_docs.py` confere que as cópias continuam iguais ao código.

Abra [`docs/index.html`](docs/index.html) no navegador para ver o caderno completo.

## Onde cada tema mora

Este caderno é um de cinco, e cada um tem o seu recorte:

- [**design-pattern-learning**](https://github.com/flaviolovatti/design-pattern-learning): padrões dentro de um processo, isto é, como organizar classes e objetos (GoF, padrões de aplicação do Fowler, princípios, idiomas, concorrência local, cliente de API e UI).
- [**software-architecture-learning**](https://github.com/flaviolovatti/software-architecture-learning): decisões e estrutura de um sistema e dos times (estilos, DDD, migração, testes e registros de decisão).
- [**system-design-learning**](https://github.com/flaviolovatti/system-design-learning): o que acontece entre várias máquinas e em escala (dados, consistência, tráfego e estudos de caso).
- [**api-design-learning**](https://github.com/flaviolovatti/api-design-learning): o contrato de uma API visto de fora (recursos, formatos, semântica HTTP, gRPC e GraphQL, erros e evolução).
- [**security-learning**](https://github.com/flaviolovatti/security-learning): o que pode dar errado de propósito (identidade e tokens, identidade de workload, chaves e segredos, ameaças e cadeia de suprimentos).

Quando um tema aparece em mais de um caderno, ele tem uma casa, onde recebe o tratamento completo. Nos outros fica uma seção curta, com link para a casa.

## Como rodar

Requer JDK 21 ou mais recente. Não é preciso instalar o Maven: o wrapper (`./mvnw`) baixa a versão certa na primeira execução.

```bash
./mvnw -q compile exec:java                                 # lista os exemplos
./mvnw -q compile exec:java -Dexec.args=3                   # roda pelo número
./mvnw -q compile exec:java -Dexec.args=clean-architecture  # ou pelo id
```

Ou gere o jar uma vez e rode direto:

```bash
./mvnw -q package
java -jar target/software-architecture-learning-1.0-SNAPSHOT.jar fitness-functions
```

Na IDE, abra a pasta como projeto Maven (pelo `pom.xml`) e rode o `main` de qualquer `XxxDemo`.

## Conferindo as páginas

As páginas são HTML estático, e os trechos de código e as saídas que elas mostram são cópias. Um script confere que elas continuam em dia com o código e entre si (Launcher, navegação, índice, README, links, regiões de código e saídas das demos):

```bash
python3 scripts/check_docs.py          # conferências estáticas
python3 scripts/check_docs.py --siblings   # também os links para os outros quatro cadernos, clonados ao lado
python3 scripts/check_docs.py --run    # também compila e compara as saídas mostradas com as demos
scripts/run_all.sh                     # roda todas as demos e falha se alguma der erro
```

O GitHub Actions roda os três a cada push (`.github/workflows/check.yml`).

## Exemplos

| #  | Tópico | Trilha | Cenário | Código | Página |
|----|--------|--------|---------|--------|--------|
| 01 | Clean Architecture | Arquitetura de software | Reserva de salas de reunião | `architecture/clean` | [docs](docs/architecture/01-clean-architecture.html) |
| 02 | DDD tático: fronteira do agregado | Arquitetura de software | Venda de ingressos: show, setor ou ingresso como agregado | `architecture/aggregate` | [docs](docs/architecture/02-aggregate.html) |
| 03 | DDD estratégico: contextos e ACL | Arquitetura de software | Livraria online: catálogo, estoque e entrega | `architecture/contexts` | [docs](docs/architecture/03-bounded-contexts.html) |
| 04 | Monolito modular | Arquitetura de software | Plataforma de cursos: catálogo, matrícula, certificados e notificações | `architecture/modular` | [docs](docs/architecture/04-modular-monolith.html) |
| 05 | Strangler Fig | Arquitetura de software | Sistema de um restaurante: cardápio, reservas e pedidos | `architecture/strangler` | [docs](docs/architecture/05-strangler-fig.html) |
| 06 | Fitness functions | Arquitetura de software | Um pull request que quebra quatro regras de uma vez | `architecture/fitness` | [docs](docs/architecture/06-fitness-functions.html) |
| 07 | Test doubles | Qualidade e testes | Confirmar a inscrição de uma pessoa num curso | `testing/doubles` | [docs](docs/testing/07-test-doubles.html) |
| 08 | Property-based testing | Qualidade e testes | Juntar duas listas ordenadas (o merge do merge sort) | `testing/property` | [docs](docs/testing/08-property-based.html) |
| 09 | Mutation testing | Qualidade e testes | A tabela de frete de uma loja | `testing/mutation` | [docs](docs/testing/09-mutation-testing.html) |
| 10 | Consumer-driven contract testing | Qualidade e testes | O serviço de Pagamentos e dois consumidores, Loja e Contabilidade | `testing/contract` | [docs](docs/testing/10-contract-testing.html) |
| 11 | Máquina de estados e ACL de status por banco | Conectividade bancária | Transferências por três bancos, cada um com o seu dialeto de status | `connectivity/statemachine` | [docs](docs/connectivity/11-state-machine.html) |
| 12 | Idempotência e resultado desconhecido | Conectividade bancária | Transferências com timeout em bancos que oferecem chave, consulta ou nada | `connectivity/idempotency` | [docs](docs/connectivity/12-idempotency.html) |
| 13 | Webhooks confiáveis: entrada e saída | Conectividade bancária | Créditos notificados pelo banco e avisos às lojas | `connectivity/webhooks` | [docs](docs/connectivity/13-webhooks.html) |
| 14 | Ingestão idempotente de arquivos de retorno | Conectividade bancária | Créditos do dia no arquivo do banco, com reenvio, retificador e queda no meio | `connectivity/returnfiles` | [docs](docs/connectivity/14-return-files.html) |
| 15 | Reconciliação, liquidação D+1 e livro pendente × efetivado | Conectividade bancária | Transferências do Boreal conciliadas com o extrato de liquidação | `connectivity/reconciliation` | [docs](docs/connectivity/15-reconciliation.html) |
| 16 | Gestão de consentimento (Open Finance) | Conectividade bancária | Consentimentos de Open Finance revogados no banco e na plataforma, expirados e renovados | `connectivity/consent` | [docs](docs/connectivity/16-consent.html) |
| 17 | Cell-based architecture com hot connector e retry storm | Conectividade bancária | 40 lojas e três bancos, com banco lento, banco fora, loja quente e versão ruim | `connectivity/cells` | [docs](docs/connectivity/17-cells.html) |
| 18 | Deterministic simulation testing | Qualidade e testes | O serviço de transferências do exemplo 12 e uma regressão dele, sobre o simulador de bancos | `testing/simulation` | [docs](docs/testing/18-deterministic-simulation.html) |
| 19 | Load testing | Qualidade e testes | A plataforma do exemplo 17 sob teste fechado e aberto, rampa, soluço com repetição e percentis | `testing/load` | [docs](docs/testing/19-load-testing.html) |
| 20 | Arquitetura orientada a eventos: coreografia e orquestração | Arquitetura de software | Um pedido (reservar, cobrar, despachar) por coreografia e por saga, com atraso na rede e queda do pagamento | `architecture/events` | [docs](docs/architecture/20-event-driven.html) |
| 21 | Vertical Slice Architecture | Arquitetura de software | A API de reservas do #01 em camadas e em fatias, com o mesmo pedido de mudança e os mesmos testes | `architecture/slices` | [docs](docs/architecture/21-vertical-slices.html) |
| 22 | Branch by Abstraction: trocar um cálculo sem branch longo | Arquitetura de software | Um cálculo de preços usado por checkout, cotação e relatório, trocado atrás de uma costura e de uma flag por chamador | `architecture/branchbyabstraction` | [docs](docs/architecture/22-branch-by-abstraction.html) |
| 23 | Parallel run: o motor novo calcula ao lado do legado até o corte | Arquitetura de software | Um motor de comissões rodado ao lado do legado sobre o mesmo mês, com rodadas comparadas e uma porta de corte | `architecture/parallelrun` | [docs](docs/architecture/23-parallel-run.html) |
| 24 | Characterization tests: gravar o comportamento antes de refatorar | Qualidade e testes | Um cálculo de frete legado com três comportamentos escondidos, gravado antes da reescrita | `testing/characterization` | [docs](docs/testing/24-characterization.html) |
| 25 | Approval testing: o texto aprovado por uma pessoa e o diff | Qualidade e testes | Um recibo com data e id: aprovação humana, limpeza e diff | `testing/approval` | [docs](docs/testing/25-approval-testing.html) |
| 26 | Fuzzing: mutação guiada pela cobertura e a entrada mínima | Qualidade e testes | Um parser de linhas de arquivo de retorno com defeito raso, fuzzer com feedback de cobertura | `testing/fuzzing` | [docs](docs/testing/26-fuzzing.html) |
| 27 | Architecture Decision Records com governança checada | Arquitetura de software | Registro de decisões com regras de governança que rodam como testes | `architecture/adr` | [docs](docs/architecture/27-adr.html) |
| 28 | Modelo C4 verificado contra o código | Arquitetura de software | Pedidos, Pagamentos e Contabilidade, com a dependência proibida pelo modelo conferida por reflexão | `architecture/c4` | [docs](docs/architecture/28-c4.html) |
| 29 | Utility tree e ATAM: cenários, pesos e pontos de sensibilidade | Arquitetura de software | Quatro atributos de qualidade, três candidatas e os pontos de sensibilidade | `architecture/utilitytree` | [docs](docs/architecture/29-utility-tree.html) |
| 30 | Event storming: pontos quentes e contextos sugeridos | Arquitetura de software | Mapa de uma loja online, pontos quentes e contextos sugeridos | `architecture/eventstorming` | [docs](docs/architecture/30-event-storming.html) |
| 31 | Arquitetura evolutiva: métricas de acoplamento por release | Arquitetura de software | Seis releases de um sistema, atalhos de camada, ciclos e uma catraca sobre a tendência | `architecture/evolutionary` | [docs](docs/architecture/31-evolutionary.html) |

## Estrutura

```
src/main/java/softwarearchitecture/
├── Launcher.java                 ponto de entrada único (número ou id)
├── common/Console.java           helpers de saída compartilhados
├── architecture/<tópico>/        XxxDemo.java + classes do exemplo
├── testing/<tópico>/             XxxDemo.java + classes do exemplo
└── connectivity/
    ├── simulator/                bancos simulados, compartilhados pela trilha
    └── <tópico>/                 XxxDemo.java + classes do exemplo
docs/
├── assets/caderno.css            estilos compartilhados das páginas
├── index.html
├── architecture/NN-<tópico>.html
├── testing/NN-<tópico>.html
└── connectivity/NN-<tópico>.html
```

Para adicionar um exemplo: crie o pacote com a `XxxDemo`, registre uma linha em `Launcher.EXAMPLES`, crie a página em `docs/` e adicione a entrada em `docs/index.html` e nesta tabela.

## Notas sobre a trilha

Os 21 exemplos planejados estão implementados, os exemplos 22 e 23 vêm da análise de lacunas de Arquitetura (migração gradual e comparação paralela antes do corte), e os de 24 a 31 completam testes e arquitetura com técnicas que o caderno ainda não tinha. A trilha **Conectividade bancária** (11 a 17) tem um simulador de bancos próprio, reaproveitado pelo 18 e pelo 19.

O simulador de bancos fica num pacote compartilhado (`connectivity/simulator`), e não dentro de um exemplo. Ele já nasceu determinístico, para o #18 poder usá-lo sem refatorar a trilha: relógio injetado, falhas (timeout, duplicação, reordenação, arquivo repetido) sorteadas por um `Random` com seed e nenhuma dependência do escalonador de threads.

**Fora da trilha, de propósito: mTLS e rotação de certificados.** O tema é real em integração bancária, mas é mais operação e segurança do que arquitetura. E o JDK não tem API pública para gerar certificados, o que quebraria a regra de Java puro sem dependências (a demo teria que simular o handshake ou depender de `keytool` fora do código). Se voltar, o ângulo é credencial com ciclo de vida: dois certificados válidos durante a troca, um por banco, e o vencimento verificado por uma fitness function (#06).
