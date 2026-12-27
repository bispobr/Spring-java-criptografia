# Spring Java - Criptografia

API REST didática desenvolvida com Java e Spring Boot para demonstrar persistência de dados e criptografia de campos sensíveis.

## Funcionalidades

* Cadastro, consulta, atualização e exclusão de dados sensíveis
* Criptografia autenticada de campos sensíveis durante a persistência
* Documentação da API com Swagger/OpenAPI
* Monitoramento com Spring Boot Actuator
* Métricas da aplicação

## Tecnologias

* Java 21
* Spring Boot
* Spring Web e Spring Data JPA
* H2 Database
* Flyway
* Spring Boot Actuator
* Springdoc OpenAPI
* Maven
* Docker

## Requisitos

* Java 21
* Maven (ou Maven Wrapper)
* OpenSSL para gerar a chave de criptografia
* Docker (opcional)

## Configuração

A aplicação utiliza H2 Database em memória. Os campos sensíveis são protegidos com AES-GCM e dependem de uma chave externa, fornecida pela variável de ambiente `APP_CRYPTO_KEY`.

Gere uma chave AES-256 em Base64:

```bash
export APP_CRYPTO_KEY="$(openssl rand -base64 32)"
```

Mantenha o mesmo valor da chave entre reinicializações quando precisar descriptografar dados persistidos. Não versione, publique ou registre essa chave em arquivos do projeto ou logs. A aplicação não inicia se a chave estiver ausente ou inválida.

Principais configurações:

| Propriedade | Descrição |
| --- | --- |
| `spring.datasource.url` | URL do banco H2 em memória |
| `spring.h2.console.enabled` | Habilita o console do H2 |
| `spring.h2.console.path` | Caminho do console do H2 |
| `spring.jpa.hibernate.ddl-auto` | Estratégia de atualização do schema |
| `APP_CRYPTO_KEY` | Chave AES-256 em Base64, fornecida externamente |

## Executando o projeto

Clone o repositório:

```bash
git clone https://github.com/bispobr/Spring-java-criptografia.git
cd Spring-java-criptografia
```

Configure a chave conforme a seção anterior e execute com Maven:

```bash
bash ./mvnw spring-boot:run
```

No Windows:

```powershell
mvnw.cmd spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

## API

| Operação | Endpoint |
| --- | --- |
| Cadastrar dados sensíveis | `POST /dados-sensivel` |
| Listar dados | `GET /dados-sensivel` |
| Consultar por identificador | `GET /dados-sensivel/{id}` |
| Atualizar dados | `PUT /dados-sensivel/{id}` |
| Excluir dados | `DELETE /dados-sensivel/{id}` |

Os detalhes dos contratos de entrada e saída podem ser consultados na documentação OpenAPI.

## Swagger / OpenAPI

Com a aplicação em execução, acesse `http://localhost:8080/swagger-ui/index.html`.

## H2 Console

O console do H2 está disponível em `http://localhost:8080/h2-console`.

## Actuator

* Saúde: `http://localhost:8080/actuator/health`
* Métricas: `http://localhost:8080/actuator/metrics`

## Docker

Gere o artefato e a imagem:

```bash
bash ./mvnw clean package
docker build -t criptografia .
```

Execute o container repassando a chave por variável de ambiente:

```bash
docker run -p 8080:8080 -e APP_CRYPTO_KEY="$APP_CRYPTO_KEY" criptografia
```

## Testes

Execute os testes com:

```bash
bash ./mvnw test
```

## Status

Projeto de estudo para praticar APIs REST com Spring Boot, persistência com JPA/H2 e criptografia autenticada de dados. Não oferece autenticação ou autorização e não deve ser utilizado como serviço de produção sem controles adicionais de segurança.
