# Plataforma de Gestão de Publicações Científicas

Este projeto consiste numa aplicação empresarial para a gestão de publicações científicas do Centro de Investigação e Desenvolvimento XYZ. A solução implementa uma arquitetura multicamada, suportando diferentes papéis de utilizador (Colaborador, Responsável, Administrador) e integração com ferramentas de IA para resumos automáticos.

## 🛠 Stack Tecnológica

O projeto segue estritamente os requisitos tecnológicos (RT) definidos no enunciado:

* **Backend:** Jakarta EE 9.1 (Web Profile).

* **Servidor de Aplicações:** Wildfly 26+ (via Docker).

* **Base de Dados:** PostgreSQL (via Docker).

* **Frontend:** Nuxt 3 (Vue.js).

* **Gestão de Estado:** Pinia.

* **Containerização:** Docker & Docker Compose.

## 📋 Pré-requisitos

Certifica-te de que tens as seguintes ferramentas instaladas:

* **Docker Desktop** (a correr).

* **Java JDK 17** (Temurin recomendado).

* **Maven**.

* **Node.js** (LTS).

* **IntelliJ IDEA Ultimate** (Recomendado) ou VS Code.

---

## 🚀 Configuração e Execução

### 1. Configuração do Ambiente (Backend & Base de Dados)

O backend e a base de dados dependem de contentores Docker configurados através de ficheiros de ambiente.

1. Na raiz do projeto `backend`, cria um ficheiro `.env` baseado no `.env.example` fornecido.


2. Garante que as configurações correspondem ao seguinte padrão (ajusta as passwords se necessário):

```properties
APPLICATION_NAME=academics
POSTGRES_DB=academics
POSTGRES_USER=postgres
POSTGRES_PASSWORD=dbsecret
WILDFLY_ADMIN_USER=admin
WILDFLY_ADMIN_PASSWORD=wildsecret
# ... outras configurações do enunciado/ficha 1

```

3. No ficheiro `src/main/resources/META-INF/persistence.xml`, confirma que a `jta-data-source` aponta para `java:/AcademicsDS`.



### 2. Arrancar a Infraestrutura (Docker)

Na raiz do projeto backend (onde está o `docker-compose.yaml` e o `Makefile`), executa:

```bash
make up

```

Este comando inicia os contentores do Wildfly e do PostgreSQL. Aguarda 1-2 minutos até o servidor estar pronto.

Podes verificar o estado dos contentores com:

```bash
make ps

```

### 3. Deploy da Aplicação Backend (Jakarta EE)

Com os contentores a correr, faz o deploy da aplicação (compilação e envio do `.war` para o Wildfly):

```bash
make deploy

```

Isto irá compilar o projeto com Maven e colocar o artefacto no servidor.

Para monitorizar os logs do servidor e verificar se não existem erros de deploy:

```bash
make logs

```

### 4. Executar o Frontend (Nuxt 3)

Navega para a pasta do projeto frontend (`academics-client`) e instala as dependências:

```bash
npm install

```

Inicia o servidor de desenvolvimento:

```bash
npm run dev

```

A aplicação ficará acessível em `http://localhost:3000`.

---

## 🏗 Arquitetura e Padrões Implementados

### Backend

* **Camada REST (Services):** Exposta via JAX-RS na rota `/api`. Utiliza DTOs para transferência de dados.

* **Camada de Negócio (EJBs):** Toda a lógica reside em *Stateless Session Beans*. Ex: `StudentBean`, `PublicationBean`.

* **Segurança:** Autenticação via JWT (JSON Web Tokens) com filtros JAX-RS (`AuthenticationFilter` e `AuthorizationFilter`) e anotações `@RolesAllowed`.

* **Tratamento de Exceções:** Uso de `ExceptionMappers` para converter exceções de negócio (ex: `MyEntityNotFoundException`) em respostas HTTP adequadas.

* **Hashing:** Passwords armazenadas com salt e hash (PBKDF2).

### Frontend

* **Estrutura:** Páginas organizadas por domínio (`/students`, `/publications`).


* **Autenticação:** Store Pinia (`auth-store.js`) para gestão do JWT e persistência da sessão do utilizador.


* **Interceptor:** Configuração do `$fetch` para incluir o token "Bearer" automaticamente nos pedidos.

## 🧪 Dados Iniciais (Seeding)

Ao arrancar a aplicação, o `ConfigBean` (@Startup @Singleton) povoa a base de dados com dados iniciais para teste (Administradores, Colaboradores, Publicações de exemplo).

Para verificar os dados diretamente na base de dados:

```bash
make sql

```

Password por defeito: `dbsecret`.

---

## 👥 Autores

* **2230765** - André Clérigo
* **2230770** - Maria Martins
* **2230737** - Ian Rosales
* **2221423** - Francisco Santos
