# JavaQuest — Manual do Desenvolvedor

Plataforma web educacional gamificada em estilo **rogue-lite** para o ensino de programação **Java**, estruturada em ciclos de 10 andares com desafios de montagem de blocos de código, sistema de 3 vidas e 3 dicas pedagógicas, checkpoints permanentes (andares 1, 11, 21, 31...), sorteio anti-memorização de variantes e arena 2.5D em tempo real.

- **Manual do Usuário (com capturas de tela):** [`docs/MANUAL_DO_USUARIO.md`](./docs/MANUAL_DO_USUARIO.md)
- **Contrato da API REST:** [`frontend/API_CONTRATO.md`](./frontend/API_CONTRATO.md)
- **Guia de Integração Frontend:** [`frontend/INTEGRACAO.md`](./frontend/INTEGRACAO.md)

---

## 1. Arquitetura e Stack Tecnológica

O projeto segue arquitetura cliente-servidor desacoplada com separação em camadas no backend e organização modular `@controllers` / `@services` no frontend:

| Camada | Tecnologias | Responsabilidades |
| --- | --- | --- |
| **Backend (API REST)** | Java 21, Spring Boot 4.2.0, Spring Security OAuth2 Resource Server, Spring JDBC, Bean Validation, SpringDoc OpenAPI 3 | Autenticação stateless via JWT (ES256/RS256) do Supabase Auth, regras de negócio da torre, validação de blocos fora de transação JDBC, rate limiting (RNF-14) e documentação Swagger/OpenAPI. |
| **Banco de Dados & Auth** | Supabase (PostgreSQL + Row-Level Security + Google OAuth 2.0) | Persistência transacional com `set_config('javaquest.player_id', ..., true)`, comandos idempotentes `javaquest.command(...)`, views de métricas com fuso `America/Sao_Paulo` e isolamento RLS por usuário. |
| **Frontend (Plataforma + Arena)** | Next.js 15 (App Router), React 19, TypeScript 5.8, Tailwind CSS 4, Supabase JS | Interface da plataforma (`/login`, `/onboarding`, `/trilha`, `/dicas`, `/praticar`, `/ranking`, `/perfil`) e módulo de gameplay isolado (`/jogar`) com arena 2.5D em HTML5 Canvas e painel retrátil de blocos. |

### Estrutura de Diretórios

```text
JavaQuest/
├── pom.xml                          # Build Maven (Java 21, Spring Boot 4.2, maven-javadoc-plugin)
├── mvnw / mvnw.cmd                  # Maven Wrapper (dispensa instalação global do Maven)
├── .env.example                     # Modelo de variáveis de ambiente do backend
├── docs/
│   ├── MANUAL_DO_USUARIO.md         # Manual do usuário ilustrado
│   └── screenshots/                 # Capturas de tela das interfaces, Swagger e JavaDoc
├── src/
│   ├── main/
│   │   ├── java/com/javaquest/
│   │   │   ├── JavaQuestApplication.java
│   │   │   ├── configuracao/        # Segurança JWT/CORS e OpenAPI/Swagger
│   │   │   ├── controller/          # Controladores REST (/api/v1)
│   │   │   ├── dominio/             # Entidades, enums e records do domínio de combate/trilha
│   │   │   ├── dto/                 # DTOs validados de entrada e resposta padrão de erro
│   │   │   ├── excecao/             # Tratador global (@RestControllerAdvice) e Rate Limit
│   │   │   ├── repository/          # Acesso JDBC + RLS e catálogo no Supabase
│   │   │   ├── seguranca/           # Validação de claims JWT e controlador de rate limiting
│   │   │   └── service/             # Regras de negócio (Combate, Checkpoints, Dicas, Métricas)
│   │   └── resources/
│   │       └── application.yaml     # Configurações Spring Boot, HikariCP, JWT e Swagger
│   └── test/java/com/javaquest/     # Testes unitários, MockMvc e integração Supabase/RLS
└── frontend/
    ├── package.json                 # Scripts Next.js (dev, build, lint, typecheck)
    ├── .env.example                 # Modelo de variáveis de ambiente do frontend
    └── src/
        ├── app/                     # Rotas App Router (/login, /onboarding, /trilha, /jogar, etc.)
        └── modules/
            ├── api/                 # Cliente HTTP REST, Supabase Auth e mapeadores
            ├── platform/            # Telas da plataforma, contexto de conta e serviços
            └── gameplay/            # Arena 2.5D isolada, motor de blocos, HUD e modo Sandbox
```

---

## 2. Pré-requisitos

Antes de iniciar, verifique se o ambiente possui as ferramentas abaixo instaladas:

1. **Java Development Kit (JDK) 21** ou superior (obrigatório para compilação, execução e geração de JavaDoc).
   - Verifique com:
     ```bash
     java -version
     javac -version
     ```
2. **Node.js 18.18+** (recomendado **Node.js 20 LTS** ou **22/24**) e **npm 9+**.
   - Verifique com:
     ```bash
     node -v
     npm -v
     ```
3. **Git** para clonagem do repositório.
4. *(Opcional)* **Maven 3.9+** — o repositório já inclui o Maven Wrapper (`./mvnw` no Linux/macOS e `.\mvnw.cmd` no Windows), portanto não é obrigatório instalar Maven globalmente.
5. **Credenciais do Supabase** (para rodar com banco PostgreSQL e login Google reais):
   - Senha da role de aplicação `javaquest_app` (`JAVAQUEST_DB_PASSWORD`).
   - Chave pública (`publishable key`) do projeto Supabase (`NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY`).
   - *Observação:* Caso queira testar apenas a interface e o motor de blocos localmente sem credenciais do Supabase, o frontend suporta **Modo Sandbox** automático (veja a Seção 3.2).

---

## 3. Instalação e Configuração das Variáveis de Ambiente

### 3.1 Clonar o repositório

```bash
git clone https://github.com/JavaQuest-V1/JavaQuest.git
cd JavaQuest
git checkout dev
```

### 3.2 Configurar o Backend (`.env`)

Na raiz do projeto (`JavaQuest/`), crie o arquivo `.env` a partir do modelo `.env.example` (o arquivo `.env` já está listado no `.gitignore` e nunca deve ser versionado):

**Linux / macOS:**
```bash
cp .env.example .env
```

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

Abra o arquivo `.env` e preencha os valores conforme a tabela abaixo:

| Variável | Obrigatória | Descrição |
| --- | --- | --- |
| `JAVAQUEST_DB_URL` | Sim | URL JDBC PostgreSQL do Supabase (com `sslmode=require&prepareThreshold=0`). Caso sua rede não tenha suporte a IPv6, utilize o endereço do **Session Pooler IPv4** do Supabase. |
| `JAVAQUEST_DB_USERNAME` | Sim | Role de privilégio mínimo da aplicação no PostgreSQL (padrão: `javaquest_app`). |
| `JAVAQUEST_DB_PASSWORD` | Sim | Senha da role `javaquest_app` no Supabase. |
| `JAVAQUEST_SUPABASE_ISSUER_URI` | Sim | Emissor (`iss`) dos tokens JWT do Supabase Auth (`https://<projeto>.supabase.co/auth/v1`). |
| `JAVAQUEST_SUPABASE_JWKS_URI` | Sim | Endpoint JWKS público para validação de assinatura ES256/RS256 (`.../auth/v1/.well-known/jwks.json`). |
| `JAVAQUEST_CORS_ORIGINS` | Sim | Origens permitidas no CORS separadas por vírgula (padrão local: `http://localhost:3000`). |
| `JAVAQUEST_EXIGIR_PROVEDOR_GOOGLE` | Opcional | Exige `app_metadata.provider = google` no JWT (padrão: `true`). |

O Spring Boot carrega o arquivo `.env` automaticamente na inicialização via `spring.config.import: optional:file:.env[.properties]` definido em `src/main/resources/application.yaml`.

### 3.3 Configurar o Frontend (`frontend/.env.local`)

Entre na pasta `frontend/` e copie o arquivo de exemplo:

**Linux / macOS:**
```bash
cd frontend
cp .env.example .env.local
```

**Windows (PowerShell):**
```powershell
Set-Location frontend
Copy-Item .env.example .env.local
```

Configure as variáveis em `frontend/.env.local`:

| Variável | Descrição |
| --- | --- |
| `NEXT_PUBLIC_API_URL` | URL base do backend Spring Boot (ex.: `http://localhost:8080`). **Se ficar vazia ou omitida, o frontend ativa automaticamente o Modo Sandbox local** (sem depender de backend nem Supabase). |
| `NEXT_PUBLIC_SUPABASE_URL` | URL do projeto Supabase Auth (`https://<projeto>.supabase.co`). |
| `NEXT_PUBLIC_SUPABASE_PUBLISHABLE_KEY` | Chave pública (*publishable key*) disponível em *Supabase Dashboard → Project Settings → API*. |

> **Configuração do OAuth Google no Supabase:** em *Authentication → URL Configuration*, certifique-se de que `http://localhost:3000/login` esteja incluída em **Redirect URLs** e que o provedor **Google** esteja habilitado.

---

## 4. Como Rodar o Projeto

Execute o **Backend** e o **Frontend** em dois terminais separados.

### 4.1 Subir o Backend (Spring Boot — Porta `8080`)

**Linux / macOS:**
```bash
./mvnw spring-boot:run
```

**Windows (PowerShell):**
```powershell
# Caso o JAVA_HOME padrão não aponte para o JDK 21, defina antes:
# $env:JAVA_HOME = "C:\Caminho\Para\Seu\jdk-21"
.\mvnw.cmd spring-boot:run
```

Após a mensagem `Started JavaQuestApplication`, valide se a API está online:

- **Health Check público:** [`http://localhost:8080/api/v1/saude`](http://localhost:8080/api/v1/saude)
  - Retorno esperado (HTTP 200): `{"status":"ONLINE","aplicacao":"JavaQuest","instanteServidor":"..."}`
- **Documentação Interativa Swagger/OpenAPI:** [`http://localhost:8080/swagger-ui.html`](http://localhost:8080/swagger-ui.html)

### 4.2 Subir o Frontend (Next.js — Porta `3000`)

Em um segundo terminal, na pasta `frontend/`:

```bash
cd frontend
npm install
npm run dev
```

Acesse a aplicação no navegador em: **[`http://localhost:3000`](http://localhost:3000)**

> **Dica para demonstração offline (Modo Sandbox):** para explorar todas as telas (`/login`, `/onboarding`, `/trilha`, `/jogar`, `/dicas`, `/praticar`, `/ranking`, `/perfil`) sem precisar de credenciais externas, deixe `NEXT_PUBLIC_API_URL` comentado ou vazio no `frontend/.env.local` e reinicie `npm run dev`.

---

## 5. Como Executar os Testes e Verificações

### 5.1 Backend — Testes Unitários e de Controladores REST (Offline)

Executa toda a suíte de testes unitários (regras de validação em blocos, sorteio anti-memorização, checkpoints, métricas, segurança JWT, rate limiting e testes MockMvc dos controladores REST), sem necessidade de conexão externa com o Supabase:

**Linux / macOS:**
```bash
./mvnw test -Dtest='!*IntegrationTest'
```

**Windows (PowerShell):**
```powershell
.\mvnw.cmd test '-Dtest=!*IntegrationTest'
```

### 5.2 Backend — Suíte Completa com Testes de Integração Supabase/RLS

Requer `JAVAQUEST_DB_PASSWORD` válido configurado no arquivo `.env` e acesso de rede ao PostgreSQL do Supabase (valida role `javaquest_app` sem bypass de RLS, leitura real do catálogo e limpeza de contexto no pool HikariCP):

**Linux / macOS:**
```bash
./mvnw test
```

**Windows (PowerShell):**
```powershell
.\mvnw.cmd test
```

### 5.3 Frontend — Verificação de Tipos, Lint e Build de Produção

Na pasta `frontend/`:

```bash
npm run typecheck   # Verificação estática TypeScript (tsc --noEmit)
npm run lint        # Verificação ESLint (regras Next.js / React)
npm run build       # Build otimizado de produção
```

---

## 6. Como Gerar a Documentação JavaDoc

Todas as **68 classes, interfaces, enums e records públicos** do pacote `com.javaquest` estão documentados com JavaDoc em português (incluindo construtores, métodos públicos, parâmetros `@param`, retornos `@return` e exceções `@throws`). O `maven-javadoc-plugin` está configurado no `pom.xml` com UTF-8, `locale` `pt_BR` e `failOnError=true`.

Para gerar a documentação HTML:

**Linux / macOS:**
```bash
./mvnw javadoc:javadoc
```

**Windows (PowerShell):**
```powershell
.\mvnw.cmd javadoc:javadoc
```

*(Caso tenha o Maven instalado globalmente no PATH, `mvn javadoc:javadoc` também funciona de forma idêntica.)*

Após a execução bem-sucedida (`BUILD SUCCESS` sem erros), abra a página principal gerada no navegador:

```text
target/reports/apidocs/index.html
```

---

## 7. Mapa Resumido de Endpoints da API (`/api/v1`)

Todas as rotas abaixo — exceto `/api/v1/saude` e `/swagger-ui/**` — exigem cabeçalho `Authorization: Bearer <access_token_jwt>`. Operações mutáveis aceitam `Idempotency-Key: <UUID>` para retentativas seguras.

| Grupo | Método e Rota | Descrição |
| --- | --- | --- |
| **Autenticação** | `GET /api/v1/saude` | Health check público da API |
| | `POST /api/v1/autenticacao/sessao` | Sincroniza login Google, cria perfil/progresso (idempotente) e abre sessão de estudo |
| | `POST /api/v1/autenticacao/logout` | Encerra sessão de estudo e revoga `session_id` do JWT |
| **Jogador e Catálogo** | `GET /api/v1/jogadores/eu` | Retorna perfil completo, progresso e aparência 2D |
| | `POST /api/v1/jogadores/eu/onboarding` | Conclui onboarding (apelido, experiência, canal e armamento inicial) |
| | `PATCH /api/v1/jogadores/eu/apelido` | Atualiza apelido do herói (até 30 caracteres) |
| | `GET /api/v1/catalogo/armamentos` | Lista armamentos 2D ativos (`SWORD` / `STAFF`) |
| | `GET /api/v1/catalogo/aparencia` | Retorna aparência padrão 2D (`HERO_DEFAULT_2D`) |
| **Trilha e Ciclos** | `GET /api/v1/ciclos` | Lista ciclos publicados, andares e checkpoints desbloqueados |
| | `GET /api/v1/tentativas-ciclo/atual` | Retorna tentativa de ciclo aberta (`PREPARING`/`ACTIVE`) ou HTTP 204 |
| | `POST /api/v1/tentativas-ciclo` | Prepara nova run (`PREPARING`) com 3 vidas e 3 dicas |
| | `PATCH /api/v1/tentativas-ciclo/{id}/armamento` | Troca Espada/Cajado antes de iniciar o 1º andar da run |
| | `POST /api/v1/tentativas-ciclo/{id}/abandonar` | Encerra run aberta por abandono preservando histórico |
| **Combate e Dicas** | `POST /api/v1/tentativas-ciclo/{id}/andares/iniciar` | Inicia andar atual sorteando variante anti-memorização e blocos embaralhados |
| | `POST /api/v1/tentativas-andar/{id}/submissoes` | Valida blocos enviados, aplica dano/contra-ataque e persiste turno (rate limited) |
| | `POST /api/v1/submissoes/{id}/dica` | Entrega dica pedagógica vinculada à submissão incorreta (até 3 por ciclo) |
| **Métricas e Estudo** | `GET /api/v1/metricas/dashboard` | Dashboard consolidado com ofensiva em `America/Sao_Paulo` e tempo ativo |
| | `GET /api/v1/metricas/historico-ciclos` | Histórico completo de tentativas de ciclo |
| | `POST /api/v1/sessoes-estudo/abrir` | Abre ou recupera sessão única de estudo ativa |
| | `POST /api/v1/sessoes-estudo/{id}/eventos-tempo` | Registra intervalo de tempo ativo (pausa após 300s de inatividade) |
| | `POST /api/v1/sessoes-estudo/{id}/encerrar` | Encerra a sessão de estudo ativa |

---

## 8. Solução de Problemas Comuns (Troubleshooting)

- **Erro `invalid target release: 21` ou `No compiler is provided`:**
  O `JAVA_HOME` está apontando para um JRE ou versão anterior ao Java 21. Configure `JAVA_HOME` para uma instalação válida do **JDK 21** e confirme com `javac -version`.
- **Erro de conexão PostgreSQL (`UnknownHostException` ou timeout na porta 5432):**
  A conexão direta do Supabase usa IPv6. Caso sua rede suporte apenas IPv4, altere `JAVAQUEST_DB_URL` no `.env` para a URL do **Session Pooler (Supavisor)** disponível no painel do Supabase.
- **`FATAL: password authentication failed for user "javaquest_app"`:**
  Verifique se `JAVAQUEST_DB_PASSWORD` no `.env` corresponde à senha vigente da role `javaquest_app` no projeto Supabase.
- **CORS bloqueado no navegador:**
  Verifique se a URL usada pelo frontend (ex.: `http://localhost:3000`) está incluída em `JAVAQUEST_CORS_ORIGINS` no arquivo `.env` do backend.
- **HTTP 401 nos endpoints protegidos:**
  Os endpoints de negócio exigem JWT válido emitido pelo Supabase Auth com provedor Google. No Swagger UI (`/swagger-ui.html`), clique em **Authorize** e informe o `access_token` da sessão autenticada.

---

## 9. Equipe do Projeto (UNIFAN — Aparecida de Goiânia)

- **Iago Expedito** — Diagrama de Casos de Uso, Repositório/Gestão Git, Frontend (`@controllers`/`@services`) e Documentação Técnica/Usuário
- **Kelwin Afonso** — Diagrama de Classes, Planejamento/P.O. e Frontend Next.js (`@controllers`/`@services` e UI System)
- **Marcos Vinicius Leite** — Requisitos Funcionais, UI Kit, Modelagem/Banco Supabase, Controladores REST (`@controllers`), Swagger e Testes de Integração
- **Valdison Junioor** — Requisitos Não Funcionais, Regras de Negócio, Camada `@services` e Apresentação/Live Demo
- **Wilson Dênis** — Requisitos Não Funcionais, Regras de Negócio e Camada `@services` do Backend Java
