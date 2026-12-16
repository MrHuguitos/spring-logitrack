# Spring LogiTrack

API REST para gerenciamento de veículos e ordens de manutenção de uma frota. O projeto usa autenticação JWT, controle de acesso por perfil e indicadores analíticos fornecidos por funções PostgreSQL.

## Funcionalidades

- Cadastro e autenticação de usuários com senha protegida por Argon2
- Autenticação stateless com JWT
- Perfis `ADMIN` e `OPERADOR`
- Cadastro e consulta de veículos
- Criação, consulta, atualização e exclusão de manutenções
- Dashboard com:
  - quilometragem total ou por veículo
  - volume de viagens por categoria
  - cronograma das próximas manutenções
  - ranking de utilização da frota
  - projeção financeira do mês atual

## Tecnologias

- Java 25
- Spring Boot 4.2
- Spring Security
- Spring Data JPA
- Spring Validation
- JWT (JJWT)
- PostgreSQL
- Maven
- Docker

## Estrutura principal

```text
src/main/java/br/com/logap/logitrack/
├── config/          # Inicialização da conta administrativa
├── controller/      # Endpoints REST
├── dto/             # Contratos de entrada e saída
├── exception/       # Tratamento global de erros
├── model/           # Entidades e enumerações
├── repository/      # Repositórios JPA e consultas SQL
├── security/        # JWT e configuração do Spring Security
└── service/         # Regras de negócio
```

## Pré-requisitos

- JDK 25
- PostgreSQL 15 ou superior
- Maven 3.9+ ou o Maven Wrapper incluso no projeto
- Docker (opcional)

## Configuração do banco

O banco deve ser criado e inicializado antes da aplicação, pois `spring.jpa.hibernate.ddl-auto` está configurado como `validate`.

O banco de dados PostgreSQL utilizado pelo projeto pode ser hospedado no [Neon](https://neon.tech/), permitindo provisionar uma instância em nuvem sem gerenciar um servidor PostgreSQL local. A aplicação se conecta ao Neon por meio da variável `SPRING_DATASOURCE_URL`, como em qualquer outro PostgreSQL.

Execute o arquivo `script.sql` em um banco PostgreSQL:

```bash
psql "postgresql://USUARIO:SENHA@HOST:5432/BASE" -f script.sql
```

O script cria as tabelas `usuarios`, `veiculos`, `viagens` e `manutencoes`, as funções analíticas do dashboard e dados iniciais.

## Configuração da aplicação

A aplicação está hospedada no [Render](https://render.com/). O banco de dados PostgreSQL pode ser hospedado separadamente no Neon.

Defina as seguintes variáveis de ambiente:

| Variável | Descrição |
|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC do PostgreSQL |
| `SPRING_DATASOURCE_USERNAME` | Usuário do banco |
| `SPRING_DATASOURCE_PASSWORD` | Senha do banco |
| `SPRING_JWT_SECRET` | Chave secreta para assinatura dos tokens JWT |
| `PORT` | Porta HTTP opcional; padrão `8080` |

Exemplo de URL JDBC:

```text
jdbc:postgresql://localhost:5432/logitrack
```

Use uma chave JWT longa e aleatória, com pelo menos 32 caracteres. Tokens expiram após uma hora.

No Linux/macOS:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/logitrack"
export SPRING_DATASOURCE_USERNAME="postgres"
export SPRING_DATASOURCE_PASSWORD="sua_senha"
export SPRING_JWT_SECRET="uma-chave-secreta-longa-e-aleatoria"
```

No Windows PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/logitrack"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="sua_senha"
$env:SPRING_JWT_SECRET="uma-chave-secreta-longa-e-aleatoria"
```

## Executando localmente

No Linux/macOS:

```bash
./mvnw spring-boot:run
```

No Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

A API ficará disponível em `http://localhost:8080`.

## Executando com Docker

Crie a imagem:

```bash
docker build -t spring-logitrack .
```

Execute o contêiner:

```bash
docker run --rm \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://HOST_DOCKER:5432/logitrack" \
  -e SPRING_DATASOURCE_USERNAME="postgres" \
  -e SPRING_DATASOURCE_PASSWORD="sua_senha" \
  -e SPRING_JWT_SECRET="uma-chave-secreta-longa-e-aleatoria" \
  spring-logitrack
```

O contêiner expõe a porta `8080`.

## Conta administrativa inicial

Caso ainda não exista, `DataInitializer` cria automaticamente o usuário administrador:

- E-mail: `admin@logitrack.com`
- Senha: `Admin@123`

Altere essa senha em ambientes compartilhados ou de produção.

## API

Envie o token obtido no login no cabeçalho das rotas protegidas:

```http
Authorization: Bearer SEU_TOKEN
```

### Autenticação

| Método | Rota | Acesso |
|---|---|---|
| `POST` | `/api/auth/signup` | Público |
| `POST` | `/api/auth/login` | Público |

Exemplo de cadastro:

```json
{
  "nome": "Maria Silva",
  "email": "maria@example.com",
  "senha": "SenhaSegura123"
}
```

Exemplo de login:

```json
{
  "email": "admin@logitrack.com",
  "senha": "Admin@123"
}
```

A resposta de autenticação contém o token JWT e os dados do usuário.

### Veículos

| Método | Rota | Acesso |
|---|---|---|
| `GET` | `/api/veiculos` | Usuário autenticado |
| `POST` | `/api/veiculos` | `ADMIN` |

Exemplo de veículo:

```json
{
  "placa": "ABC1D23",
  "modelo": "Fiorino",
  "tipo": "LEVE",
  "ano": 2026
}
```

Os tipos válidos são `LEVE` e `PESADO`.

### Manutenções

| Método | Rota | Acesso |
|---|---|---|
| `GET` | `/api/manutencoes` | Usuário autenticado |
| `GET` | `/api/manutencoes/{id}` | Usuário autenticado |
| `POST` | `/api/manutencoes` | Usuário autenticado |
| `PUT` | `/api/manutencoes/{id}` | `ADMIN` |
| `DELETE` | `/api/manutencoes/{id}` | `ADMIN` |

Exemplo de manutenção:

```json
{
  "veiculoId": 1,
  "dataInicio": "2026-12-16",
  "dataFinalizacao": "2026-12-18",
  "tipoServico": "Troca de óleo",
  "custoEstimado": 350.00,
  "status": "PENDENTE"
}
```

Os status válidos são `PENDENTE`, `EM_REALIZACAO` e `CONCLUIDA`.

### Dashboard

| Método | Rota | Acesso |
|---|---|---|
| `GET` | `/api/dashboard` | `ADMIN` |
| `GET` | `/api/dashboard?veiculoId=1` | `ADMIN` |

O parâmetro `veiculoId` é opcional e filtra o total de quilômetros percorridos.

## Testes

Execute os testes com:

```bash
./mvnw test
```

Ou:

```bash
.\mvnw.cmd test
```
