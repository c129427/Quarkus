# Documento Mestre do Projeto

## Propósito e continuidade

Este documento mantém o inventário e o contexto técnico/pedagógico da
aplicação `quarkus-primeiro-projeto`. Use o código e a configuração versionados
como fonte de verdade; os guias e o relatório DOCX são materiais derivados.
O tutorial em Markdown aponta para os arquivos atuais, enquanto a versão DOCX
contém cópias de código cuja correspondência foi conferida. O relatório de
auditoria é histórico e deve ser refeito antes de ser usado para decisões
atuais de segurança ou produção.

## Identificação e tecnologias

| Item | Estado verificado |
|---|---|
| Projeto Maven | `quarkus-primeiro-projeto`, aplicação única, sem módulos filhos |
| Java | `maven.compiler.release=17` |
| Quarkus | 3.40.1.1, gerenciado pelo BOM |
| Maven Wrapper | 3.3.4; distribuição Apache Maven 3.9.16 com SHA-256 fixado |
| Persistência | Hibernate ORM/Panache e H2 |
| API | Quarkus REST/Jackson, Bean Validation e SmallRye OpenAPI |
| Testes | JUnit 5, Mockito, `@QuarkusTest`, RestAssured e Failsafe |

## Inventário do código

O projeto contém 28 arquivos-fonte de produção (classes Java e enum) e 31
arquivos Java de teste. Os pacotes de produção são:

| Pacote | Itens | Responsabilidade |
|---|---|---|
| `com.giba` | `CodigoMensagem`, `Mensagens` | Códigos e resolução de mensagens. |
| `com.giba.dto` | 7 records | Requests, responses e erro HTTP. |
| `com.giba.exception` | 2 exceções e 3 mappers | Erros de domínio e mapeamentos REST selecionados. |
| `com.giba.model` | `Pessoa`, `Endereco`, `Renda`, `SituacaoPessoa` | Modelo persistente e enum de situação. |
| `com.giba.repository` | 2 repositories | Operações Panache e consultas de domínio. |
| `com.giba.resource` | `HelloResource`, `IdPathParam`, `PessoaResource`, `RendaResource` | Rotas REST e conversão de IDs de rota. |
| `com.giba.service` | `PessoaService`, `RendaService` | Regras, transações, normalização e logging. |
| `com.giba.validation` | `CpfValido`, `CpfValidator` | Constraint e validação de CPF. |

Há 9 dependências diretas: 6 extensões de runtime e 3 dependências de teste.
O build declara 4 plugins (Quarkus, Compiler, Surefire e Failsafe) e um perfil
Maven (`native`). O projeto contém `application.properties`,
`messages.properties`, quatro Dockerfiles e `.dockerignore`.

Não há Docker Compose, Jenkinsfile, workflow de GitHub Actions, manifestos
Kubernetes ou scripts SQL no projeto. `target/`, bancos H2 locais e arquivos
de trace são artefatos/estado local, não fonte de referência.

## Arquitetura e contrato

```text
HTTP/JSON -> resource -> service -> repository Panache
          -> Hibernate ORM/JPA -> H2
```

O contrato REST contém `GET /hello` e 11 operações em `/api/pessoas` para
pessoas, endereço opcional e rendas. A tabela completa de métodos, caminhos e
status está no [README da aplicação](../../README.md); o detalhamento técnico está
em [Arquitetura.md](../../../Arquitetura.md).

## Regras de negócio e erros

- CPF deve ser válido e único; é normalizado para dígitos.
- Pessoa tem situação `ATIVA` ou `INATIVA` e pode ter endereço.
- Endereço tem relação um-para-um com pessoa; a remoção usa cascata/orphan removal.
- Renda usa `BigDecimal`, pertence a uma pessoa e é única por pessoa/mês/ano.
- Renda não pode ser negativa; pessoa com renda associada não pode ser excluída.
- DTOs separam o contrato JSON das entidades JPA.
- Conflito de domínio retorna 409, entidade ausente 404 e violações Bean
  Validation 400; ID de rota não numérico também retorna 400 com `ErroResponse`.

Não há mapper global para toda exceção. O tratamento restante segue o
comportamento padrão do Quarkus.

## Configuração persistente e OpenAPI

O perfil padrão usa H2 em arquivo e estratégia de esquema `update`; `%test`
usa H2 em memória e `drop-and-create`; `%dev` habilita HQL no Dev UI. Não há
migrações versionadas nem configuração explícita de datasource de produção.
O Swagger UI está incluído fora do perfil de desenvolvimento. Essas decisões
são limitações do projeto didático, não recomendações para produção.

O catálogo de mensagens contém chaves reservadas para autenticação,
autorização e erros internos. A presença dessas chaves não implementa
autenticação, autorização nem tratamento global.

## Testes e verificação

Preservar JUnit 5, Mockito, `@QuarkusTest`, RestAssured,
`@QuarkusIntegrationTest` e a organização de uma classe de teste por classe de
produção. `GestaoApiTestBase` é uma classe-base compartilhada pelos testes
Quarkus e de integração.

Comandos no Windows, executados na raiz de `quarkus-primeiro-projeto`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify -DskipITs=false
```

Em 30/11/2026, `mvnw.cmd test` executou 38 testes no Surefire, sem falhas,
erros ou skips. `mvnw.cmd verify -DskipITs=false` terminou com `BUILD SUCCESS`,
incluindo 38 testes no Surefire e 4 no Failsafe, sem falhas, erros ou skips.
O runner de integração também registrou o aviso de chave não reconhecida
`quarkus.log.category.io.quarkus.level`; essa chave não está nos arquivos de
configuração versionados e o aviso não impediu os testes.

## Relatório de auditoria e limites

`Auditoria-Tecnica-Detalhada.docx` registra uma auditoria datada de 17/11/2026.
Ela contém achados contextuais sobre ausência de autenticação/autorização,
configuração padrão de banco, ausência de paginação, concorrência de unicidade
e dependência transitiva. Os dados de dependências/advisories e severidade são
históricos, não foram atualizados por esta sincronização documental e não
devem ser tratados como estado atual sem nova análise.

A auditoria e o tutorial não implementam nem afirmam a existência de
autenticação/autorização, paginação, migrações, internacionalização, respostas
REST globais ou tratamento global de exceções. Questões de certificação são
originais e didáticas; não são questões oficiais Oracle.

## Mapa da documentação

- Repositório: `README.md` (raiz) — entrada e links para os documentos.
- Aplicação: `quarkus-primeiro-projeto/README.md` — execução, API e testes.
- Arquitetura: `Arquitetura.md` — camadas e comportamento implementado.
- Guia: `src/doc/Guia-Passo-a-Passo.md` — conteúdo de estudo e links para fontes.
- Guia formatado: `src/doc/Guia-Passo-a-Passo-Quarkus.docx` — conteúdo e cópias
  dos arquivos conferidas contra o código versionado.
- Auditoria: `src/doc/Auditoria-Tecnica-Detalhada.docx` — relatório histórico.
- Instruções de desenvolvimento: `.github/copilot-instructions.md` — idioma,
  framework e estratégia de testes para contribuições assistidas.

Ao alterar código, atualizar as descrições e os exemplos afetados. Em
particular, sincronizar endpoints, DTOs, mapeamentos de erro e trechos de
código do DOCX com as fontes antes de publicar uma nova versão do guia.
