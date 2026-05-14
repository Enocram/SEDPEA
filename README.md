# Academic Pipeline Platform — MVP Spring Boot

MVP pequeno, estável e funcional de uma plataforma acadêmica assistida por IA em modo MOCK.

O objetivo deste projeto é entregar uma base limpa para evolução futura, sem arquitetura excessiva e sem recursos complexos neste primeiro momento.

## Funcionalidades implementadas

- Cadastro simples de usuário
- Login e logout com Spring Security
- Sessão web tradicional
- Dashboard com lista de projetos
- CRUD básico de projetos acadêmicos
- Editor com `textarea`
- Autosave básico via JavaScript puro
- Contador de palavras
- Estrutura inicial de prompts em `src/main/resources/prompts`
- Serviço de IA MOCK, sem integração real
- Exportação DOCX simples com Apache POI
- Front-end responsivo com Thymeleaf, HTML, CSS e JavaScript puro
- PWA mínimo com `manifest.json` e `service-worker.js`

## O que NÃO foi implementado neste MVP

- PDF
- Upload de arquivos
- OCR
- Apache Tika
- Embeddings
- Banco vetorial
- RAG
- IA real
- Ollama
- WebSocket
- Workflows complexos
- Sistema offline completo
- Multiagentes
- Análise metodológica automática

## Stack

- Java 21
- Spring Boot 3.5.0
- Spring Web
- Spring Security
- Spring Data JPA
- Thymeleaf
- PostgreSQL
- Maven
- Lombok
- Apache POI para DOCX

## Estrutura principal

```text
src/main/java/com/academicpipeline/platform/
├── config/
├── controllers/
├── dto/
├── entities/
├── exceptions/
├── repositories/
├── security/
├── services/
└── utils/

src/main/resources/
├── prompts/
├── static/
│   ├── css/
│   ├── icons/
│   └── js/
└── templates/
```

## Como abrir no VS Code

1. Instale o Java 21.
2. Instale o Maven.
3. Instale o PostgreSQL.
4. Instale as extensões recomendadas no VS Code:
   - Extension Pack for Java
   - Spring Boot Extension Pack
   - Lombok Annotations Support for VS Code
5. Abra a pasta do projeto no VS Code.
6. Aguarde o Java Language Server importar o Maven automaticamente.

## Como configurar o PostgreSQL

A aplicação usa PostgreSQL por padrão.

Crie o banco:

```sql
CREATE DATABASE academic_pipeline;
```

Configuração padrão em `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/academic_pipeline
    username: postgres
    password: postgres
```

Você pode sobrescrever com variáveis de ambiente:

```bash
DB_URL=jdbc:postgresql://localhost:5432/academic_pipeline
DB_USERNAME=postgres
DB_PASSWORD=postgres
```

## Como instalar e configurar Lombok

O projeto já possui Lombok no `pom.xml` com:

- dependência `provided`
- `annotationProcessorPaths` no `maven-compiler-plugin`

Mesmo assim, o VS Code precisa reconhecer o processamento de anotações.

### No VS Code

1. Instale a extensão `Lombok Annotations Support for VS Code`.
2. Confirme que está usando Java 21.
3. Abra a paleta de comandos.
4. Execute:

```text
Java: Clean Java Language Server Workspace
```

5. Reinicie o VS Code.

## Como rodar o Maven

Na raiz do projeto:

```bash
mvn clean package
```

Para rodar sem gerar pacote:

```bash
mvn spring-boot:run
```

Depois acesse:

```text
http://localhost:8080
```

## Primeiro uso

1. Acesse `/register`.
2. Crie uma conta.
3. Faça login.
4. Crie um projeto.
5. Edite o texto principal.
6. Use a IA MOCK para validar o fluxo.
7. Exporte para DOCX.

## Fluxo da IA MOCK

A interface `AIService` define o contrato.

A classe `MockAIService` implementa respostas simuladas.

Os prompts ficam em:

```text
src/main/resources/prompts/diagnostico.txt
src/main/resources/prompts/objetivos.txt
```

Para integrar uma IA real no futuro, crie uma nova implementação de `AIService` e mantenha a interface estável.

## Exportação DOCX

A exportação usa Apache POI e gera um DOCX simples com:

- título
- texto principal

Endpoint:

```text
GET /projects/{id}/export-docx
```

## PWA mínimo

Arquivos:

```text
src/main/resources/static/manifest.json
src/main/resources/static/service-worker.js
```

O service worker faz cache básico de páginas e assets principais.

Este MVP não implementa modo offline completo.

## Erros comuns e soluções

### 1. Lombok não gera getters, setters ou builders

Sintomas:

- `getTitle()` não encontrado
- `builder()` não encontrado
- campos aparecem como inexistentes no VS Code

Soluções:

```bash
mvn clean package
```

Depois, no VS Code:

```text
Java: Clean Java Language Server Workspace
```

Também confirme se a extensão Lombok está instalada.

### 2. Maven não encontra Java 21

Sintoma:

```text
release version 21 not supported
```

Solução:

Verifique:

```bash
java -version
mvn -version
```

O Maven precisa apontar para JDK 21, não apenas JRE.

### 3. Erro de conexão com PostgreSQL

Sintoma:

```text
Connection to localhost:5432 refused
```

Soluções:

- Verifique se o PostgreSQL está rodando.
- Confirme usuário e senha.
- Crie o banco `academic_pipeline`.
- Ajuste `DB_URL`, `DB_USERNAME` e `DB_PASSWORD`.

### 4. Java Language Server travado no VS Code

Soluções:

1. Feche o VS Code.
2. Apague a pasta `target`.
3. Reabra o projeto.
4. Rode:

```text
Java: Clean Java Language Server Workspace
```

5. Execute:

```bash
mvn clean package
```

### 5. Dependências não baixam

Soluções:

- Verifique conexão com a internet.
- Limpe dependências corrompidas do Maven, se necessário.
- Rode novamente:

```bash
mvn -U clean package
```

## Observações de arquitetura

Este MVP evita arquitetura gigante de propósito.

A separação atual é suficiente para crescer com segurança:

- Controllers recebem requisições.
- Services concentram regras de negócio.
- Repositories acessam o banco.
- DTOs isolam dados de tela.
- Entities representam persistência.
- Security centraliza login e sessão.
- `AIService` permite trocar MOCK por IA real no futuro.

## Próximos passos recomendados

1. Melhorar validação de formulários.
2. Adicionar testes automatizados.
3. Criar migrations com Flyway.
4. Adicionar perfis `dev`, `test` e `prod`.
5. Implementar IA real em uma nova classe sem quebrar `AIService`.
6. Adicionar PDF apenas depois que o DOCX estiver estável.
