# lab-java-domain

Laboratório Java para consulta de informações DNS e WHOIS de domínios.

Conversão do projeto [lab-dotnet-domain](https://github.com/lbulegon/lab-dotnet-domain) para o ecossistema Java, com foco em estudo de Spring Boot, JPA, integrações externas e arquitetura em camadas.

## O que faz

Recebe um domínio (ex.: `example.com`) e retorna:

- Registro A (IP)
- Name servers (NS)
- Organização de hospedagem (WHOIS do IP)
- Cache em MySQL respeitando TTL do registro DNS

## Equivalência .NET → Java

| .NET (lab-dotnet-domain) | Java (lab-java-domain) |
|--------------------------|-------------------------|
| ASP.NET Core MVC + Blazor | Spring MVC + Thymeleaf + JS |
| EF Core + Pomelo MySQL | Spring Data JPA + MySQL |
| DnsClient | dnsjava |
| WhoisClient.NET | Apache Commons Net (WhoisClient) |
| Serilog | SLF4J / Logback (Spring Boot) |
| MSTest + Moq | JUnit 5 + Mockito |

## Stack

- Java 17
- Spring Boot 3.3
- Spring Web, Data JPA, Thymeleaf
- MySQL 8
- dnsjava + commons-net
- JUnit 5 + Mockito

## Pré-requisitos

- [JDK 17+](https://adoptium.net/)
- [Maven 3.9+](https://maven.apache.org/) ou use `./mvnw`
- MySQL local ou remoto

## Configuração

Edite `src/main/resources/application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/domain_lab?createDatabaseIfNotExist=true
    username: root
    password: SUA_SENHA
```

## Executar

```bash
./mvnw spring-boot:run
```

Acesse: http://localhost:8080

API REST: `GET /api/domain/{domainName}`

## Testes

```bash
./mvnw test
```

## Estrutura

```
lab-java-domain/
├── src/main/java/com/novaxis/lab/domain/
│   ├── controller/     # REST + página inicial
│   ├── service/        # DNS, WHOIS, orquestração
│   ├── repository/     # JPA
│   ├── model/          # Entidade Domain
│   ├── dto/            # Respostas e validação
│   └── util/           # DomainValidator
├── src/main/resources/
│   ├── templates/      # UI Thymeleaf
│   └── static/         # CSS + JS
└── src/test/java/      # Testes unitários
```

## Próximos passos (estudo)

- [ ] Extrair interfaces para mock de DNS/WHOIS (como no lab .NET)
- [ ] DTO de resposta enxuto (sem Id/Ttl no frontend)
- [ ] Flyway/Liquibase para migrations
- [ ] Docker Compose (app + MySQL)
- [ ] Observabilidade (Actuator + métricas)

## Licença

Uso pessoal / laboratório novaxis Labs.
