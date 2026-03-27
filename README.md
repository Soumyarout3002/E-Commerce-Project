#  E-Commerce Backend

This is a backend application for an e-commerce platform built using Spring Boot.  
The goal of this project was to understand how a real backend system works — including authentication, cart flow, and order management.

---

##  What this project includes

- JWT-based authentication
- Role-based access control (USER, ADMIN, SELLER)
- Product and category management
- Cart and cart item handling
- Address management
- Order and payment flow
- DTOs for request/response handling
- Global exception handling
- API documentation using Swagger
- Unit testing (service layer)
- Logging using SLF4J

---

##  Roles & Access

- **USER** → Browse products, manage cart, place orders  
- **SELLER** → Manage their own products  
- **ADMIN** → Full access (products, categories, orders, addresses)

Authentication is handled using JWT and secured with Spring Security.

---

##  Architecture (How things are structured)

The project follows a layered approach:

Controller → Service → ServiceImpl → Repository

### Main parts

- **Controller** → Handles API requests  
- **Service / ServiceImpl** → Business logic  
- **Repository** → Database operations  
- **DTOs**
  - Request → input data  
  - Response → output data  
- **Models** → Entities  
- **Config** → App configurations  
- **Security**
  - JWT handling  
  - Filters and auth logic  
- **Exception** → Global exception handling  
- **Util** → Helper classes  

---

##  Tech Stack

**Backend**
- Java
- Spring Boot
- Spring Security
- JWT
- JPA / Hibernate
- Lombok

**Database**
- Postgresql

**Tools**
- Swagger
- JUnit & Mockito
- SLF4J Logging
- Maven

---

##  Running the project

Clone the repo

```bash
git clone https://github.com/Soumyarout3002/E-Commerce-Project.git  
```

Run the backend

```bash
mvn spring-boot:run
```

---

##  API Docs

Swagger UI is available at:

```
http://localhost:8080/swagger-ui/index.html
```

---

##  Testing

- Unit tests written for service layer  
- Uses JUnit and Mockito  

Run tests:

```bash
mvn test
```

---

##  Project Structure

```
ecommerce-backend
│
├── Controller
├── Service
│   └── Impl
├── Repository
├── DTOs
│   ├── Request
│   └── Response
├── Model
├── Config
├── Security
├── Exception
├── Util
│
└── resources
```

---

##  Notes

- Logging is added using SLF4J (no AOP used)
- Focus was more on backend logic and API design rather than UI
- The project is not deployed yet, planning to deploy it later

 
