---
name: super-memoria
description: Mantém e aplica preferências persistentes configuradas pelo usuário para este projeto, usando .github/copilot-instructions.md como fonte única.
---

# Super memória do projeto

Use esta skill ao consultar, adicionar, alterar ou remover uma preferência persistente. Aplique as preferências pertinentes em cada interação, mesmo quando o usuário não mencionar esta skill.

## Fonte única

Use `.github/copilot-instructions.md` como fonte única das preferências persistentes deste projeto.

## Manutenção das preferências

- Só registre uma preferência quando o usuário pedir explicitamente que ela seja mantida como padrão.
- Ao adicionar, alterar ou remover uma preferência, atualize `.github/copilot-instructions.md`. Não mantenha cópias divergentes em outros arquivos.
- Preserve as preferências existentes que não forem afetadas pela alteração.
- Interprete cada preferência de forma consistente e respeite o escopo definido pelo usuário.
- Se uma nova preferência entrar em conflito com outra ou tiver escopo ambíguo, peça esclarecimento em português antes de alterar a configuração.
- Não trate informações da conversa, suposições ou detalhes temporários da tarefa como preferências persistentes.
