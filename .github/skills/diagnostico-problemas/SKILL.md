---
name: diagnostico-problemas
description: Investiga logs, erros de build e falhas de testes. Use para identificar a causa provável com evidências antes de sugerir ou aplicar uma correção.
---

# Diagnóstico de problemas

## Quando usar

- Quando o usuário trouxer logs, erros de build, exceções ou falhas de testes.
- Quando for necessário localizar a causa de um comportamento inesperado antes de implementar uma correção.

## Como agir

- Examine a mensagem de erro, o stack trace, o teste afetado e os arquivos relacionados.
- Quando possível, reproduza a falha com o comando mais específico já usado no projeto.
- Apresente o diagnóstico nesta ordem: **sintoma → evidências → causa provável → correção proposta → verificação**.
- Diferencie fatos confirmados de hipóteses e indique o que ainda falta verificar.
- Não altere configuração ou dependências nem desative testes só para fazer a falha desaparecer.
- Se a correção for solicitada, aplique a menor mudança que trate a causa sustentada pelas evidências.
- Depois de corrigir, execute novamente a verificação relevante quando possível.
- Não diga que a falha foi resolvida se não conseguiu verificar; informe o comando executado, o resultado real ou o motivo do bloqueio.
- Escreva toda a comunicação com o usuário em português brasileiro, preservando as mensagens originais das ferramentas e explicando seu significado.
- Respeite as preferências persistentes de `.github/copilot-instructions.md`; não altere a estratégia de testes nem introduza Spring sem solicitação explícita.

## O que entregar

- Diagnóstico organizado na ordem **sintoma → evidências → causa provável → correção proposta → verificação**.
- Separação clara entre fatos confirmados, hipóteses e verificações pendentes.
- Se houver correção solicitada: resumo da menor mudança aplicada e resultado real da verificação, incluindo comando e testes executados quando aplicável.
- Se não for possível reproduzir ou verificar: explicação do bloqueio e do que permanece sem confirmação.

