# Scheduler Service

## Visão Geral

O Scheduler Service é uma aplicação Java baseada em Spring Boot, responsável por gerenciar e executar tarefas agendadas de forma confiável e rastreável. O serviço foi projetado para ser escalável, resiliente e facilmente integrável a outros sistemas, seguindo boas práticas de arquitetura e engenharia de software.

## Principais Funcionalidades
- **Criação de agendamentos** via API REST
- **Execução manual de tarefas agendadas**
- **Persistência de execuções** com status e histórico
- **Monitoramento e rastreamento** de execuções (OpenTelemetry)
- **Tratamento global de exceções**
- **Migrações de banco de dados** automatizadas (Flyway)

## Arquitetura
- **Spring Boot 3.2+**
- **Java 21**
- **Banco de dados PostgreSQL**
- **Flyway** para migrações
- **OpenTelemetry** para observabilidade
- **MapStruct** para mapeamento de objetos

### Estrutura de Pastas
```
src/main/java/com/globo/scheduler/
├── config/           # Configurações (RestTemplate, OpenTelemetry)
├── controller/       # Controllers REST
├── domain/           # Entidades de negócio
├── dto/              # DTOs de entrada/saída
├── exception/        # Tratamento de exceções
├── mapper/           # MapStruct mappers
├── repository/       # Repositórios JPA
├── service/          # Serviços de negócio
```

## Como Executar

### Pré-requisitos
- Java 21+
- Maven 3.8+
- PostgreSQL

### Passos
1. Configure o banco de dados no arquivo `application.yaml`.
2. Execute as migrações com o Flyway (automaticamente ao iniciar).
3. Rode a aplicação:
   ```bash
   ./mvnw spring-boot:run
   ```

## Endpoints Principais

- `POST /schedulers` — Criação de agendamento
- `POST /schedulers/{id}/execute` — Execução manual de tarefa agendada

> **Nota:** No momento, não há endpoint GET implementado para consulta por ID.
## Observabilidade
- Integração com OpenTelemetry para rastreamento distribuído
- Logs estruturados com SLF4J

## Migrações de Banco
- Scripts em `src/main/resources/db/migration/`
- Gerenciadas automaticamente pelo Flyway

## Testes
- Testes unitários e de integração em `src/test/java/com/globo/scheduler/`
- Para rodar:
   ```bash
   ./mvnw test
   ```

## Contribuição
1. Fork o repositório
2. Crie uma branch (`feature/nome-da-feature`)
3. Faça o commit das alterações
4. Abra um Pull Request

## Contato
Dúvidas ou sugestões? Entre em contato com o time de engenharia.

---

**Globo - Scheduler Service**
