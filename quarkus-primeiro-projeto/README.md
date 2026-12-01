# Gestão de Empresas e Trabalhadores

API REST didática para cadastro de pessoas, endereços opcionais e rendas
mensais, implementada com Java 17 e Quarkus 3.40.1.1. As requisições e
respostas usam JSON; datas seguem `yyyy-MM-dd`. O CPF pode ser enviado com ou
sem pontuação e é persistido e retornado somente com dígitos.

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
| `GET` | `/api/pessoas` | Lista pessoas ordenadas por nome (`200 OK`, sem paginação) |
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

O perfil padrão (inclusive quando a aplicação empacotada inicia sem
sobrescritas) usa H2 em arquivo (`./gestao-empresas`) e a estratégia de esquema
`update`. O perfil `%test` usa H2 em memória com `drop-and-create`. Não há
migrações nem datasource de produção configurados. Antes de produção, defina
banco, credenciais e estratégia de esquema por configuração apropriada; não
use a configuração local como configuração de produção.

O nível de log de `com.giba` é `INFO`. Os services registram operações sem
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
