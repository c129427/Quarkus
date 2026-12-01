# Quarkus — Gestão de Empresas e Trabalhadores

Este repositório contém uma aplicação didática Quarkus com uma API REST para
gestão de pessoas, endereços e rendas mensais.

## Começar

O projeto Maven está em `quarkus-primeiro-projeto`. Requer JDK 17; o Maven
Wrapper do projeto fornece Maven 3.9.16.

```powershell
Set-Location .\quarkus-primeiro-projeto
.\mvnw.cmd quarkus:dev
```

Consulte o [README da aplicação](quarkus-primeiro-projeto/README.md) para os
endpoints, exemplos JSON, comandos de teste e empacotamento.

## Documentação

- [Arquitetura](Arquitetura.md): camadas, domínio, API, persistência e limites.
- [Guia passo a passo em Markdown](quarkus-primeiro-projeto/src/doc/Guia-Passo-a-Passo.md):
  roteiro de estudo com links para os arquivos versionados.
- [Guia em DOCX](quarkus-primeiro-projeto/src/doc/Guia-Passo-a-Passo-Quarkus.docx):
  versão formatada com listagens de código conferidas contra as fontes do projeto.
- [Documento mestre](quarkus-primeiro-projeto/src/doc/Documento-Mestre-do-Projeto.md):
  inventário e contexto de continuidade.
- [Auditoria técnica em DOCX](quarkus-primeiro-projeto/src/doc/Auditoria-Tecnica-Detalhada.docx):
  avaliação histórica, com escopo e data registrados no próprio documento.

O tutorial e o relatório de auditoria são material de estudo. O relatório não
representa uma análise contínua de segurança nem substitui uma avaliação antes
de implantação.

## Estado atual

A aplicação usa Java 17, Quarkus 3.40.1.1, Maven, Hibernate ORM com Panache e H2.
Autenticação/autorização, paginação e migrações de banco não estão implementadas.
Consulte a documentação da aplicação para os detalhes e ressalvas operacionais.
