# Sistema de Gestão Industrial — Autoflex

Aplicação full-stack para gerenciamento de insumos e otimização de produção industrial. O sistema controla o estoque de matérias-primas e sugere quais produtos fabricar para maximizar o faturamento com base no material disponível.

## Stack Tecnológica

| Camada | Tecnologia |
|--------|-----------|
| Backend | Java 17 — Quarkus 3.15 |
| Frontend | Vue.js 3 + Vite |
| Banco de Dados | Oracle Database (H2 para testes) |
| Estilização | CSS puro (tema escuro, responsivo) |
| Infraestrutura | Docker + Docker Compose |

## Execução com Docker (Recomendado)

### Pré-requisitos

- [Docker](https://docs.docker.com/get-docker/) e [Docker Compose](https://docs.docker.com/compose/install/)

### Subir o sistema

```bash
docker compose up --build -d
```

Três containers serão criados:

| Container | Porta | Descrição |
|-----------|-------|-----------|
| `projedata-db` | 1521 | Oracle Database XE |
| `projedata-backend` | 8080 | API REST (Quarkus) |
| `projedata-frontend` | 80 | Interface (Nginx + Vue) |

Acesse a aplicação em **http://localhost**.

### Parar o sistema

```bash
docker compose down
```

Para remover também os volumes (dados persistidos):

```bash
docker compose down -v
```

## Execução Manual

### Pré-requisitos

- **Java 17+** (JDK)
- **Node.js 18+**
- **Oracle Database** (XE ou superior)
- Variável de ambiente `JAVA_HOME` configurada

### 1. Banco de Dados

Crie um usuário Oracle para a aplicação:

```sql
CREATE USER projedata IDENTIFIED BY projedata;
GRANT CONNECT, RESOURCE, CREATE SESSION TO projedata;
GRANT UNLIMITED TABLESPACE TO projedata;
```

### 2. Backend

```bash
cd backend
mvnw.cmd compile quarkus:dev
```

A API inicia em `http://localhost:8080`.

### 3. Frontend

```bash
cd frontend
npm install
npm run dev
```

A interface inicia em `http://localhost:5173`.

## Scripts de Dados

### Popular banco de dados

```bash
bash scripts/seed.sh
```

Cria matérias-primas, produtos e suas composições (BOM) via chamadas REST à API.

### Limpar banco de dados

```bash
bash scripts/clean.sh
```

Remove todos os produtos e matérias-primas do sistema.

Ambos os scripts aceitam a variável `API_URL` para apontar para outro servidor:

```bash
API_URL=http://meu-servidor:8080 bash scripts/seed.sh
```

## Endpoints da API

### Produtos

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/products` | Listar todos os produtos |
| GET | `/api/products/{id}` | Buscar produto por ID |
| POST | `/api/products` | Criar produto |
| PUT | `/api/products/{id}` | Atualizar produto |
| DELETE | `/api/products/{id}` | Excluir produto |

### Matérias-Primas

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/raw-materials` | Listar todas as matérias-primas |
| GET | `/api/raw-materials/{id}` | Buscar matéria-prima por ID |
| POST | `/api/raw-materials` | Criar matéria-prima |
| PUT | `/api/raw-materials/{id}` | Atualizar matéria-prima |
| DELETE | `/api/raw-materials/{id}` | Excluir matéria-prima |

### Composição (Produto ↔ Matéria-Prima)

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/products/{id}/raw-materials` | Listar composição do produto |
| POST | `/api/products/{id}/raw-materials` | Adicionar insumo ao produto |
| PUT | `/api/products/{pid}/raw-materials/{aid}` | Atualizar associação |
| DELETE | `/api/products/{pid}/raw-materials/{aid}` | Remover associação |

### Sugestão de Produção

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/production/suggestions` | Calcular fila de produção ótima |

### Notificações

| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/notifications/low-stock` | Alertas de estoque crítico |

## Testes

### Backend

```bash
cd backend
mvnw.cmd test
```

### Frontend

```bash
cd frontend
npm run test
```

## Estrutura do Projeto

```
desafio-projedata/
├── backend/
│   ├── src/main/java/com/projedata/
│   │   ├── entity/
│   │   ├── repository/
│   │   ├── dto/
│   │   ├── service/
│   │   ├── resource/
│   │   └── exception/
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── import.sql
│   ├── src/test/
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   │   ├── api/
│   │   ├── components/
│   │   ├── composables/
│   │   ├── pages/
│   │   ├── router/
│   │   ├── utils/
│   │   ├── App.vue
│   │   └── index.css
│   ├── nginx.conf
│   └── Dockerfile
│
├── scripts/
│   ├── seed.sh
│   └── clean.sh
│
├── docker-compose.yml
└── README.md
```
