# 🎓 Sistema de Matrículas PUC

> Sistema web para informatizar as matrículas de uma universidade: a secretaria monta o currículo e abre o período, os alunos se matriculam e cancelam, os professores consultam suas turmas e o sistema de cobranças é notificado automaticamente.

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-007ec6?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-Vite-007ec6?style=for-the-badge&logo=react&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white)
![Status](https://img.shields.io/badge/Status-Concluído-success?style=for-the-badge)

---

## 📚 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Regras de Negócio](#-regras-de-negócio)
- [Modelo de Análise](#-modelo-de-análise)
  - [Histórias de Usuário](#histórias-de-usuário)
  - [Diagrama de Casos de Uso](#diagrama-de-casos-de-uso)
- [Projeto Estrutural](#-projeto-estrutural)
  - [Diagrama de Classes](#diagrama-de-classes)
  - [Diagrama de Arquitetura](#diagrama-de-arquitetura)
  - [Diagrama de Sequência (Matrícula)](#diagrama-de-sequência-matrícula)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Instalação e Execução](#-instalação-e-execução)
- [API REST](#-api-rest)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Autores](#-autores)
- [Licença](#-licença)

---

## 📝 Sobre o Projeto

Este projeto foi desenvolvido para a disciplina **Desenvolvimento e Integração de Aplicações Web (DIAW)** do curso de Engenharia de Software da PUC Minas (Laboratório 03).

**O problema:** uma universidade precisa informatizar o processo de matrículas. A secretaria gera o currículo de cada semestre e mantém professores, alunos e disciplinas. Os alunos precisam se matricular dentro de um período definido, respeitando limites de disciplinas e de vagas. Os professores precisam saber quem está em cada turma, e o setor financeiro precisa ser avisado para cobrar o aluno.

**A solução:** uma aplicação com back-end em **Spring Boot**, front-end em **React + Vite** e persistência no **MongoDB Atlas**, com **login obrigatório** (usuário e senha) e três perfis de acesso: **Aluno**, **Professor** e **Secretaria**.

---

## ✨ Funcionalidades Principais

- 🔐 **Autenticação:** login com usuário e senha para todos os perfis (senhas criptografadas com BCrypt).
- 🧑‍🎓 **Aluno:** consulta disciplinas do período aberto, matricula-se (obrigatória ou optativa), cancela matrículas e vê sua cobrança.
- 👩‍🏫 **Professor:** consulta suas disciplinas e a lista de alunos matriculados em cada uma.
- 🏛️ **Secretaria:** CRUD de usuários, cursos e disciplinas; abre e encerra períodos de matrícula.
- 👤 **Perfil:** em qualquer tela, o menu do avatar (canto superior direito) permite **alterar o próprio nome** ou **sair**.
- 🎨 **Interface responsiva:** tema roxo, layout em Grid/Flexbox que aproveita toda a largura da tela e tela de login em painel dividido com imagem da PUC.
- 📉 **Encerramento automático de turmas:** ao encerrar o período, disciplinas com menos de 3 alunos são canceladas.
- 💰 **Notificação de cobranças:** a cada matrícula ou cancelamento, o valor do semestre do aluno é recalculado.

---

## 📏 Regras de Negócio

| # | Regra |
|---|-------|
| RN01 | O aluno pode se matricular em até **4 disciplinas obrigatórias** (1ª opção). |
| RN02 | O aluno pode se matricular em até **2 disciplinas optativas** (alternativas). |
| RN03 | Matrículas e cancelamentos só são permitidos **durante o período de matrículas aberto**. |
| RN04 | Cada disciplina aceita no máximo **60 alunos**. Ao atingir o limite, as inscrições são encerradas (status `LOTADA`). |
| RN05 | No encerramento do período, a disciplina com **menos de 3 alunos** é **cancelada** e suas matrículas são canceladas. As demais ficam **ATIVAS**. |
| RN06 | Após cada matrícula ou cancelamento, o **sistema de cobranças é notificado** (valor = créditos × R$ 200,00). |
| RN07 | Professores só visualizam os alunos das **disciplinas que lecionam**. |
| RN08 | Todos os usuários possuem **senha** validada no login. Login é único. |
| RN09 | O aluno não pode se matricular duas vezes na mesma disciplina. |

---

## 🧭 Modelo de Análise

### Histórias de Usuário

#### 🔐 Autenticação

- **US01** — Como **usuário** (aluno, professor ou secretaria), quero **entrar no sistema com login e senha** para acessar apenas as funções do meu perfil.
  - *Critérios:* login/senha inválidos exibem erro; após o login sou levado à tela do meu perfil; posso sair (logout).

#### 🧑‍🎓 Aluno

- **US02** — Como **aluno**, quero **ver as disciplinas disponíveis no período de matrículas** para escolher em quais me inscrever.
  - *Critérios:* a lista mostra código, nome, professor, créditos, vagas (inscritos/60) e status.
- **US03** — Como **aluno**, quero **me matricular em até 4 disciplinas obrigatórias e 2 optativas** para montar minha grade do semestre.
  - *Critérios:* a 5ª obrigatória e a 3ª optativa são bloqueadas; não posso me matricular duas vezes na mesma disciplina; disciplina lotada não aceita matrícula.
- **US04** — Como **aluno**, quero **cancelar uma matrícula durante o período de matrículas** para ajustar minha grade.
  - *Critérios:* fora do período, o cancelamento é bloqueado; ao cancelar, a vaga é liberada.
- **US05** — Como **aluno**, quero **ver minhas matrículas e minha cobrança do semestre** para acompanhar o que vou pagar.
  - *Critérios:* a cobrança é recalculada a cada matrícula/cancelamento.

#### 👩‍🏫 Professor

- **US06** — Como **professor**, quero **ver as disciplinas que leciono** para acompanhar minhas turmas.
- **US07** — Como **professor**, quero **ver a lista de alunos matriculados em cada disciplina** para saber quem frequentará minhas aulas.
  - *Critérios:* só vejo alunos das minhas disciplinas.

#### 🏛️ Secretaria

- **US08** — Como **secretaria**, quero **cadastrar, listar e remover usuários (alunos, professores e secretaria)** com senha, para manter o cadastro da universidade.
- **US09** — Como **secretaria**, quero **cadastrar cursos com nome e número de créditos** para organizar a oferta.
- **US10** — Como **secretaria**, quero **cadastrar as disciplinas do semestre, vinculando curso e professor**, para gerar o currículo.
- **US11** — Como **secretaria**, quero **abrir um período de matrículas** para liberar o acesso dos alunos.
- **US12** — Como **secretaria**, quero **encerrar o período de matrículas** para que o sistema cancele disciplinas com menos de 3 alunos e ative as demais.

#### 👤 Perfil (todos os usuários)

- **US14** — Como **usuário**, quero **alterar meu nome de exibição** pelo menu do perfil para manter meus dados corretos.
  - *Critérios:* o nome não pode ser vazio; a mudança aparece na barra superior e nas listas do sistema; login e senha não são alterados.

#### 💰 Sistema de Cobranças (sistema externo)

- **US13** — Como **sistema de cobranças**, quero **ser notificado quando um aluno se matricula ou cancela** para cobrar corretamente as disciplinas do semestre.

---

### Diagrama de Casos de Uso

```mermaid
flowchart LR
    ALU(["👤 Aluno"])
    PRO(["👤 Professor"])
    SEC(["👤 Secretaria"])
    COB(["🏦 Sistema de Cobranças"])

    subgraph SISTEMA["Sistema de Matrículas"]
        direction TB
        UC1(["Efetuar login"])
        UC15(["Alterar meu nome"])
        UC2(["Consultar disciplinas do período"])
        UC3(["Matricular em disciplina"])
        UC4(["Cancelar matrícula"])
        UC5(["Consultar matrículas e cobrança"])
        UC6(["Consultar minhas disciplinas"])
        UC7(["Consultar alunos da disciplina"])
        UC8(["Gerenciar usuários"])
        UC9(["Gerenciar cursos"])
        UC10(["Gerenciar disciplinas / currículo"])
        UC11(["Abrir período de matrículas"])
        UC12(["Encerrar período de matrículas"])
        UC13(["Cancelar disciplinas com menos de 3 alunos"])
        UC14(["Notificar cobrança"])
    end

    ALU --- UC1
    ALU --- UC15
    ALU --- UC2
    ALU --- UC3
    ALU --- UC4
    ALU --- UC5

    PRO --- UC1
    PRO --- UC15
    PRO --- UC6
    PRO --- UC7

    SEC --- UC1
    SEC --- UC15
    SEC --- UC8
    SEC --- UC9
    SEC --- UC10
    SEC --- UC11
    SEC --- UC12

    UC12 -. "«include»" .-> UC13
    UC3 -. "«include»" .-> UC14
    UC4 -. "«include»" .-> UC14
    UC14 --- COB
```

---

## 🏗 Projeto Estrutural

### Diagrama de Classes

Modelo de domínio (documentos do MongoDB). As associações entre documentos são feitas por **id**, como é comum em bancos de documentos.

```mermaid
classDiagram
    direction LR

    class Usuario {
        -String id
        -String nome
        -String login
        -String senha
        -Perfil perfil
    }

    class Curso {
        -String id
        -String nome
        -int creditos
    }

    class Disciplina {
        -String id
        -String nome
        -String codigo
        -int creditos
        -String cursoId
        -String professorId
        -String semestre
        -StatusDisciplina status
    }

    class PeriodoMatricula {
        -String id
        -String semestre
        -LocalDate dataInicio
        -LocalDate dataFim
        -boolean aberto
    }

    class Matricula {
        -String id
        -String alunoId
        -String disciplinaId
        -String semestre
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataHora
    }

    class Cobranca {
        -String id
        -String alunoId
        -String semestre
        -double valorTotal
        -String status
        -LocalDateTime dataNotificacao
    }

    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }

    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    class StatusMatricula {
        <<enumeration>>
        CONFIRMADA
        CANCELADA
    }

    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        LOTADA
        ATIVA
        CANCELADA
    }

    Usuario --> Perfil
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    Disciplina --> StatusDisciplina

    Curso "1" <-- "0..*" Disciplina : pertence a
    Usuario "1" <-- "0..*" Disciplina : leciona (PROFESSOR)
    Usuario "1" <-- "0..*" Matricula : realiza (ALUNO)
    Disciplina "1" <-- "0..*" Matricula : recebe
    Usuario "1" <-- "0..*" Cobranca : é cobrado (ALUNO)
    PeriodoMatricula "1" .. "0..*" Disciplina : semestre
```

**Camada de serviços e controladores** (regras de negócio e API):

```mermaid
classDiagram
    direction LR

    class AuthController
    class AlunoController
    class ProfessorController
    class UsuarioController
    class CursoController
    class DisciplinaController
    class PeriodoController

    class UsuarioService {
        +listar(perfil) List~Usuario~
        +criar(usuario) Usuario
        +atualizar(id, dados) Usuario
        +remover(id) void
        +buscarPorLogin(login) Usuario
        +atualizarNome(login, nome) Usuario
    }
    class CursoService {
        +listar() List~Curso~
        +criar(curso) Curso
        +atualizar(id, dados) Curso
        +remover(id) void
    }
    class DisciplinaService {
        +listarTodas() List~DisciplinaDTO~
        +listarAbertas(semestre) List~DisciplinaDTO~
        +listarDoProfessor(id) List~DisciplinaDTO~
        +criar(disciplina) Disciplina
    }
    class MatriculaService {
        +matricular(alunoId, disciplinaId, tipo) MatriculaDTO
        +cancelar(alunoId, matriculaId) void
        +listarDoAluno(alunoId) List~MatriculaDTO~
        +alunosDaDisciplina(professorId, disciplinaId) List~AlunoDTO~
    }
    class PeriodoService {
        +abrir(periodo) PeriodoMatricula
        +encerrar(id) PeriodoMatricula
        +atual() Optional~PeriodoMatricula~
    }
    class CobrancaService {
        +notificarMatricula(alunoId, semestre) Cobranca
        +listarDoAluno(alunoId) List~Cobranca~
    }

    AuthController --> UsuarioService
    UsuarioController --> UsuarioService
    CursoController --> CursoService
    DisciplinaController --> DisciplinaService
    PeriodoController --> PeriodoService
    AlunoController --> MatriculaService
    AlunoController --> DisciplinaService
    AlunoController --> PeriodoService
    AlunoController --> CobrancaService
    ProfessorController --> DisciplinaService
    ProfessorController --> MatriculaService

    MatriculaService --> CobrancaService
    PeriodoService --> CobrancaService
```

### Diagrama de Arquitetura

```mermaid
flowchart LR
    subgraph CLIENTE["Cliente (navegador)"]
        FRONT["React + Vite<br/>localhost:5173<br/>Login · Aluno · Professor · Secretaria"]
    end

    subgraph BACK["Back-end — Spring Boot 4 / Java 25 (localhost:8080)"]
        SEC["Spring Security<br/>HTTP Basic + BCrypt<br/>CORS"]
        CTRL["Controllers REST<br/>/api/aluno · /api/professor<br/>/api/secretaria · /api/auth"]
        SERV["Services<br/>regras de negócio"]
        REPO["Repositories<br/>Spring Data MongoDB"]
        SEC --> CTRL --> SERV --> REPO
    end

    DB[("MongoDB Atlas<br/>usuarios · cursos · disciplinas<br/>periodos · matriculas · cobrancas")]

    FRONT -- "HTTP / JSON<br/>Authorization: Basic" --> SEC
    REPO -- "mongodb+srv (TLS)" --> DB
```

Arquitetura em **camadas** (Controller → Service → Repository), com **DTOs** para respostas e `GlobalExceptionHandler` para tratar erros de regra de negócio.

### Diagrama de Sequência (Matrícula)

```mermaid
sequenceDiagram
    actor A as Aluno
    participant F as Front-end (React)
    participant C as AlunoController
    participant M as MatriculaService
    participant P as PeriodoMatriculaRepository
    participant R as MatriculaRepository
    participant B as CobrancaService
    participant DB as MongoDB Atlas

    A->>F: Clica em "Obrigatória" na disciplina
    F->>C: POST /api/aluno/matriculas (Basic Auth)
    C->>M: matricular(alunoId, disciplinaId, tipo)
    M->>P: findFirstByAbertoTrue()
    P->>DB: consulta período aberto
    M->>R: conta inscritos e matrículas do aluno por tipo
    alt Regra violada (limite, lotada, período fechado)
        M-->>C: RegraNegocioException
        C-->>F: 400 {"erro": "..."}
        F-->>A: Exibe mensagem de erro
    else Regras OK
        M->>R: save(matricula CONFIRMADA)
        R->>DB: grava matrícula
        M->>B: notificarMatricula(alunoId, semestre)
        B->>DB: grava/atualiza cobrança (créditos × R$ 200)
        M-->>C: MatriculaDTO
        C-->>F: 200 OK
        F-->>A: "Matrícula realizada!"
    end
```

---

## 🛠 Tecnologias Utilizadas

### 🖥️ Back-end
- **Linguagem:** Java 25 (JDK 25)
- **Framework:** Spring Boot 4.2.0 (`webmvc`, `data-mongodb`, `security`)
- **Build:** Apache Maven (Maven Wrapper `mvnw`)
- **Banco de dados:** MongoDB Atlas
- **Autenticação:** Spring Security (HTTP Basic) + BCrypt
- **Produtividade:** Lombok

### 💻 Front-end
- **Biblioteca:** React
- **Build tool:** Vite
- **Rotas:** React Router DOM
- **Estilização:** CSS puro (tema roxo, Grid/Flexbox, layout responsivo)

---

## 🔧 Instalação e Execução

### Pré-requisitos

- **Java JDK 25**
- **Node.js** LTS (v18 ou superior) e npm
- Conta no **MongoDB Atlas** com um cluster criado, usuário de banco e IP liberado em *Network Access*

### 🔑 Variáveis de Ambiente

**Back-end** — crie `sistemamatriculas/.env` (não é versionado):

```
MONGODB_URI=mongodb+srv://USUARIO:SENHA@SEU_CLUSTER.xxxxx.mongodb.net/sistema_matriculas?retryWrites=true&w=majority
```

| Variável | Descrição |
|----------|-----------|
| `MONGODB_URI` | String de conexão do MongoDB Atlas (copie em *Connect → Drivers*). Se a senha tiver caracteres especiais, codifique-os (`@` → `%40`). |

O `application.properties` lê esse arquivo:

```properties
spring.application.name=sistemamatriculas
server.port=8080
spring.config.import=optional:file:.env[.properties]
spring.mongodb.uri=${MONGODB_URI}
```

**Front-end** — crie `frontend/.env`:

```
VITE_API_URL=http://localhost:8080/api
```

Existe um modelo em `sistemamatriculas/.env.example`.

### 📦 Clonar o repositório

```bash
git clone <URL_DO_REPOSITORIO>
cd Sistema-Matriculas-PUC
```

### ⚡ Executar o Back-end (Terminal 1)

```bash
cd sistemamatriculas
./mvnw spring-boot:run        # Windows PowerShell: .\mvnw spring-boot:run
```

Disponível em **http://localhost:8080**. Na primeira execução, um *seeder* popula o banco com dados de teste (veja a seção de logins).

### 🎨 Executar o Front-end (Terminal 2)

```bash
cd frontend
npm install
npm run dev
```

Disponível em **http://localhost:5173**.

### 🔑 Usuários de teste (senha `123456`)

| Perfil | Login |
|--------|-------|
| Secretaria | `secretaria` |
| Professor | `professor`, `professor2` |
| Aluno | `aluno1`, `aluno2`, `aluno3`, `aluno4` |

---

## 🔌 API REST

Todas as rotas exigem autenticação (HTTP Basic). Cada prefixo é restrito a um perfil.

| Método | Rota | Perfil | Descrição |
|--------|------|--------|-----------|
| GET | `/api/auth/me` | Todos | Dados do usuário logado |
| PUT | `/api/auth/me` | Todos | Altera o nome do usuário logado (`nome`) |
| GET | `/api/aluno/periodo` | Aluno | Período de matrículas aberto |
| GET | `/api/aluno/disciplinas` | Aluno | Disciplinas disponíveis |
| GET | `/api/aluno/matriculas` | Aluno | Minhas matrículas |
| POST | `/api/aluno/matriculas` | Aluno | Matricular (`disciplinaId`, `tipo`) |
| DELETE | `/api/aluno/matriculas/{id}` | Aluno | Cancelar matrícula |
| GET | `/api/aluno/cobrancas` | Aluno | Minhas cobranças |
| GET | `/api/professor/disciplinas` | Professor | Minhas disciplinas |
| GET | `/api/professor/disciplinas/{id}/alunos` | Professor | Alunos da disciplina |
| GET/POST | `/api/secretaria/usuarios` | Secretaria | Listar / criar usuários |
| PUT/DELETE | `/api/secretaria/usuarios/{id}` | Secretaria | Atualizar / remover |
| GET/POST | `/api/secretaria/cursos` | Secretaria | Listar / criar cursos |
| PUT/DELETE | `/api/secretaria/cursos/{id}` | Secretaria | Atualizar / remover |
| GET/POST | `/api/secretaria/disciplinas` | Secretaria | Listar / criar disciplinas |
| PUT/DELETE | `/api/secretaria/disciplinas/{id}` | Secretaria | Atualizar / remover |
| GET/POST | `/api/secretaria/periodos` | Secretaria | Listar / abrir período |
| POST | `/api/secretaria/periodos/{id}/encerrar` | Secretaria | Encerrar período |

Exemplo:

```bash
curl -u secretaria:123456 http://localhost:8080/api/auth/me
```

---

## 📂 Estrutura de Pastas

```
Sistema-Matriculas-PUC/
├── README.md
├── .gitignore
│
├── sistemamatriculas/                  # Back-end Spring Boot
│   ├── pom.xml
│   ├── .env.example
│   └── src/main/
│       ├── java/com/pucminas/sistemamatriculas/
│       │   ├── config/                 # SecurityConfig, UsuarioDetailsService, DataSeeder
│       │   ├── controller/             # Endpoints REST por perfil
│       │   ├── dto/                    # Objetos de transferência (records)
│       │   ├── exception/              # RegraNegocioException, GlobalExceptionHandler
│       │   ├── model/                  # Documentos MongoDB e enums
│       │   ├── repository/             # Spring Data MongoDB
│       │   └── service/                # Regras de negócio
│       └── resources/application.properties
│
└── frontend/                           # Front-end React + Vite
    ├── .env
    └── src/
        ├── api.js                      # Cliente HTTP (Basic Auth)
        ├── AuthContext.jsx             # Contexto de autenticação
        ├── App.jsx                     # Rotas protegidas por perfil
        ├── index.css                   # Tema (roxo, verde, laranja) e layout
        ├── assets/puc.png              # Imagem da PUC (login e barra superior)
        ├── components/Navbar.jsx       # Barra superior + menu do perfil
        └── pages/                      # Login, Aluno, Professor, Secretaria
```

---

## 🎥 Demonstração

Roteiro para apresentação:

1. Login como `secretaria` → abas **Períodos**, **Disciplinas**, **Cursos** e **Usuários**. Mostre também o menu do perfil (ícone no canto superior direito): **Alterar nome** e **Sair**.
2. Login como `aluno1` → matricular em 4 obrigatórias (a 5ª é bloqueada) e em 2 optativas (a 3ª é bloqueada).
3. Conferir a **cobrança** gerada ao final da tela do aluno.
4. Cancelar uma matrícula e ver a cobrança ser recalculada.
5. Login como `professor` → **Ver alunos** de cada disciplina.
6. Login como `secretaria` → **Encerrar período**: disciplinas com menos de 3 alunos ficam `CANCELADA` e as demais `ATIVA`.

> 📸 Adicionar os prints aqq

---

## 👥 Autores

| Nome | GitHub |
|------|--------|
| Isadora Alvarenga | [@seu-usuario](https://github.com/seu-usuario) |

---

## 📄 Licença

Projeto acadêmico distribuído sob a **Licença MIT**.