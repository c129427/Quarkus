# Alterações: remodelagem de tabelas e padronização das FKs (H2)

- **Commit:** `65c9971` — "remodelagem de tabelas e padronização das fk"
- **Branch:** `dev_giba_001` (já enviado ao GitHub)
- **Banco:** H2 2.4.240, `jdbc:h2:tcp://192.168.18.27:9092/C:/Transferencia/H2/gestao`, schema `IFX`

> Este trabalho é uma prova de modelagem no H2. A estrutura definitiva será
> migrada para SQL Server em etapa futura, ainda fora do escopo.

## 1. Resumo

1. O contrato JSON de endereço passou a usar `uf` no lugar de `estado`.
2. As tabelas de negócio foram renomeadas para o padrão `IFX.IFXTBNNN_NOME` e
   as duplicidades `PESSOA/PESSOAS` e `ENDERECO/ENDERECOS` foram consolidadas.
3. Todas as FKs receberam nomes explícitos no padrão
   `FK_<ORIGEM>_<DESTINO>_<NNN>` (negócio) e `FK_TT_<ORIGEM>_<DESTINO>_<NNN>`
   (teste), também nos mapeamentos JPA (`@ForeignKey`).
4. Os testes passaram a rodar no H2 físico, no schema `IFX`, em tabelas `IFXTT`.
5. As migrations manuais V001 a V003 foram executadas no H2, após backup.

## 2. Mudança na API: `estado` → `uf`

`PUT /api/pessoas/{id}/endereco` agora recebe e devolve `uf`:

```json
{"logradouro":"Avenida Paulista","numero":"1000","complemento":"Apto 101",
 "bairro":"Bela Vista","cidade":"São Paulo","uf":"SP","cep":"01310100"}
```

Enviar `estado` passa a resultar em HTTP 400 (`uf` obrigatório). Na entidade
`Endereco`, o atributo Java continua `estado`, mapeado à coluna `UF`.

## 3. Modelo de tabelas

### Negócio (consolidado)

| Tabela final | Origem legada | Observação |
|---|---|---|
| `IFXTB001_PESSOA` | `PESSOA` + `PESSOAS` | consolidada; CPF único; `IC_SEXO` padrão `F`; `SITUACAO` em `ATIVA/INATIVA/SUSPENSA` |
| `IFXTB002_EMPRESA` | `EMPRESA` | `NU_EMPRESA`, `CNPJ` e `ENDERECO_ID` únicos |
| `IFXTB003_ENDERECO` | `ENDERECO` + `ENDERECOS` | consolidada; coluna `ESTADO` legada virou `UF` |
| `IFXTB004_RENDAS` | `RENDAS` | aponta para a pessoa consolidada |
| `IFXTB005_CARGOS` | `CARGOS` | 1 PRESIDENTE, 2 DIRETOR, 3 SUPERVISOR, 4 OPERARIO |
| `IFXTB006_VINCULO_MEMBROS` | `VINCULO_MEMBROS` | `NU_PESSOA` substituído por `PESSOA_ID`; `IC_SITUACAO` `A/I`, padrão `I` |

Regras da consolidação:

- Endereços recebem IDs novos sem colisão; vínculos de pessoa/empresa são
  remapeados.
- Pessoas com CPF duplicado: vence o menor ID de origem; em empate, `PESSOA`
  vence `PESSOAS`.
- Com a consolidação, a numeração final difere do catálogo inicial proposto
  (8 tabelas → 6).

### Teste

| Tabela | Uso |
|---|---|
| `IFXTT002_ENDERECOS` | endereços dos testes |
| `IFXTT003_PESSOAS` | pessoas dos testes |
| `IFXTT004_RENDAS` | rendas dos testes |
| `TEST_*` (6 tabelas) | legadas, mantidas; apenas as FKs foram renomeadas |

Não existe FK entre tabelas `IFXTB` e `IFXTT`.

## 4. FKs padronizadas

| Nome anterior | Nome atual |
|---|---|
| `FK_PESSOA_ENDERECO` | `FK_PESSOA_ENDERECO_001` |
| (inexistente) | `FK_EMPRESA_ENDERECO_001` |
| `FK7HE4PLJDP8CC336X74SS30S21` (rendas → pessoas) | `FK_RENDAS_PESSOA_001` |
| `FK_VINCULO_EMPRESA` | `FK_VINCULO_EMPRESA_001` |
| `FK_VINCULO_PESSOA` | `FK_VINCULO_PESSOA_001` (coluna `PESSOA_ID`) |
| `FK_VINCULO_CARGO` | `FK_VINCULO_CARGO_001` |
| `FKLPW00NQ3L85F1YU7042HPKXNL` (pessoas → enderecos) | removida pela consolidação |
| — | `FK_TT_PESSOAS_ENDERECOS_001` |
| — | `FK_TT_RENDAS_PESSOAS_001` |
| `FKB80C3XDF5WKA4325XGV1FFMVF` | `FK_TT_TEST_PESSOA_TEST_ENDERECO_001` |
| `FK4RYA6Y3K6269OOGCPLCF8GJBP` | `FK_TT_TEST_PESSOAS_TEST_ENDERECOS_001` |
| `FK2AJJI21E9A3QR878FTSBII2D8` | `FK_TT_TEST_RENDAS_TEST_PESSOAS_001` |
| `FKK3HIKJUG9JPH6IPOTVJN5O335` | `FK_TT_TEST_RENDAS_TEST_PESSOA_001` |

**Convenção para novas FKs:** toda relação JPA deve declarar
`@JoinColumn(..., foreignKey = @ForeignKey(name = "FK_..._NNN"))`; não usar
nomes gerados pelo Hibernate.

## 5. Arquivos alterados

### Código de produção

| Arquivo | Alteração |
|---|---|
| `model/Pessoa.java` | `@Table(name="IFXTB001_PESSOA", schema="IFX")`, colunas em maiúsculas, `FK_PESSOA_ENDERECO_001` |
| `model/Endereco.java` | `IFXTB003_ENDERECO`, coluna `UF CHAR(2)`, tamanhos ajustados |
| `model/Renda.java` | `IFXTB004_RENDAS`, `FK_RENDAS_PESSOA_001`, unique pessoa/mês/ano |
| `dto/EnderecoRequest.java`, `dto/EnderecoResponse.java` | campo `uf` |
| `service/PessoaService.java` | lê `request.uf()` |
| `test/TestTablePrefixNamingStrategy.java` | no perfil de teste, troca `IFXTB` pelas tabelas `IFXTT` |
| `application.properties` | `%test` aponta para o H2 físico, usuário `sa`, senha vazia, schema `IFX`, `schema-management.strategy=none` |

### Scripts SQL (`src/main/resources/db/manual`)

| Script | Função |
|---|---|
| `V001__migrate_ifx.sql` | renomeia fontes para `MIG_*`, cria tabelas `IFXTB`, copia e consolida dados |
| `V001__validate_ifx.sql` | contagens, órfãos, duplicidades e FKs |
| `V002__drop_ifx_legacy.sql` | remove `MIG_*` e tabelas auxiliares (destrutivo; só após validação) |
| `V003__standardize_test_fks.sql` | renomeia as FKs das tabelas `TEST_*` |
| `INVENTARIO_H2.md` | inventário final: tabelas, FKs, contagens e dados de teste |

### Testes

| Arquivo | Alteração |
|---|---|
| `IfxTestSchemaResource.java` (novo) | executa `db/test-schema.sql` pelo cliente JDBC antes dos testes |
| `src/test/resources/db/test-schema.sql` (novo) | DDL idempotente das tabelas `IFXTT` |
| `GestaoApiTestBase.java` | usa `uf`; novo teste que rejeita `estado` |
| `GestaoApiTest`, `GestaoApiIT`, `PessoaRepositoryTest`, `RendaRepositoryTest` | usam `IfxTestSchemaResource` |
| testes de DTO/model/naming strategy | ajustados aos novos nomes |

### Documentação

`README.md` e `Arquitetura.md` atualizados.

## 6. Execução no banco H2

| Ordem | Ação | Resultado |
|---|---|---|
| 0 | `BACKUP TO 'C:/Transferencia/H2/gestao-pre-migration-20261228-2124.zip'` | 18.513 bytes no servidor |
| 1 | `V001__migrate_ifx.sql` | aplicado |
| 2 | `V001__validate_ifx.sql` | contagens conferidas, zero órfãos |
| 3 | `V002__drop_ifx_legacy.sql` | fontes legadas removidas |
| 4 | `V003__standardize_test_fks.sql` | FKs de teste renomeadas |

Estado final: 15 tabelas, 12 FKs, todas no padrão, zero órfãos. Dados de
negócio: 4 cargos e 2 pessoas (as demais tabelas já estavam vazias na origem).

## 7. Validação

- `.\mvnw.cmd -B test`: **43 testes, 0 falhas**, executados no H2 físico após
  as migrations.
- Inventário de leitura confirmou integridade referencial e ausência de FKs
  entre `IFXTB` e `IFXTT`.

## 8. Como executar

```powershell
cd quarkus-primeiro-projeto
.\mvnw.cmd test            # usa o H2 físico (sa / senha vazia), tabelas IFXTT
.\mvnw.cmd quarkus:dev     # requer DB_PASSWORD no ambiente (usuário IFXDBUSR)
```

Os testes gravam dados nas tabelas `IFXTT`. Isso foi autorizado; essas tabelas
serão expurgadas posteriormente.

## 9. Correções posteriores ao commit `65c9971`

- **Bug do H2 2.4.240 em CHECK com `IN`:** as constraints criadas pela V001
  ficaram presas à sessão que executou o DDL; após o fechamento dela, todo
  INSERT em `IFXTB001_PESSOA` (e demais tabelas com CHECK) falhava com
  `Check constraint invalid` / `The database has been closed`. Correção:
  `V004__fix_ifx_check_constraints.sql` + `SHUTDOWN` para reabrir o banco.
  Regra: após qualquer DDL com `CHECK ... IN`, reabrir o banco.
- **ITs gravavam nas tabelas de negócio:** o artefato empacotado ignorava a
  naming strategy de teste. O `pom.xml` ganhou o perfil `it-tabelas-ifxtt`,
  ativado por `-DskipITs=false`, que empacota apontando para as tabelas
  `IFXTT`. O JAR gerado nesse modo não deve ser implantado; para executar a
  aplicação, gere novamente com `.\mvnw.cmd package`.
- Validação: `clean verify -DskipITs=false` com 43 testes + 5 ITs aprovados;
  `IFXTB001_PESSOA` permaneceu com 2 registros.

## 10. Pontos de atenção e pendências

- **Sem entidades/API** para `Empresa`, `Cargo` e `VinculoMembro`: as tabelas
  existem no banco, mas a aplicação ainda expõe somente pessoas, endereços e
  rendas.
- `Pessoa` não mapeia `IC_SEXO`; o banco aplica o padrão `F`.
- `NU_PESSOA` não existe na pessoa consolidada; o vínculo usa `PESSOA_ID`.
- Tabelas legadas `TEST_*` e os registros gravados pelos testes permanecem até
  o expurgo planejado.
- A migração para SQL Server está fora do escopo até segunda ordem.
