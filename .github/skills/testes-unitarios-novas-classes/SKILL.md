---
name: testes-unitarios-novas-classes
description: Ao criar classes de produção, avalie se implementam regras de negócio e crie ou complemente testes unitários correspondentes, isolando testes com banco nas tabelas test_* do schema IFX neste projeto.
---

# Testes unitários para novas classes

Siga as instruções de testes unitários para novas classes em `.github/copilot-instructions.md`. Esse arquivo é a fonte de verdade para os padrões persistentes de testes do projeto.

Ative esta skill sempre que o usuário ou o agente criar uma classe durante a tarefa atual. Avalie a responsabilidade da classe e cubra comportamento observável, cenários de erro e casos-limite quando houver regras de negócio. Não crie testes sem propósito para classes que não contenham regras de negócio; complemente testes correspondentes existentes em vez de duplicá-los.

## Isolamento de banco neste projeto

- Sempre que um teste precisar de banco de dados, use o schema `IFX` e tabelas com o prefixo `test_` (por exemplo, `IFX.test_pessoas`).
- A regra vale para testes unitários e de integração, inclusive quando `@QuarkusIntegrationTest` iniciar o aplicativo no perfil `prod`. Configure o processo de teste para acessar tabelas `test_*`; não deixe o teste consultar ou modificar tabelas de produção sem prefixo.
- Crie ou atualize somente tabelas de teste prefixadas. Não apague nem altere tabelas sem o prefixo `test_` ou o schema compartilhado.
- Se não for possível garantir esse isolamento na configuração do teste, informe o bloqueio e peça orientação antes de executar operações contra tabelas sem prefixo.
