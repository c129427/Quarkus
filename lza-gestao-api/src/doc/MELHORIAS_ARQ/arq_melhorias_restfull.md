# Proposta de melhorias RESTful da arquitetura

## Objetivo

Avaliar a arquitetura atual da API REST do módulo `lza-gestao-api` e propor
melhorias incrementais, preservando Java 17, Quarkus 3.40.1.1, Hibernate
ORM/Panache e a estratégia de testes existente.

Este documento é uma proposta arquitetural. Nenhuma alteração de código ou
contrato HTTP deve ser aplicada sem aprovação específica.

## Estado atual observado

Os arquivos iniciais da análise são:

- `src/main/java/br/com/lza/resource/PessoaResource.java`
- `src/main/java/br/com/lza/resource/RendaResource.java`
- `src/main/java/br/com/lza/service/PessoaService.java`
- `src/main/java/br/com/lza/service/RendaService.java`
- `src/main/java/br/com/lza/exception/ValidacaoMapper.java`
- `src/main/java/br/com/lza/dto/PessoaResponse.java`
- `Arquitetura.md`

A API já utiliza recursos, DTOs, métodos HTTP coerentes e códigos de status
como `201 Created`, `204 No Content`, `400 Bad Request`, `404 Not Found` e
`409 Conflict`. Porém, alguns pontos impedem o contrato de amadurecer para um
design RESTful mais previsível:

- a base `/api/pessoas/{cpf}/rendas` usa o CPF como identificador público;
- o termo `/registro` é redundante na rota de renda;
- a criação não informa a URL do recurso criado;
- a atualização usa `PUT`, mas não há semântica ou validação explícita de
  substituição completa;
- endereço é exposto como sub-recurso por ações `PUT` e `DELETE`;
- pessoas e rendas são retornadas como listas completas, sem paginação;
- as respostas de erro não possuem formato uniforme;
- não há cabeçalhos como `Location`, `ETag` e `Retry-After`;
- `PessoaResource` mistura recurso pessoa com a operação de endereço;
- a persistência não possui mecanismos explícitos de concorrência ou
  versionamento para atualização;
- não existe documentação automatizada suficiente para descrever exemplos,
  códigos de resposta e limites por operação.

## Princípio RESTful adotado

O modelo recomendado considera que cada URI identifica um recurso ou coleção,
os métodos HTTP expressam a intenção e o servidor fornece um contrato consistente.
O domínio continua no service, a persistência continua no repository e a resource
continua responsável pelo protocolo HTTP.

## 1. Padronizar recursos e coleções

### Situação atual

Pessoa:

```text
/api/pessoas
/api/pessoas/{id}
/api/pessoas/{id}/endereco
/api/pessoas/{cpf}/rendas
```

Renda:

```text
/api/pessoas/{cpf}/rendas
/api/pessoas/{cpf}/rendas/registro/{id}
```

### Melhoria proposta

Usar o identificador técnico da pessoa em vez do CPF:

```text
/api/pessoas
/api/pessoas/{idPessoa}
/api/pessoas/{idPessoa}/endereco
/api/pessoas/{idPessoa}/rendas
/api/pessoas/{idPessoa}/rendas/{idRenda}
```

O CPF deve continuar protegido no payload e ser usado como dado de domínio,
não como identificador de rota. Isso evita expor diretamente um dado pessoal
na URI e evita problemas quando o CPF precisar ser corrigido.

Se houver necessidade de buscar pessoa pelo CPF, isso pode ser exposto em
filtro, não como identidade principal:

```text
GET /api/pessoas?cpf=valor
```

**Benefício:** URIs mais estáveis, menor exposição de dados sensíveis e
navegação mais coerente por recursos relacionados.

**Compatibilidade:** preservar temporariamente os caminhos antigos pode exigir
aliases HTTP e migração gradual do contrato.

## 2. Revisar operações de endereço

### Situação atual

`PUT /api/pessoas/{id}/endereco` atualiza ou cria o endereço.
`DELETE /api/pessoas/{id}/endereco` remove o endereço.

Isso representa um sub-recurso válido, mas as operações devem retornar
`200`, `201`, `204` ou `404` conforme o estado real.

### Melhoria proposta

```text
GET    /api/pessoas/{idPessoa}/endereco
PUT    /api/pessoas/{idPessoa}/endereco
DELETE /api/pessoas/{idPessoa}/endereco
```

A primeira implementação pode manter `PUT`, desde que o payload seja tratado
como representação completa do endereço.

- endereço inexistente: `201 Created` com `Location`;
- endereço substituído: `200 OK`;
- endereço removido: `204 No Content`;
- pessoa inexistente: `404 Not Found`;
- endereço inexistente em `GET` ou `DELETE`: `404 Not Found`.

`PATCH` não é necessário neste momento, pois não há contrato parcial definido.
Caso os campos possam ser alterados individualmente no futuro, usar `PATCH`
com uma semântica formal.

## 3. Corrigir a semântica de criação

### Situação atual

Os recursos criados retornam o payload, mas não incluem o cabeçalho `Location`.

### Melhoria proposta

Pessoa:

```text
POST /api/pessoas
201 Created
Location: /api/pessoas/123
```

Renda:

```text
POST /api/pessoas/123/rendas
201 Created
Location: /api/pessoas/123/rendas/456
```

Quando possível, a resposta deve conter a representação completa do novo
recurso em `Entity`. Se o conteúdo não for necessário, `204` não seria
adequado para criação RESTful.

## 4. Definir substituição e atualização parcial

`PUT` deve substituir a representação completa do recurso. Os campos obrigatórios
do DTO devem refletir essa semântica.

Para mudanças parciais futuras, adicionar `PATCH` e um DTO específico:

```text
PATCH /api/pessoas/{idPessoa}
PATCH /api/pessoas/{idPessoa}/rendas/{idRenda}
```

Não aproveitar `PATCH` com o mesmo `PessoaRequest` atual, pois os campos
opcionais e obrigatórios não são suficientes para provar quais atributos
devem ser alterados.

## 5. Adicionar paginação às coleções

O método `listar()` em `PessoaService` não recebe parâmetros e retorna toda a
base em ordem decrescente de ID.

### Melhoria proposta

```text
GET /api/pessoas?pagina=0&tamanho=20
GET /api/pessoas/{idPessoa}/rendas?pagina=0&tamanho=12&ano=2026
```

A resposta pode evoluir para um objeto de página:

```json
{
  "conteudo": [],
  "pagina": 0,
  "tamanho": 20,
  "totalElementos": 125,
  "totalPaginas": 7
}
```

Recomendações:

- limitar o tamanho máximo por página;
- usar `page` e `size` de forma consistente;
- manter ordenação explícita;
- definir HATEOAS somente quando o nível escolhido justificar isso;
- não retornar entidades JPA diretamente.

## 6. Padronizar o formato de erros

O projeto já possui `ErroResponse`, mas cada mapper cria apenas uma resposta
com uma mensagem. A estrutura deve ser extensível e previsível.

Modelo recomendado:

```json
{
  "timestamp": "2026-12-29T16:00:00-03:00",
  "status": 400,
  "error": "Bad Request",
  "code": "VALIDATION_ERROR",
  "message": "Dados da requisição inválidos",
  "path": "/api/pessoas",
  "violations": [
    {
      "field": "cpf",
      "message": "CPF inválido"
    }
  ]
}
```

Melhorias necessárias:

- um único `ExceptionMapper` ou uma hierarquia consistente de mappers;
- códigos estáveis de erro;
- detalhes de validação por campo;
- ausência de CPF, nome, valores monetários ou dados pessoais em respostas
  desnecessárias;
- tratamento explícito para `BadRequestException`, conflito, entidade ausente,
  validação, método não permitido e erro interno;
- uso de `Problem Details` RFC 9457 quando o projeto quiser padronização
  interoperável.

## 7. Separar identificação pública da identificação interna

Os endpoints de renda recebem CPF e depois fazem uma busca por CPF.
Isso acopla o recurso à chave de negócio e também usa um dado sensível no
caminho.

Fluxo recomendado:

1. cliente cria ou busca a pessoa pelo recurso `/api/pessoas`;
2. o recurso pessoa retorna `idPessoa`;
3. rendas são resolvidas por `/api/pessoas/{idPessoa}/rendas`;
4. o service localiza a pessoa e valida a propriedade da renda;
5. CPF continua existindo apenas no contrato de pessoa e no payload necessário.

O mesmo princípio vale para recursos futuros: não usar CPF, e-mail ou documento
como identificador público permanente.

## 8. Definir status HTTP com precisão

| Situação | Status recomendado |
|---|---|
| Pessoa ou renda criada | `201 Created` |
| Recurso encontrado | `200 OK` |
| Lista encontrada | `200 OK` |
| Sub-recurso criado | `201 Created` |
| Sub-recurso substituído | `200 OK` |
| Exclusão concluída | `204 No Content` |
| Payload ou parâmetro inválido | `400 Bad Request` |
| Recurso ausente | `404 Not Found` |
| CPF duplicado ou período duplicado | `409 Conflict` |
| Pessoa com rendas não pode ser excluída | `409 Conflict` |
| Método inexistente | `405 Method Not Allowed` |
| Tentativa de atualização concorrente inválida | `412 Precondition Failed` |
| Falha inesperada | `500 Internal Server Error` |

Os códigos devem representar o estado do recurso, não apenas a exceção técnica
que ocorreu no service.

## 9. Preparar controle de concorrência

O CPF e o período de renda possuem constraints no banco, mas não há ETag ou
controle de versão para atualização.

Melhoria recomendada:

```text
GET /api/pessoas/123
ETag: "1"

PUT /api/pessoas/123
If-Match: "1"
```

O resultado poderá ser:

- `200 OK` se a versão continuar válida;
- `412 Precondition Failed` se o recurso mudou;
- `409 Conflict` se houver conflito de regra de domínio.

Essa melhoria depende de versionamento JPA e deve ser aplicada com cuidado
ao endereço, à pessoa e à renda.

## 10. Melhorar cache e idempotência

Operações recomendadas:

- `GET` pode ter cabeçalho `Cache-Control`;
- `GET` de recurso pode fornecer `ETag`;
- `PUT` e `DELETE` devem preservar idempotência;
- `POST` pode gerar duplicidades em tentativas repetidas;
- operações administrativas ou lotes podem usar chave de idempotência quando
  houver repetição de requisição.

Não adicionar cache em dados pessoais sensíveis sem política explícita de
privacidade e invalidação.

## 11. Evoluir a documentação OpenAPI

OpenAPI já está disponível por `/q/openapi` e Swagger UI por
`/q/swagger-ui`. A próxima melhoria deve incluir:

- resumo e descrição em todas as operações;
- exemplos de entrada e saída;
- exemplos de erro por status;
- parâmetros de paginação;
- `Location` em respostas `201`;
- esquemas separados por operação;
- tags por domínio;
- indicação de campos sensíveis;
- versionamento e changelog do contrato.

Cada DTO pode receber exemplos com annotations de SmallRye OpenAPI. Os exemplos
não devem conter CPF válido real ou dados pessoais.

## 12. Ajustar a organização arquitetural

A separação atual em resource, service, repository e model é adequada e deve
ser mantida.

Melhorias internas recomendadas:

- resources não devem conhecer entidades JPA;
- DTOs de entrada não devem conhecer modelos;
- mappers devem mapear exceções conhecidas;
- o cadastro e a atualização devem compartilhar uma estrutura de regras;
- consultas paginadas devem ficar no repository;
- código de identificação de pessoa não deve ficar em cada resource;
- erros REST devem ter um componente único;
- cada resource deve representar um domínio ou sub-recurso claro.

Exemplo de responsabilidade:

```text
PessoaResource     -> protocolo HTTP para pessoas
EnderecoResource   -> protocolo HTTP para endereço
RendaResource      -> protocolo HTTP para rendas
PessoaService      -> regras de pessoa
RendaService       -> regras de renda
ApiExceptionMapper -> resposta REST padronizada
```

Não criar interfaces, classes abstratas ou padrões complexos sem uma necessidade
técnica observável.

## Ordem recomendada de implementação

### Prioridade alta

1. Padronizar o formato de erros.
2. Adicionar `Location` nas respostas `201`.
3. Revisar os caminhos de renda e remover `/registro`.
4. Padronizar status HTTP.
5. Tratar cabeçalhos e respostas de endereço.

### Prioridade média

6. Paginar pessoas e rendas.
7. Separar CPF de identificador público.
8. Melhorar a documentação OpenAPI.
9. Adicionar filtros a pessoas e rendas.

### Prioridade baixa ou evolutiva

10. Implementar ETag e controle de concorrência.
11. Avaliar cache HTTP.
12. Implementar chaves de idempotência em operações POST críticas.

Cada etapa deve preservar o contrato atual até que seja possível implementar
versionamento ou compatibilidade com endpoints antigos.

## Estratégia de testes

Toda mudança RESTful deve ser coberta com JUnit 5, Mockito, `@QuarkusTest`,
RestAssured e os testes de integração existentes.

Os casos mínimos são:

- criação retorna `201` e `Location`;
- pessoa ausente retorna `404`;
- validação retorna `400` com estrutura uniforme;
- CPF ou período duplicado retorna `409`;
- remoção protegida por dependências retorna `409`;
- pessoa com rendas não permite exclusão;
- coleção vazia retorna uma página válida;
- filtros e limites invalidos são rejeitados;
- endereço criado, substituído e removido possui status correto;
- CPF não deve aparecer como identificador obrigatório em novas URIs;
- atualização concorrente retorna `412` quando o mecanismo ETag estiver ativo.

Os testes de integração existentes podem ser complementados em
`GestaoApiTestBase`, mantendo cenários compartilhados em
`GestaoApiTest` e `GestaoApiIT`.

## Critérios de sucesso

A proposta estará pronta para implementação quando:

- recursos e URIs forem estáveis e semanticamente claros;
- todos os métodos retornarem status coerentes;
- erros compartilharem uma estrutura única;
- coleções forem paginadas;
- identidades públicas não expuserem dados sensíveis desnecessários;
- respostas de criação indicarem o recurso criado;
- documentação OpenAPI representar o contrato real;
- os testes automatizados validarem o comportamento HTTP;
- o banco físico de negócio não sofrer alterações durante validação;
- alterações existentes no repositório não forem sobrescritas.
