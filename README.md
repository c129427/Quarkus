# Quarkus — Gestão de Empresas e Trabalhadores

Este repositório contém uma aplicação didática Quarkus com uma API REST para
gestão de pessoas, endereços e rendas mensais.

Identidade Maven: `br.com.lza:lza-gestao-api`; pacote Java base: `br.com.lza`.

## Começar

O projeto Maven está em `lza-gestao-api`. Requer JDK 17; o Maven
Wrapper do projeto fornece Maven 3.9.16.

```powershell
Set-Location .\lza-gestao-api
.\mvnw.cmd quarkus:dev
```

Consulte o [README da aplicação](lza-gestao-api/README.md) para os
endpoints, exemplos JSON, comandos de teste e empacotamento.

## Documentação

- [Arquitetura](Arquitetura.md): camadas, domínio, API, persistência e limites.
- [Guia passo a passo em Markdown](lza-gestao-api/src/doc/Guia-Passo-a-Passo.md):
  roteiro de estudo com links para os arquivos versionados.
- [Guia em DOCX](lza-gestao-api/src/doc/Guia-Passo-a-Passo-Quarkus.docx):
  versão formatada com listagens de código conferidas contra as fontes do projeto.
- [Documento mestre](lza-gestao-api/src/doc/Documento-Mestre-do-Projeto.md):
  inventário e contexto de continuidade.
- [Auditoria técnica em DOCX](lza-gestao-api/src/doc/Auditoria-Tecnica-Detalhada.docx):
  avaliação histórica, com escopo e data registrados no próprio documento.

O tutorial e o relatório de auditoria são material de estudo. O relatório não
representa uma análise contínua de segurança nem substitui uma avaliação antes
de implantação.

## Estado atual

A aplicação usa Java 17, Quarkus 3.40.1.1, Maven, Hibernate ORM com Panache e H2.
Autenticação/autorização, paginação e migrações de banco não estão implementadas.
Consulte a documentação da aplicação para os detalhes e ressalvas operacionais.

Os testes que preparam as tabelas IFXTT dependem do servidor H2 em
`192.168.18.27:9092`; se ele estiver inacessível, a execução informa isso
explicitamente. Consulte o README da aplicação para a mensagem e a orientação.
