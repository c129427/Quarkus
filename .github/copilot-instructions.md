# Instruções do GitHub Copilot

## Preferências persistentes

- Responder sempre em português do Brasil. Preserve nomes de arquivos, classes, APIs e comandos, assim como mensagens originais das ferramentas; explique em português quando necessário.
- Usar Quarkus como framework da aplicação. Não introduzir Spring sem solicitação explícita.
- Usar Java 17 e preservar a estratégia existente de testes:
  - JUnit 5
  - Mockito
  - `@QuarkusTest`
  - RestAssured
  - Uma classe de teste por classe de produção
- Não alterar a estratégia de testes sem solicitação explícita.

## Testes unitários para novas classes

- Sempre que o usuário ou o agente criar uma classe no contexto da tarefa atual, analise a responsabilidade dessa classe.
- Se a classe implementar regras de negócio, como cálculos, decisões ou validações de domínio, crie uma classe de testes unitários correspondente na mesma alteração, seguindo a estrutura, a nomenclatura e o framework de testes do repositório.
- Se os testes correspondentes já existirem, complemente-os em vez de duplicá-los.
- Cubra comportamentos esperados, cenários de erro e casos-limite relevantes. Teste resultados observáveis, não detalhes internos da implementação.
- Se a classe não contiver regras de negócio, não crie testes apenas para cumprir esta instrução.
- Execute os testes relevantes quando possível e informe em português quais foram executados e seus resultados. Se não puder executá-los, explique o motivo.

## Mapas mentais

Ao criar um mapa mental neste projeto, use o padrão abaixo. Adapte a quantidade e os nomes dos blocos ao conteúdo, sem comprometer a precisão nem a legibilidade.

### Prompt reutilizável

> Crie um mapa mental visual para revisão sobre **[TEMA]**, usando somente o conteúdo de **[PASTA OU FONTES]**.
>
> Siga o estilo da referência `01-valores-texto-e-datas/1720992799.webp`: formato horizontal, fundo claro quadriculado, conceito principal central em letras manuscritas sobre uma mancha azul-clara, ramificações com setas orgânicas escuras e tópicos distribuídos ao redor, sem cartões rígidos.
>
> Use títulos manuscritos, texto explicativo simples e legível, destaques coloridos discretos e hierarquia clara. Organize o conteúdo em 6 a 8 blocos quando isso fizer sentido para o tema. Exemplos: conceito, elementos, funcionamento, exemplos, aplicações, vantagens, cuidados e resumo.
>
> Use frases curtas e comparações úteis. Preserve a terminologia original, escreva em português brasileiro e não acrescente informações que não estejam nas fontes.
>
> Entregue o mapa como SVG horizontal, legível em tela e na impressão. Quando o mapa fizer parte do projeto, inclua um link para ele no README da pasta correspondente.