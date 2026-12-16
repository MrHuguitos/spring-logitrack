# Spring LogiTrack

API RESTful para gerenciamento de frota, controle de ordens de manutenção e geração de indicadores operacionais e financeiros. A aplicação implementa autenticação stateless via JWT, hashing de senhas com Argon2, controle de acesso baseado em perfis (`ADMIN` e `OPERADOR`) e consultas analíticas processadas diretamente por funções no PostgreSQL.

## Índice

- [Funcionalidades](#funcionalidades)
- [Tecnologias](#tecnologias)
- [Estrutura do Projeto](#estrutura-do-projeto)
- [Pré-requisitos](#pré-requisitos)
- [Configuração do Banco de Dados](#configuração-do-banco-de-dados)
- [Variáveis de Ambiente](#variáveis-de-ambiente)
- [Executando a Aplicação](#executando-a-aplicação)
- [Credenciais de Acesso Inicial](#credenciais-de-acesso-inicial)
- [Documentação da API](#documentação-da-api)
- [Testes](#testes)

---

## Funcionalidades

### Autenticação e Controle de Acesso
- Cadastro de novos usuários (`OPERADOR`) e autenticação via e-mail e senha.
- Armazenamento seguro de credenciais utilizando **Argon2**.
- Autenticação stateless com tokens **JWT** (expiração de 1 hora).
- Autorização granular por perfil de acesso (`ADMIN` e `OPERADOR`).

### Gestão de Frota e Manutenções
- Listagem e cadastro de veículos (`LEVE` e `PESADO`).
- Ciclo completo (CRUD) de ordens de manutenção vinculadas aos veículos, com controle de status (`PENDENTE`, `EM_REALIZACAO` e `CONCLUIDA`) e custos estimados.

### Dashboard Analítico (Exclusivo `ADMIN`)
Indicadores consolidados via funções nativas no PostgreSQL:
- **Quilometragem percorrida:** total geral da frota ou filtrada por veículo específico.
- **Volume de viagens:** distribuição de viagens por categoria.
- **Cronograma preventivo/corretivo:** listagem das próximas manutenções programadas.
- **Ranking de utilização:** veículos mais utilizados na operação.
- **Projeção financeira:** estimativa de custos de manutenção para o mês vigente.

---

## Tecnologias

| Categoria | Tecnologias |
|---|---|
| **Linguagem & Core** | Java 25, Spring Boot 4.2 |
| **Segurança** | Spring Security, JWT (JJWT), Argon2 |
| **Persistência** | Spring Data JPA, Hibernate (`ddl-auto=validate`), PostgreSQL (Neon) |
| **Validação & Web** | Spring Validation, Spring Web (REST) |
| **Build & Deploy** | Maven (Maven Wrapper), Docker, Render |

---

## Estrutura do Projeto

```text
spring-logitrack/
├── src/
│   ├── main/
│   │   ├── java/br/com/logap/logitrack/
│   │   │   ├── config/          # Inicialização de dados (conta administrativa)
│   │   │   ├── controller/      # Controladores e endpoints REST
│   │   │   ├── dto/             # Objetos de transferência de dados (Request/Response)
│   │   │   ├── exception/       # Tratamento global de exceções e respostas de erro
│   │   │   ├── model/           # Entidades JPA e enumerações de domínio
│   │   │   ├── repository/      # Repositórios JPA e chamadas às funções SQL
│   │   │   ├── security/        # Filtros JWT, provedor de tokens e regras do Spring Security
│   │   │   └── service/         # Regras de negócio da aplicação
│   │   └── resources/           # Arquivos de configuração (application.properties / .yml)
│   └── test/                    # Testes automatizados
├── Dockerfile                   # Empacotamento da aplicação em contêiner
├── pom.xml                      # Dependências e configuração do Maven
└── script.sql                   # DDL das tabelas, funções analíticas e carga inicial
```

---

## Pré-requisitos

- **JDK 25** instalado e configurado no `PATH`
- **PostgreSQL 15+** (local ou instância em nuvem, como o [Neon](https://neon.tech/))
- **Maven 3.9+** (opcional, pois o projeto inclui o Maven Wrapper `./mvnw` / `mvnw.cmd`)
- **Docker** (opcional, para execução em contêiner)

---

## Configuração do Banco de Dados

> **Importante:** A propriedade `spring.jpa.hibernate.ddl-auto` está configurada como `validate`. Portanto, o banco de dados **deve existir e estar previamente estruturado** antes de iniciar a aplicação.

1. Crie um banco de dados PostgreSQL (por exemplo, `logitrack`) localmente ou provisione uma instância gratuita no [Neon](https://neon.tech/).
2. Execute o arquivo `script.sql` localizado na raiz do repositório para criar as tabelas (`usuarios`, `veiculos`, `viagens` e `manutencoes`), as funções analíticas do dashboard e os registros iniciais:

```bash
psql "postgresql://USUARIO:SENHA@HOST:5432/BASE" -f script.sql
```

*(Caso utilize o Neon em nuvem, inclua `?sslmode=require` ao final da string de conexão.)*

---

## Variáveis de Ambiente

A API está preparada para execução em nuvem (hospedada no [Render](https://render.com/) com banco no Neon) e lê suas configurações a partir das seguintes variáveis de ambiente:

| Variável | Obrigatória | Descrição | Exemplo |
|---|---|---|---|
| `SPRING_DATASOURCE_URL` | Sim | URL JDBC de conexão com o PostgreSQL | `jdbc:postgresql://localhost:5432/logitrack` |
| `SPRING_DATASOURCE_USERNAME` | Sim | Usuário do banco de dados | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Sim | Senha do banco de dados | `sua_senha` |
| `SPRING_JWT_SECRET` | Sim | Chave secreta para assinatura JWT (mínimo de 32 caracteres) | `uma-chave-secreta-longa-e-aleatoria` |
| `PORT` | Não | Porta HTTP do servidor (padrão: `8080`) | `8080` |

### Definindo as variáveis no terminal

**Linux / macOS:**
```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/logitrack"
export SPRING_DATASOURCE_USERNAME="postgres"
export SPRING_DATASOURCE_PASSWORD="sua_senha"
export SPRING_JWT_SECRET="uma-chave-secreta-longa-e-aleatoria-com-32-chars"
```

**Windows (PowerShell):**
```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/logitrack"
$env:SPRING_DATASOURCE_USERNAME="postgres"
$env:SPRING_DATASOURCE_PASSWORD="sua_senha"
$env:SPRING_JWT_SECRET="uma-chave-secreta-longa-e-aleatoria-com-32-chars"
```

---

## Executando a Aplicação

### Opção 1: Execução Local com Maven Wrapper

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd spring-boot:run
```

A API estará disponível em `http://localhost:8080`.

### Opção 2: Execução via Docker

1. Gere a imagem Docker:
```bash
docker build -t spring-logitrack .
```

2. Inicie o contêiner informando as variáveis de ambiente:
```bash
docker run --rm \
  -p 8080:8080 \
  -e SPRING_DATASOURCE_URL="jdbc:postgresql://HOST_DOCKER:5432/logitrack" \
  -e SPRING_DATASOURCE_USERNAME="postgres" \
  -e SPRING_DATASOURCE_PASSWORD="sua_senha" \
  -e SPRING_JWT_SECRET="uma-chave-secreta-longa-e-aleatoria-com-32-chars" \
  spring-logitrack
```

---

## Credenciais de Acesso Inicial

Na inicialização da aplicação, o componente `DataInitializer` verifica a existência de um usuário administrador e, caso não exista, cria automaticamente a conta padrão:

- **E-mail:** `admin@logitrack.com`
- **Senha:** `Admin@123`
- **Perfil:** `ADMIN`

> **Nota:** Novos cadastros realizados pela rota pública `/api/auth/signup` recebem o perfil padrão `OPERADOR`. Em ambientes de produção, altere a senha padrão imediatamente.

---

## Documentação da API

Para acessar as rotas protegidas, envie o token JWT retornado no login através do cabeçalho HTTP `Authorization`:

```http
Authorization: Bearer SEU_TOKEN_JWT
```

### Matriz de Permissões

- **Público:** acessível sem token JWT.
- **Autenticado:** acessível por usuários com perfil `OPERADOR` ou `ADMIN`.
- **`ADMIN`:** restrito a usuários com perfil administrador.

---

### 1. Autenticação

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/api/auth/signup` | Público | Registra um novo usuário (`OPERADOR`) |
| `POST` | `/api/auth/login` | Público | Autentica o usuário e retorna o token JWT |

**Exemplo de requisição — Cadastro (`POST /api/auth/signup`):**
```json
{
  "nome": "Maria Silva",
  "email": "maria@example.com",
  "senha": "SenhaSegura123"
}
```

**Exemplo de requisição — Login (`POST /api/auth/login`):**
```json
{
  "email": "admin@logitrack.com",
  "senha": "Admin@123"
}
```

- **Respostas esperadas:** `200 OK` / `201 Created` (retorna o token JWT e os dados do usuário), `400 Bad Request` (dados inválidos) ou `401 Unauthorized` (credenciais incorretas).

---

### 2. Veículos

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/api/veiculos` | Autenticado | Lista todos os veículos cadastrados |
| `POST` | `/api/veiculos` | `ADMIN` | Cadastra um novo veículo na frota |

**Exemplo de requisição (`POST /api/veiculos`):**
```json
{
  "placa": "ABC1D23",
  "modelo": "Fiorino",
  "tipo": "LEVE",
  "ano": 2026
}
```

- **Valores aceitos para `tipo`:** `LEVE`, `PESADO`.
- **Respostas esperadas:** `200 OK` / `201 Created`, `400 Bad Request` (validação ou placa duplicada), `403 Forbidden` (perfil sem permissão).

---

### 3. Manutenções

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/api/manutencoes` | Autenticado | Lista todas as ordens de manutenção |
| `GET` | `/api/manutencoes/{id}` | Autenticado | Consulta os detalhes de uma manutenção pelo ID |
| `POST` | `/api/manutencoes` | Autenticado | Registra uma nova ordem de manutenção |
| `PUT` | `/api/manutencoes/{id}` | `ADMIN` | Atualiza os dados ou status de uma manutenção |
| `DELETE` | `/api/manutencoes/{id}` | `ADMIN` | Remove uma ordem de manutenção |

**Exemplo de requisição (`POST /api/manutencoes` ou `PUT /api/manutencoes/{id}`):**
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

- **Valores aceitos para `status`:** `PENDENTE`, `EM_REALIZACAO`, `CONCLUIDA`.
- **Respostas esperadas:** `200 OK`, `201 Created`, `204 No Content` (exclusão), `400 Bad Request`, `403 Forbidden`, `404 Not Found` (veículo ou manutenção inexistente).

---

### 4. Dashboard

| Método | Rota | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/api/dashboard` | `ADMIN` | Retorna todos os indicadores consolidados da frota |
| `GET` | `/api/dashboard?veiculoId=1` | `ADMIN` | Filtra a quilometragem total pelo veículo informado |

- **Parâmetros de consulta:** `veiculoId` *(opcional, inteiro)* — restringe o cálculo de quilometragem total ao veículo correspondente.
- **Respostas esperadas:** `200 OK` (objeto com os indicadores analíticos) ou `403 Forbidden` (acesso negado para perfil `OPERADOR`).

---

## Testes

Para executar a suíte de testes automatizados do projeto:

**Linux / macOS:**
```bash
./mvnw test
```

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd test
```
