---
name: contrato-testes-api
description: Revisa contratos HTTP e cria ou atualiza testes de API com RestAssured. Use ao criar, alterar ou revisar endpoints e seus testes.
---

# Contrato e testes de API

## Quando usar

- Ao criar ou alterar endpoints HTTP e seus contratos.
- Ao revisar se a implementação e os testes de API correspondem ao contrato documentado.
- Ao criar ou atualizar testes de API com RestAssured.

## Como agir

- Compare o contrato documentado, quando existir, com a implementação e os testes atuais.
- Se houver divergência, descreva o comportamento esperado e o observado. Não trate automaticamente o comportamento atual como correto.
- Use RestAssured seguindo os padrões dos testes existentes: organização, nomenclatura, dados de teste e configuração.
- Se não houver exemplos ou a dependência estiver ausente, informe isso antes de propor uma mudança no build.
- Conforme o contrato de cada endpoint, verifique status HTTP, campos relevantes do payload, cabeçalhos que façam parte do contrato, validações e formato dos erros.
- Cubra cenários de sucesso e falhas aplicáveis ao endpoint.
- Complemente testes existentes em vez de duplicá-los.
- Não ajuste um teste só para aceitar uma regressão.
- Trate testes de API como complemento, não substituto, dos testes unitários das regras de negócio. Ao criar uma nova classe com lógica de negócio, siga também a regra persistente de testes unitários em `.github/copilot-instructions.md`.
- Preserve a estratégia de testes do projeto: Java 17, JUnit 5, Mockito, `@QuarkusTest`, RestAssured e uma classe de teste por classe de produção. Não a altere sem solicitação explícita.
- Escreva toda a comunicação com o usuário em português brasileiro, preservando nomes técnicos e mensagens originais de ferramentas.

## O que entregar

- Descrição de eventuais diferenças entre o contrato esperado e o comportamento observado.
- Testes criados ou atualizados, organizados conforme os padrões existentes e cobrindo cenários pertinentes.
- Resumo dos cenários cobertos, dos testes executados e de seus resultados.
- Lista do que não foi possível verificar, com o motivo.

