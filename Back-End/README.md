# 🛵 Moto Frete API

API REST desenvolvida em **Spring Boot** para gerenciamento de fretes realizados por entregadores (moto-frete).  
O projeto segue boas práticas de arquitetura, segurança, versionamento de banco e documentação de API.

---

## 📌 Tecnologias Utilizadas

- **Java 17**
- **Spring Boot 3.3.4**
- **Spring Web**
- **Spring Data JPA**
- **Spring Security**
- **Spring Validation**
- **Spring Cloud OpenFeign**
- **Spring WebSocket**
- **SpringDoc OpenAPI (Swagger)**
- **Flyway**
- **PostgreSQL**
- **JWT (Auth0)**
- **Lombok**
- **Mockito / JUnit 5**

---

## 📂 Arquitetura

A aplicação segue uma arquitetura em camadas:


Utilizando DTOs para comunicação externa e garantindo separação de responsabilidades.

---

## 📖 Documentação da API (Swagger)

A API possui documentação automática via **Swagger**.

Após subir a aplicação, acesse:

http://localhost:8080/swagger-ui/index.html

---

## 🔐 Segurança

- Autenticação baseada em **JWT**
- Biblioteca utilizada: **Auth0 – java-jwt**
- Proteção de rotas com **Spring Security**
- Testes de segurança com `spring-security-test`

---

## 🗄️ Banco de Dados

- **PostgreSQL**
- Controle de versão do banco com **Flyway**
- As migrations devem ficar em:

```src/main/resources/db/migration```

Exemplo:
```sql
V1__create_table_entregador.sql
