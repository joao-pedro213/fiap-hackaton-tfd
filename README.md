# Hackaton FIAP - Tratamento Fora de Domicilio (TFD)

API RESTful para gerenciamento de solicitacoes de Tratamento Fora de Domicilio (TFD) intraestadual, baseada na Portaria No 55/1999. Diferente dos sistemas existentes, que sao centrados na gestao administrativa das secretarias de saude, este projeto centraliza a experiencia no cidadao, permitindo que ele submeta, acompanhe e gerencie suas solicitacoes de forma autonoma, com notificacoes proativas sobre mudancas de status e um modelo hibrido que tambem permite a submissao pela secretaria em nome do paciente.

## Requisitos Minimos

| Componente       | Versao |
|------------------|--------|
| Java (JDK)       | 21     |
| Docker           | 20.10+ |
| Docker Compose   | 2.x    |
| Gradle           | 8.x    |

## Principais Servicos

| Servico                | Porta  | Descricao                                      |
|------------------------|--------|-------------------------------------------------|
| **servico-solicitacao** | 8081   | API principal de gerenciamento de solicitacoes TFD (Spring Boot) |
| **PostgreSQL**          | 5432   | Banco de dados relacional                       |
| **Keycloak**            | 8080   | Provedor de identidade (OAuth2/OIDC), realm `govbr` |
| **Apache Kafka**        | 9092   | Broker de mensagens para eventos de status      |
| **Mailpit**             | 1025 / 8025 | Servidor SMTP de teste e interface web de emails |

## Como Executar

### Com Taskfile (recomendado)

```bash
# Subir todos os containers
task up

# Rebuild do servico
task build
```

### Com Docker Compose

```bash
# Subir a infraestrutura e o servico
docker compose --env-file dev.env up --force-recreate --remove-orphans --detach

# Inicializar topico do Kafka
./init-kafka.sh
```

### Execucao Local (sem Docker para o servico)

```bash
# Subir apenas as dependencias (postgres, keycloak, kafka, mailpit)
# e executar o servico localmente com o perfil local
./gradlew :servico-solicitacao:bootRun
```

### Configuracao do `dev.env`

O arquivo `dev.env` contem as variaveis de ambiente usadas pelo Docker Compose. Existe tambem o `local.env` para execucao local. As principais variaveis sao:

| Variavel | Descricao | Valor padrao |
|---|---|---|
| `KEYCLOAK_USER` | Usuario admin do Keycloak | `admin` |
| `KEYCLOAK_PASSWORD` | Senha admin do Keycloak | `admin` |
| `DB_NAME` | Nome do banco PostgreSQL | `fiap_hackaton_tfd` |
| `DB_USER` | Usuario do banco | `admin` |
| `DB_PASSWORD` | Senha do banco | `admin` |
| `DB_URL` | JDBC URL de conexao | `jdbc:postgresql://postgres:5432/fiap_hackaton_tfd` |
| `JWT_ISSUER_URI` | URI do emissor JWT (Keycloak) | `http://localhost:8080/realms/govbr` |
| `JWT_JWK_SET_URI` | URI do JWK Set (Keycloak) | `http://keycloak:8080/realms/govbr/protocol/openid-connect/certs` |
| `MAIL_HOST` | Host do servidor SMTP | `mailpit` |
| `MAIL_PORT` | Porta do servidor SMTP | `1025` |
| `KAFKA_HOST` | Host do broker Kafka | `broker:9092` |
| `KAFKA_NODE_ID` | ID do node Kafka | `1` |
| `KAFKA_PROCESS_ROLES` | Papeis do processo Kafka | `broker,controller` |
| `KAFKA_LISTENERS` | Listeners do broker | `PLAINTEXT://0.0.0.0:9092,CONTROLLER://0.0.0.0:9093` |
| `KAFKA_ADVERTISED_LISTENERS` | Listeners anunciados externamente | `PLAINTEXT://broker:9092` |
| `KAFKA_CONTROLLER_LISTENER_NAMES` | Nome do listener do controller | `CONTROLLER` |
| `KAFKA_LISTENER_SECURITY_PROTOCOL_MAP` | Mapa de protocolos de seguranca | `CONTROLLER:PLAINTEXT,PLAINTEXT:PLAINTEXT` |
| `KAFKA_CONTROLLER_QUORUM_VOTERS` | Voters do quorum do controller | `1@broker:9093` |
| `KAFKA_NUM_PARTITIONS` | Numero de particoes por topico | `3` |
| `KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR` | Fator de replicacao do topico de offsets | `1` |

## Testes Unitarios

Os testes utilizam **JUnit 5** com **Spring Boot Test**, **Mockito** e banco **H2** em memoria.

```bash
task test
```

Os resultados ficam disponiveis em:

```
servico-solicitacao/build/reports/tests/test/index.html
```

## Cobertura de Codigo

A cobertura e gerada pelo **JaCoCo** (v0.8.13).

```bash
task coverage
```

O relatorio HTML fica disponivel em:

```
servico-solicitacao/build/reports/jacoco/test/html/index.html
```