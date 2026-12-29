# Inventário final do schema IFX (H2)

Levantamento somente leitura feito em 2026-12-28 21:35 (-03), após a última
execução dos testes (43 testes aprovados), no servidor
`jdbc:h2:tcp://192.168.18.27:9092/C:/Transferencia/H2/gestao` (H2 2.4.240).

## Scripts aplicados e backup

| Ordem | Item | Resultado |
|---|---|---|
| 0 | `BACKUP TO 'C:/Transferencia/H2/gestao-pre-migration-20261228-2124.zip'` | arquivo presente no servidor, 18.513 bytes |
| 1 | `V001__migrate_ifx.sql` | aplicado |
| 2 | `V001__validate_ifx.sql` | contagens conferidas, zero órfãos |
| 3 | `V002__drop_ifx_legacy.sql` | fontes `MIG_*` e tabelas temporárias removidas |
| 4 | `V003__standardize_test_fks.sql` | quatro FKs de `TEST_*` renomeadas |

## Tabelas e contagens

| Tabela | Grupo | Registros |
|---|---|---|
| `IFXTB001_PESSOA` | negócio | 2 |
| `IFXTB002_EMPRESA` | negócio | 0 |
| `IFXTB003_ENDERECO` | negócio | 0 |
| `IFXTB004_RENDAS` | negócio | 0 |
| `IFXTB005_CARGOS` | negócio | 4 |
| `IFXTB006_VINCULO_MEMBROS` | negócio | 0 |
| `IFXTT002_ENDERECOS` | teste | 0 |
| `IFXTT003_PESSOAS` | teste | 4 |
| `IFXTT004_RENDAS` | teste | 0 |
| `TEST_ACESSO_DBEAVER` | teste legado | 0 |
| `TEST_ENDERECO` | teste legado | 1 |
| `TEST_ENDERECOS` | teste legado | 0 |
| `TEST_PESSOA` | teste legado | 3 |
| `TEST_PESSOAS` | teste legado | 2 |
| `TEST_RENDAS` | teste legado | 0 |

Não há tabelas `MIG*` remanescentes.

## FKs e integridade referencial

| FK | Origem | Destino | Órfãos |
|---|---|---|---|
| `FK_EMPRESA_ENDERECO_001` | `IFXTB002_EMPRESA(ENDERECO_ID)` | `IFXTB003_ENDERECO(ID)` | 0 |
| `FK_PESSOA_ENDERECO_001` | `IFXTB001_PESSOA(ENDERECO_ID)` | `IFXTB003_ENDERECO(ID)` | 0 |
| `FK_RENDAS_PESSOA_001` | `IFXTB004_RENDAS(PESSOA_ID)` | `IFXTB001_PESSOA(ID)` | 0 |
| `FK_VINCULO_CARGO_001` | `IFXTB006_VINCULO_MEMBROS(NU_CARGO)` | `IFXTB005_CARGOS(NU_CARGO)` | 0 |
| `FK_VINCULO_EMPRESA_001` | `IFXTB006_VINCULO_MEMBROS(NU_EMPRESA)` | `IFXTB002_EMPRESA(NU_EMPRESA)` | 0 |
| `FK_VINCULO_PESSOA_001` | `IFXTB006_VINCULO_MEMBROS(PESSOA_ID)` | `IFXTB001_PESSOA(ID)` | 0 |
| `FK_TT_PESSOAS_ENDERECOS_001` | `IFXTT003_PESSOAS(ENDERECO_ID)` | `IFXTT002_ENDERECOS(ID)` | 0 |
| `FK_TT_RENDAS_PESSOAS_001` | `IFXTT004_RENDAS(PESSOA_ID)` | `IFXTT003_PESSOAS(ID)` | 0 |
| `FK_TT_TEST_PESSOA_TEST_ENDERECO_001` | `TEST_PESSOA(ENDERECO_ID)` | `TEST_ENDERECO(ID)` | 0 |
| `FK_TT_TEST_PESSOAS_TEST_ENDERECOS_001` | `TEST_PESSOAS(ENDERECO_ID)` | `TEST_ENDERECOS(ID)` | 0 |
| `FK_TT_TEST_RENDAS_TEST_PESSOAS_001` | `TEST_RENDAS(PESSOA_ID)` | `TEST_PESSOAS(ID)` | 0 |
| `FK_TT_TEST_RENDAS_TEST_PESSOA_001` | `TEST_RENDAS(PESSOA_ID)` | `TEST_PESSOA(ID)` | 0 |

Resumo: 15 tabelas, 12 FKs, todas no padrão de nomenclatura, zero registros
órfãos e nenhuma FK entre tabelas `IFXTB` e `IFXTT` (nem entre `IFXTB` e
`TEST_*`).

## Dados de teste remanescentes

Os registros abaixo foram gravados pelos testes automatizados (CPFs
sintéticos) e permanecem no banco até o expurgo planejado.

`IFXTT003_PESSOAS` (sem endereço; nenhuma renda em `IFXTT004_RENDAS`):

| ID | CPF | Nome | Nascimento | Situação |
|---|---|---|---|---|
| 1 | 42968789805 | Bruna Souza | 1990-01-02 | ATIVA |
| 3 | 79614775351 | Carlos Souza | 1990-01-02 | ATIVA |
| 6 | 89594908815 | Bruna Souza | 1990-01-02 | ATIVA |
| 8 | 64947616156 | Carlos Souza | 1990-01-02 | ATIVA |

Tabelas legadas `TEST_*`:

| Tabela | ID | Conteúdo |
|---|---|---|
| `TEST_ENDERECO` | 1 | Rua das Flores, 10, Apto 2, Centro, Sao Paulo/SP, 01001000 |
| `TEST_PESSOA` | 1 | 64330147475, Bruna Souza, ATIVA, sem endereço |
| `TEST_PESSOA` | 2 | 83185124057, Ana Souza Atualizada, INATIVA, endereço 1 |
| `TEST_PESSOA` | 3 | 36878399742, Carlos Souza, ATIVA, sem endereço |
| `TEST_PESSOAS` | 1 | 28277856415, Bruna Souza, ATIVA, sem endereço |
| `TEST_PESSOAS` | 3 | 98144143604, Carlos Souza, ATIVA, sem endereço |
