# Arquitetura da aplicação

## Visão geral

O repositório contém uma aplicação Maven, `lza-gestao-api`, com coordenadas
`br.com.lza:lza-gestao-api`, que expõe
uma API REST para cadastro e consulta de pessoas, endereços e rendas mensais.
O código usa Java 17 e Quarkus 3.40.1.1. A aplicação está em
`lza-gestao-api/src/main/java/com/giba`; a documentação específica
fica em `lza-gestao-api/src/doc`.

```text
Cliente HTTP/JSON
       |
       v
Resources (JAX-RS, validação de entrada)
       |
       v
Services (regras de negócio e transações)
       |
       v
Repositories (Panache)
       |
       v
Hibernate ORM / JPA
       |
       v
H2
```

As resources tratam o protocolo HTTP e usam DTOs como contrato. Os services
implementam os casos de uso; repositories encapsulam consultas; models são as
entidades persistentes. Mappers convertem erros selecionados em respostas REST.
O projeto usa H2 2.4.240. As migrations manuais foram executadas no H2 TCP de
teste após backup e validação dos dados. Essa execução valida a prova de
modelagem no H2, não a futura migração para SQL Server.

As FKs de negócio recebem nomes explícitos no mapeamento JPA
(`FK_<ORIGEM>_<DESTINO>_NNN`); as de teste usam `FK_TT_<ORIGEM>_<DESTINO>_NNN`
em DDL isolada. Toda relação JPA nova deve declarar `@ForeignKey(name = ...)`
para não depender de nomes automáticos do Hibernate.

## Pacotes

| Pacote | Responsabilidade |
|---|---|
| `br.com.lza.resource` | Rotas REST e construção de respostas HTTP. |
| `br.com.lza.dto` | Records de entrada, saída e erro; as entidades não são o contrato JSON. |
| `br.com.lza.service` | Regras de negócio, transações, normalização e logging. |
| `br.com.lza.repository` | Operações Panache e consultas específicas do domínio. |
| `br.com.lza.model` | Entidades JPA `Pessoa`, `Endereco`, `Renda` e enum `SituacaoPessoa`. |
| `br.com.lza.validation` | Constraint e validação/normalização de CPF. |
| `br.com.lza.exception` | Exceções de domínio e `ExceptionMapper`s. |
| `br.com.lza` | Catálogo de códigos e resolução de mensagens. |

`HelloResource` fornece o endpoint de demonstração `GET /hello`.

## Contrato HTTP

As rotas abaixo são implementadas por `PessoaResource` e `RendaResource`.
Requests e responses usam JSON, exceto `GET /hello`, que retorna texto simples.

| Método | Caminho | Sucesso |
|---|---|---|
| `POST` | `/api/pessoas` | `201 Created` |
| `GET` | `/api/pessoas` | `200 OK`, ordenado por ID decrescente, sem paginação |
| `GET` | `/api/pessoas/{id}` | `200 OK` |
| `PUT` | `/api/pessoas/{id}` | `200 OK` |
| `DELETE` | `/api/pessoas/{id}` | `204 No Content` |
| `PUT` | `/api/pessoas/{id}/endereco` | `200 OK` |
| `DELETE` | `/api/pessoas/{id}/endereco` | `204 No Content` |
| `POST` | `/api/pessoas/{cpf}/rendas` | `201 Created` |
| `GET` | `/api/pessoas/{cpf}/rendas` | `200 OK`, por ano e mês decrescentes |
| `PUT` | `/api/pessoas/{cpf}/rendas/registro/{id}` | `200 OK` |
| `DELETE` | `/api/pessoas/{cpf}/rendas/registro/{id}` | `204 No Content` |

`GET /q/openapi` publica o contrato OpenAPI; `/q/swagger-ui` disponibiliza a
interface Swagger UI, configurada para estar incluída também fora do perfil
de desenvolvimento.

## Domínio e persistência

- **Pessoa**: CPF único, nome, data de nascimento, situação (`ATIVA` ou
  `INATIVA`) e endereço opcional.
- **Endereco**: endereço postal relacionado à pessoa em associação um-para-um.
  A associação usa cascata e `orphanRemoval`.
- **Renda**: valor `BigDecimal`, mês, ano e pessoa proprietária; há no máximo
  uma renda por pessoa e período.

As constraints de unicidade no banco cobrem CPF e pessoa/mês/ano. Elas também
são necessárias diante de requisições concorrentes, pois uma consulta prévia
no service não elimina a condição de corrida.

O datasource padrão usa o servidor H2 TCP configurado em
`application.properties`, schema `IFX`, e mantém
`quarkus.hibernate-orm.schema-management.strategy=none`; o ORM não cria nem
altera tabelas nesse perfil. O perfil `%test` também conecta ao H2 TCP físico
com usuário `sa` e senha vazia e executa o script local para preparar tabelas
`IFXTT`; o ORM permanece sem DDL. O script pode criar tabelas e os testes gravam
dados; o uso do banco físico de teste foi autorizado para esta prova de
modelagem.

## Validação, regras e erros

Bean Validation nos DTOs verifica presença, tamanho, datas, intervalos,
precisão decimal e formatos de UF e CEP. O contrato JSON usa `uf`, mapeado ao
atributo persistido `estado`. `@CpfValido` delega ao
`CpfValidator`, que verifica os dígitos e fornece normalização reutilizada
pelos services. CPFs aceitos com pontuação são persistidos e respondidos
somente com dígitos.

Regras principais:

- impedir CPF duplicado e renda repetida no mesmo período para a pessoa;
- não aceitar renda negativa;
- impedir exclusão de pessoa que ainda tenha rendas;
- normalizar campos de CPF e endereço antes de persistir.

`ConflitoMapper`, `EntidadeNaoEncontradaMapper` e `ValidacaoMapper` mapeiam,
respectivamente, conflito para HTTP 409, entidade ausente para 404 e violações
de validação para 400. IDs de rota passam por `IdPathParam`; valor não numérico
produz HTTP 400 com `ErroResponse`. Não existe mapper global para todas as
exceções: os demais casos seguem o comportamento padrão do Quarkus.

## Mensagens e logging

`messages.properties` contém mensagens indexadas pelas constantes de
`CodigoMensagem`; `Mensagens` resolve os textos por `ResourceBundle` e
`MessageFormat`. O catálogo reserva códigos de autenticação/autorização e de
erro interno, mas isso não significa que esses mecanismos estejam
implementados.

A aplicação usa `org.jboss.logging.Logger`, integrado ao Quarkus. O nível
`INFO` e o formato do console são configurados em `application.properties`.
Os services registram operações sem incluir CPF, nome ou valor de renda.

## Testes

A estratégia usa JUnit 5, Mockito, `@QuarkusTest`, RestAssured e
`@QuarkusIntegrationTest`. Há testes unitários, de recursos e de integração do
artefato. `GestaoApiTestBase` compartilha cenários HTTP entre `GestaoApiTest`
e `GestaoApiIT`. Consulte o [README do projeto](lza-gestao-api/README.md)
para comandos; os resultados registrados no documento mestre correspondem à
execução de validação documentada.

## Limites atuais

Não há autenticação/autorização, paginação, migrações, internacionalização,
respostas REST globais nem tratamento global de exceções. Essas capacidades
não devem ser inferidas das dependências presentes ou das chaves reservadas no
catálogo de mensagens. O relatório de auditoria em DOCX é um retrato datado,
não uma avaliação contínua do estado de segurança.
