# Gestão de Empresas e Trabalhadores

API REST didática para cadastro de pessoas, endereços opcionais e rendas
mensais, implementada com Java 17 e Quarkus 3.40.1.1. As requisições e
respostas usam JSON; datas seguem `yyyy-MM-dd`. O CPF pode ser enviado com ou
sem pontuação e é persistido e retornado somente com dígitos.

## Identidade do projeto

O módulo usa `groupId` `br.com.lza`, `artifactId` `lza-gestao-api` e pacotes
Java sob `br.com.lza`. O título publicado no OpenAPI é `LZA.SA Gestão API`.
O relatório de auditoria DOCX mantém o nome anterior como registro histórico.

## Executar em desenvolvimento

É necessário JDK 17. Na raiz deste projeto:

```powershell
.\mvnw.cmd -version
.\mvnw.cmd quarkus:dev
```

A aplicação fica em <http://localhost:8080>. OpenAPI: `/q/openapi`; Swagger UI:
`/q/swagger-ui`. O endpoint de demonstração `GET /hello` retorna texto simples.

## Endpoints

| Método | Caminho | Descrição |
|---|---|---|
| `POST` | `/api/pessoas` | Cadastra pessoa (`201 Created`) |
| `GET` | `/api/pessoas` | Lista pessoas por ID decrescente (`200 OK`, sem paginação) |
| `GET` | `/api/pessoas/{id}` | Consulta pessoa (`200 OK`) |
| `PUT` | `/api/pessoas/{id}` | Atualiza pessoa (`200 OK`) |
| `DELETE` | `/api/pessoas/{id}` | Exclui pessoa sem rendas vinculadas (`204 No Content`) |
| `PUT` | `/api/pessoas/{id}/endereco` | Cria ou atualiza endereço (`200 OK`) |
| `DELETE` | `/api/pessoas/{id}/endereco` | Remove endereço (`204 No Content`) |
| `POST` | `/api/pessoas/{cpf}/rendas` | Cadastra renda mensal (`201 Created`) |
| `GET` | `/api/pessoas/{cpf}/rendas` | Lista rendas por ano e mês decrescentes (`200 OK`) |
| `PUT` | `/api/pessoas/{cpf}/rendas/registro/{id}` | Atualiza renda (`200 OK`) |
| `DELETE` | `/api/pessoas/{cpf}/rendas/registro/{id}` | Exclui renda (`204 No Content`) |

Exemplo de pessoa:

```json
{
  "cpf": "529.982.247-25",
  "nome": "Ana Souza",
  "dataNascimento": "1990-01-02",
  "situacao": "ATIVA"
}
```

Exemplo de endereço (`PUT /api/pessoas/{id}/endereco`):

```json
{
  "logradouro": "Avenida Paulista",
  "numero": "1000",
  "complemento": "Apto 101",
  "bairro": "Bela Vista",
  "cidade": "São Paulo",
  "uf": "SP",
  "cep": "01310100"
}
```

Exemplo de renda:

```json
{
  "mes": 5,
  "ano": 2025,
  "valor": 12000.00
}
```

Endereços são opcionais. Rendas não podem ser negativas e há no máximo uma
renda por pessoa, mês e ano. Uma pessoa com rendas cadastradas não pode ser
excluída. Respostas de listagem são arrays. Ausência de entidade retorna
`404 Not Found`; CPF/período duplicado e exclusão bloqueada por dependências
retornam `409 Conflict`; validação e IDs de caminho não numéricos retornam
`400 Bad Request`.

## Persistência e configuração

O perfil padrão usa o H2 TCP configurado em `src/main/resources/application.properties`,
schema `IFX` e H2 2.4.240, com
`quarkus.hibernate-orm.schema-management.strategy=none`; o ORM nunca cria ou
altera tabelas nesse perfil. Configure `DB_PASSWORD` no ambiente.
O perfil `%test` também conecta ao H2 TCP `gestao`, usando o usuário `sa` e
senha vazia, e executa `src/test/resources/db/test-schema.sql` para garantir as
tabelas IFXTT. Embora o ORM permaneça com `schema-management.strategy=none`, esse
script pode criar tabelas de teste no banco físico e os testes gravam dados
IFXTT. Neste ambiente, o uso do banco físico para os testes foi autorizado.

As migrations manuais em `src/main/resources/db/manual` renomeiam as tabelas
IFXTB e consolidam pessoas/endereços legados. No banco H2 de teste, foi criado
backup em `C:/Transferencia/H2/gestao-pre-migration-20261228-2124.zip`; foram
executados `V001__migrate_ifx.sql`, `V001__validate_ifx.sql`,
`V002__drop_ifx_legacy.sql` e `V003__standardize_test_fks.sql`. A consolidação
preservou 4 cargos e 2 pessoas; empresas, endereços, rendas e vínculos estavam
vazios. As tabelas `TEST_*` e IFXTT foram mantidas. Esta modelagem é uma prova
no H2; a estrutura definitiva deverá ser portada e validada separadamente no
SQL Server. O inventário final de tabelas, FKs, contagens e dados de teste está
em [`INVENTARIO_H2.md`](src/main/resources/db/manual/INVENTARIO_H2.md).
`V004__fix_ifx_check_constraints.sql` contorna um bug do H2 2.4.240 em
`CHECK ... IN`; após executá-lo (ou qualquer DDL com esse tipo de CHECK),
reabra o banco com `SHUTDOWN`.

Os testes que preparam as tabelas IFXTT precisam alcançar o servidor H2 em
`192.168.18.27:9092`. Se a conexão falhar por timeout, recusa, rota indisponível
ou resolução do host, a inicialização dos testes informa:

```text
O  SERVIDOR 192.168.18.27:9092 ESTÁ OFFLINE IMPOSSÍVEL acessar o H2
```

Nesse caso, os testes dependentes do banco não podem prosseguir; verifique se o
servidor H2 está ligado e acessível e execute novamente a suíte.

Com `-DskipITs=false`, o perfil Maven `it-tabelas-ifxtt` empacota a aplicação
apontando para as tabelas IFXTT, para que os testes de integração não gravem
em IFXTB. Não implante esse artefato; gere-o novamente com `.\mvnw.cmd package`.

| FK de negócio atual | Nome final |
|---|---|
| `FK_PESSOA_ENDERECO` | `FK_PESSOA_ENDERECO_001` |
| `FK_VINCULO_EMPRESA` | `FK_VINCULO_EMPRESA_001` |
| `FK_VINCULO_PESSOA` | `FK_VINCULO_PESSOA_001` (coluna alterada para `PESSOA_ID`) |
| `FK_VINCULO_CARGO` | `FK_VINCULO_CARGO_001` |
| `FK7HE4PLJDP8CC336X74SS30S21` (`RENDAS` → `PESSOAS`) | `FK_RENDAS_PESSOA_001` |
| `FKLPW00NQ3L85F1YU7042HPKXNL` (`PESSOAS` → `ENDERECOS`) | removida após remapeamento |
| relacionamento de `EMPRESA` → `ENDERECO` ausente na fonte | incluído como `FK_EMPRESA_ENDERECO_001` |
| FKs geradas de `TEST_*` | renomeadas por `V003__standardize_test_fks.sql` para nomes `FK_TT_*` |

No schema IFXTT, os nomes são `FK_TT_PESSOAS_ENDERECOS_001` e
`FK_TT_RENDAS_PESSOAS_001`. As quatro FKs das tabelas legadas `TEST_*` também
foram renomeadas sem alterar seus dados: `FK_TT_TEST_PESSOA_TEST_ENDERECO_001`,
`FK_TT_TEST_PESSOAS_TEST_ENDERECOS_001`,
`FK_TT_TEST_RENDAS_TEST_PESSOAS_001` e
`FK_TT_TEST_RENDAS_TEST_PESSOA_001`.
Para toda relação JPA nova, informe explicitamente o nome em
`@JoinColumn(foreignKey = @ForeignKey(name = "..."))`, seguindo o prefixo do
grupo (`FK_` ou `FK_TT_`) e uma numeração única para o mesmo par de tabelas.

No H2 físico, as fontes antigas foram encontradas sob nomes sem prefixos:
`CARGOS`, `ENDERECO`, `PESSOA`, `EMPRESA`, `VINCULO_MEMBROS`, `ENDERECOS`,
`PESSOAS` e `RENDAS`; `V001` renomeia essas fontes para `MIG_*`, preserva-as
durante a validação e cria as tabelas finais `IFXTB`. As contagens observadas
foram 4 cargos, 2 pessoas em `PESSOAS` e zero nas outras fontes de negócio. As
tabelas antigas `TEST_*` e as novas `IFXTT*` não são removidas pelos scripts.

Os renames finais são `PESSOA/PESSOAS→IFXTB001_PESSOA`,
`EMPRESA→IFXTB002_EMPRESA`, `ENDERECO/ENDERECOS→IFXTB003_ENDERECO`,
`RENDAS→IFXTB004_RENDAS`, `CARGOS→IFXTB005_CARGOS` e
`VINCULO_MEMBROS→IFXTB006_VINCULO_MEMBROS`. A migração atribui novos IDs a
pessoas e endereços, atualiza vínculos e rendas por tabelas temporárias de
correspondência e unifica CPFs iguais pelo menor ID de origem; empate favorece
`PESSOA`. A nova `IFXTB001_PESSOA` não mantém `NU_PESSOA`; os vínculos passam
a referenciar `PESSOA_ID`.

O nível de log de `br.com.lza` é `INFO`. Os services registram operações sem
incluir CPF, nome ou valor da renda. O Swagger UI está configurado para ser
incluído também fora de desenvolvimento; avalie essa exposição antes de
publicar a API.

## Testes e empacotamento

A suíte usa JUnit 5, Mockito, `@QuarkusTest`, RestAssured e
`@QuarkusIntegrationTest`. A classe-base `GestaoApiTestBase` compartilha
cenários HTTP entre o teste Quarkus e o teste de integração.

```powershell
.\mvnw.cmd test
.\mvnw.cmd verify -DskipITs=false
.\mvnw.cmd package
```

O pacote JVM padrão usa dependências em diretório; execute-o com:

```powershell
java -jar target\quarkus-app\quarkus-run.jar
```

Para gerar um uber-JAR:

```powershell
.\mvnw.cmd package -Dquarkus.package.jar.type=uber-jar
```

Há quatro opções de container em `src/main/docker`: `Dockerfile.jvm`,
`Dockerfile.legacy-jar`, `Dockerfile.native` e `Dockerfile.native-micro`. As
imagens JVM usam Java 17; as variantes nativas exigem que o executável nativo
seja construído antes da imagem.

## Documentação e escopo

- [Arquitetura](../Arquitetura.md)
- [Guia passo a passo (Markdown)](src/doc/Guia-Passo-a-Passo.md)
- [Guia passo a passo (DOCX)](src/doc/Guia-Passo-a-Passo-Quarkus.docx)
- [Documento mestre](src/doc/Documento-Mestre-do-Projeto.md)
- [Relatório de auditoria técnica (DOCX)](src/doc/Auditoria-Tecnica-Detalhada.docx)

Autenticação/autorização, paginação, migrações de banco, internacionalização
e configuração de produção não estão implementadas. O relatório de auditoria
é um registro histórico com data e escopo próprios, não uma análise contínua
nem uma garantia de segurança atual.
