# Spring Java — Criptografia

[![Java 21](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot 3.4.3](https://img.shields.io/badge/Spring_Boot-3.4.3-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)](https://maven.apache.org/)
[![Docker](https://img.shields.io/badge/Docker-Supported-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)

API REST didática desenvolvida com Java 21 e Spring Boot 3.4.3 para demonstrar operações CRUD, persistência com JPA/H2 e proteção de campos sensíveis com criptografia autenticada AES-GCM.

O projeto é voltado a estudo. Não oferece autenticação ou autorização e não deve ser utilizado como serviço de produção sem controles adicionais de segurança.

## Funcionalidades

- Cadastro, consulta, atualização e exclusão de registros sensíveis.
- Criptografia dos campos sensíveis antes da persistência e recuperação dos valores pela API.
- Validação dos dados de entrada com Jakarta Bean Validation.
- Persistência relacional com Spring Data JPA e H2.
- Versionamento do schema com Flyway.
- Documentação interativa da API com Swagger/OpenAPI.
- Verificação de saúde e métricas com Spring Boot Actuator.
- Cache de consultas por identificador, com atualização e invalidação associadas às operações de escrita.

## Tecnologias

| Tecnologia | Utilização |
| --- | --- |
| Java 21 | Linguagem e runtime |
| Spring Boot 3.4.3 | Framework da aplicação |
| Spring Web | API REST |
| Spring Data JPA / Hibernate | Persistência e mapeamento objeto-relacional |
| H2 Database | Banco relacional em memória na configuração padrão |
| Flyway | Migrações versionadas do schema |
| AES-GCM | Criptografia autenticada dos campos sensíveis |
| Jakarta Validation | Validação dos dados de entrada |
| Spring Boot Actuator | Saúde e métricas |
| Springdoc OpenAPI | Documentação Swagger/OpenAPI |
| Maven Wrapper | Build e execução |
| Docker | Empacotamento em container |

## Arquitetura

A aplicação segue uma organização em camadas. O controller recebe as requisições HTTP e delega as operações ao serviço; o serviço concentra as regras de aplicação, utiliza o repositório JPA para acesso aos dados e trabalha com DTOs para entrada e saída.

```text
Cliente HTTP
    |
    v
DadosSensivelController
    |
    v
DadosSensivelService
    |                  |
    v                  v
Mapper / DTOs     Repositório JPA
                       |
                       v
                   Banco H2
```

A proteção criptográfica é aplicada aos campos sensíveis no fluxo de persistência. A chave é fornecida externamente por `APP_CRYPTO_KEY`; não deve ser armazenada no código-fonte, versionada ou registrada em logs.

## Pré-requisitos

- JDK 21.
- Maven Wrapper (incluído no repositório).
- OpenSSL para gerar uma chave de criptografia.
- Docker, somente se desejar executar a aplicação em container.

## Configuração

A configuração padrão utiliza H2 em memória:

- URL JDBC: `jdbc:h2:mem:testdb`.
- Console H2: habilitado em `/h2-console`.
- Porta HTTP padrão: `8080`.
- Chave criptográfica: variável de ambiente `APP_CRYPTO_KEY`.

Gere uma chave AES-256 aleatória, codificada em Base64:

```bash
export APP_CRYPTO_KEY="$(openssl rand -base64 32)"
```

No PowerShell:

```powershell
$env:APP_CRYPTO_KEY = (openssl rand -base64 32).Trim()
```

A aplicação espera uma chave Base64 correspondente a 32 bytes. Preserve a mesma chave quando precisar descriptografar dados que tenham sido mantidos em um armazenamento persistente. **A configuração padrão usa H2 em memória: os registros desse banco são perdidos quando a aplicação é encerrada.** Manter a chave não torna os dados do H2 em memória persistentes.

Nunca publique a chave, inclua-a em commits ou a exponha em logs. Não utilize dados reais ou credenciais nos exemplos e testes.

### Principais propriedades

| Propriedade / variável | Finalidade |
| --- | --- |
| `spring.datasource.url` | URL JDBC do banco H2 |
| `spring.h2.console.enabled` | Habilita o console do H2 |
| `spring.h2.console.path` | Caminho do console do H2 |
| `spring.jpa.hibernate.ddl-auto` | Estratégia de gerenciamento do schema pelo Hibernate |
| `app.crypto.key` / `APP_CRYPTO_KEY` | Chave AES-256 em Base64, fornecida externamente |
| `management.endpoints.web.exposure.include` | Endpoints Actuator expostos; a configuração atual inclui `health` e `metrics` |

## Obter e executar

Clone o repositório:

```bash
git clone https://github.com/bispobr/Spring-java-criptografia.git
cd Spring-java-criptografia
```

Configure `APP_CRYPTO_KEY` conforme a seção anterior e inicie a aplicação:

Linux/macOS:

```bash
bash ./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

## API REST

Todos os endpoints utilizam o prefixo `/dados-sensivel`.

| Método | Endpoint | Descrição | Respostas principais |
| --- | --- | --- | --- |
| POST | `/dados-sensivel` | Cadastra um registro | `201 Created`; `400 Bad Request` para entrada inválida |
| GET | `/dados-sensivel` | Lista os registros | `200 OK` |
| GET | `/dados-sensivel/{id}` | Consulta um registro | `200 OK`; `404 Not Found` |
| PUT | `/dados-sensivel/{id}` | Atualiza um registro | `200 OK`; `404 Not Found`; `400 Bad Request` para entrada inválida |
| DELETE | `/dados-sensivel/{id}` | Exclui um registro | `200 OK`; `404 Not Found` quando não localizado |

### Corpo da requisição

POST e PUT recebem um objeto JSON com os seguintes campos:

| Campo | Tipo | Regra de validação |
| --- | --- | --- |
| `usuarioDocumento` | string | Obrigatório, não pode ser vazio e aceita até 353 caracteres |
| `creditoCardToken` | string | Obrigatório, não pode ser vazio e aceita até 353 caracteres |
| `valor` | number | Obrigatório, maior ou igual a zero, até 17 dígitos inteiros e 2 casas decimais |

Exemplo de cadastro com valores inteiramente fictícios:

```http
POST /dados-sensivel
Content-Type: application/json
```

```json
{
  "usuarioDocumento": "DOC-SINTETICO-0001",
  "creditoCardToken": "TOKEN-FICTICIO-ABC123",
  "valor": 125.50
}
```

### Exemplo de resposta

O DTO de resposta contém o identificador e os mesmos três campos de negócio:

```json
{
  "id": 1,
  "usuarioDocumento": "DOC-SINTETICO-0001",
  "creditoCardToken": "TOKEN-FICTICIO-ABC123",
  "valor": 125.50
}
```

O identificador é gerado pela persistência; o valor `1` acima é apenas ilustrativo. A resposta de DELETE não possui corpo. Para um identificador inexistente, a consulta e a atualização retornam `404`; a validação de entrada inválida retorna `400`.

## Documentação interativa

Com a aplicação em execução:

- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)
- Especificação OpenAPI: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

## Console H2 e observabilidade

- Console H2: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
- Saúde Actuator: [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health)
- Métricas Actuator: [http://localhost:8080/actuator/metrics](http://localhost:8080/actuator/metrics)

O endpoint de saúde apresenta o estado de saúde sem detalhes (show-details=never). A configuração padrão expõe os endpoints Actuator `health` e `metrics`; isso não representa uma configuração de observabilidade ou segurança pronta para produção.

## Testes

Execute os testes automatizados:

```bash
bash ./mvnw test
```

A Etapa 06 foi concluída e aprovada em 28/12/2026. Na execução final registrada, `mvnw clean verify` terminou com `BUILD SUCCESS`: 25 testes, zero falhas, zero erros e zero ignorados. A validação funcional e a execução Docker também foram aprovadas; o relatório de validação do repositório de governança contém o detalhamento das evidências.

Este resultado é uma evidência da execução registrada na Etapa 06, não uma garantia de que testes tenham sido executados no momento desta revisão documental.

## Docker

O Dockerfile utiliza a imagem base `eclipse-temurin:21-jre` e espera encontrar o JAR gerado pelo Maven em `target/criptografia-0.0.1-SNAPSHOT.jar`.

Gere o artefato e construa a imagem:

```bash
bash ./mvnw clean package
docker build -t criptografia .
```

Execute o container fornecendo a chave por variável de ambiente:

```bash
docker run --rm -p 8080:8080 -e APP_CRYPTO_KEY="$APP_CRYPTO_KEY" criptografia
```

O container expõe a porta `8080`. O comando pressupõe que `APP_CRYPTO_KEY` já esteja definida no ambiente do host.

## Limitações e segurança

- Projeto didático, sem autenticação ou autorização.
- H2 em memória é utilizado na configuração padrão; os dados não sobrevivem ao encerramento da aplicação.
- O console H2 e os endpoints Actuator configurados devem ser avaliados e protegidos antes de qualquer exposição fora de ambiente local.
- A chave criptográfica é uma configuração externa obrigatória e deve ser gerenciada por mecanismo seguro de segredos.
- Os exemplos deste README utilizam exclusivamente valores fictícios. Não envie documentos, dados de cartão, tokens reais ou outras informações pessoais.
- A validação realizada não constitui certificação de segurança nem recomendação de uso em produção.

## Status

Projeto de estudo para demonstrar uma API REST com Spring Boot, persistência relacional e criptografia autenticada de dados sensíveis.
