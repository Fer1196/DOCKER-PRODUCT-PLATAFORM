# 🛍️ Plataforma de Gestión de Pedidos y Usuarios

Plataforma distribuida basada en microservicios con Spring Boot, GraphQL, React y Docker/Kubernetes.

## 📐 Arquitectura

```
┌─────────────────────────────────────────────────────┐
│                    Frontend (React)                  │
│            React Router + Apollo Client              │
└─────────────────────┬───────────────────────────────┘
                      │ GraphQL
┌─────────────────────▼───────────────────────────────┐
│              BFF Service (Spring Boot)               │
│           GraphQL API · Puerto 8080                  │
└──────┬──────────────┬──────────────┬────────────────┘
       │ REST          │ REST          │ REST
┌──────▼──────┐ ┌──────▼──────┐ ┌────▼────────┐
│ User Service│ │Prod. Service│ │Order Service│
│  Port 8081  │ │  Port 8082  │ │  Port 8083  │
└──────┬──────┘ └──────┬──────┘ └──────┬──────┘
       │               │               │
       └───────────────┼───────────────┘
                       │
              ┌────────▼────────┐
              │   PostgreSQL 15  │
              │  usersdb        │
              │  productsdb     │
              │  ordersdb       │
              └─────────────────┘
```

## 🏗️ Estructura del Proyecto

```
proyecto-final/
├── user-service/           # Microservicio de Usuarios
│   ├── src/
│   │   ├── main/java/com/plataforma/users/
│   │   │   ├── domain/
│   │   │   │   ├── model/User.java          # Entidad de dominio
│   │   │   │   └── port/UserRepository.java # Puerto hexagonal
│   │   │   ├── application/
│   │   │   │   └── usecase/UserUseCase.java # Casos de uso
│   │   │   └── infrastructure/
│   │   │       ├── api/        # Controllers REST
│   │   │       ├── persistence/ # Adapters JPA
│   │   │       └── security/   # JWT, Filters
│   │   └── test/               # Pruebas unitarias
│   ├── Dockerfile
│   └── pom.xml
│
├── product-service/        # Microservicio de Productos
├── order-service/          # Microservicio de Pedidos
│
├── bff-service/            # Backend for Frontend (GraphQL)
│   ├── src/main/resources/graphql/schema.graphqls
│   └── src/main/.../resolver/BffResolver.java
│
├── frontend/               # React SPA
│   ├── src/
│   │   ├── apollo/client.js       # Apollo Client config
│   │   ├── context/AuthContext.jsx # Auth state
│   │   ├── graphql/operations.js  # Queries & Mutations
│   │   ├── pages/                 # LoginPage, ProductsPage, OrdersPage
│   │   └── components/            # Navbar, ProtectedRoute
│   └── Dockerfile
│
├── k8s/manifests.yaml      # Manifiestos Kubernetes
├── terraform/main.tf       # Infraestructura como código
├── docker-compose.yml      # Entorno local
└── init-db.sql             # Inicialización de DB
```

## 🚀 Inicio Rápido

### Prerrequisitos
- Docker & Docker Compose
- Java 17 (para desarrollo local)
- Node.js 18 (para desarrollo local)

### Levantar con Docker Compose

```bash
# Clonar y entrar al proyecto
cd proyecto-final

# Construir y levantar todos los servicios
docker-compose up --build

# Verificar que estén corriendo
docker-compose ps
```

### Acceder a la aplicación
| Servicio | URL |
|----------|-----|
| Frontend | http://localhost:3000 |
| GraphQL Playground | http://localhost:8080/graphiql |
| User Service API | http://localhost:8081/api |
| Product Service API | http://localhost:8082/api |
| Order Service API | http://localhost:8083/api |

## 🧪 Pruebas

```bash
# Ejecutar pruebas de un microservicio
cd user-service
mvn test

cd product-service
mvn test

cd order-service
mvn test
```

## ☸️ Despliegue en Kubernetes

```bash
# Construir imágenes
docker build -t plataforma/user-service:latest ./user-service
docker build -t plataforma/product-service:latest ./product-service
docker build -t plataforma/order-service:latest ./order-service
docker build -t plataforma/bff-service:latest ./bff-service
docker build -t plataforma/frontend:latest ./frontend

# Aplicar manifiestos
kubectl apply -f k8s/manifests.yaml

# Verificar pods
kubectl get pods -n plataforma

# Ver logs de un servicio
kubectl logs -n plataforma deployment/user-service
```

## 🏛️ Principios Aplicados

### Arquitectura Hexagonal (Ports & Adapters)
```
domain/
  model/       → Entidades puras de negocio
  port/        → Interfaces (puertos)
application/
  usecase/     → Lógica de aplicación
infrastructure/
  persistence/ → Adaptadores de BD (JPA)
  api/         → Adaptadores REST (Controllers)
  security/    → JWT, Filters
```

### SOLID
- **S** – Cada clase tiene una sola responsabilidad
- **O** – Extensión por interfaces, no modificación
- **L** – Los adaptadores son intercambiables  
- **I** – Repositorios separados por dominio
- **D** – Inyección de dependencias en todos los niveles

## 📋 Ejemplos de uso GraphQL

```graphql
# Registrar usuario
mutation {
  register(name: "Juan", email: "juan@mail.com", password: "123456") {
    token
    user { id name role }
  }
}

# Listar productos
query {
  products { id name price stock }
}

# Crear pedido
mutation {
  createOrder(userId: "uuid-aqui", items: [
    { productId: "uuid-producto", quantity: 2 }
  ]) {
    id status total
    items { productName quantity unitPrice }
  }
}

# Ver mis pedidos
query {
  ordersByUser(userId: "uuid-aqui") {
    id status total createdAt
  }
}
```

## 🔐 Seguridad
- Autenticación con JWT (HS256)
- Roles: `USER` y `ADMIN`
- Rutas protegidas en frontend con React Router
- Endpoints de admin protegidos con `@PreAuthorize`
- Token enviado en header `Authorization: Bearer <token>`
