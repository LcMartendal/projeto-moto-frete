# 🛵 Moto Frete – Sistema Completo (Backend + Frontend)

O **Moto Frete** é um sistema web completo para gerenciamento de fretes realizados por entregadores, composto por:

- **Backend**: API REST em **Spring Boot**
- **Frontend**: SPA em **Angular**

O projeto foi desenvolvido com foco em **boas práticas**, **segurança**, **escalabilidade** e **uso didático**, podendo ser utilizado tanto para estudos quanto como base para projetos reais.

---

## 🎯 Objetivo do Sistema

Permitir o controle e acompanhamento de fretes, entregadores e operações relacionadas, oferecendo:

- Comunicação segura entre frontend e backend
- API documentada
- Tipagem forte e validações
- Base sólida para evolução do sistema

---

## 🧩 Arquitetura Geral


- Frontend desacoplado do backend
- API REST padronizada
- Comunicação via JSON
- Autenticação baseada em JWT

---

## 🛠️ Tecnologias Utilizadas

### Backend
- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security + JWT (Auth0)
- Flyway
- PostgreSQL
- OpenFeign
- WebSocket
- Swagger (SpringDoc)
- JUnit 5 / Mockito

### Frontend
- Angular (versão moderna)
- TypeScript (ES2022)
- RxJS
- Angular CLI
- HTML5 / CSS / SCSS
- TypeScript e Angular em **modo estrito**

---

## 🔐 Segurança

- Autenticação via **JWT**
- Proteção de rotas no backend
- Validações no backend e frontend
- Tipagem forte para reduzir erros em runtime

---

## 📖 Documentação da API

A API é documentada automaticamente com **Swagger**.

Após rodar o backend:


---

## 🗄️ Banco de Dados

- PostgreSQL
- Versionamento com **Flyway**
- Migrations automáticas ao iniciar a aplicação

---

## ▶️ Como Usar o Projeto (Passo a Passo)

### 1️⃣ Clonar o repositório
```
git clone https://github.com/seu-usuario/moto-frete.git
cd moto-frete
```

## x🚀 Executando o Backend (Spring Boot)
Pré-requisitos

Java 17+

Maven

PostgreSQL

Configurar banco de dados

Exemplo (application.properties ou .yml):
```
spring.datasource.url=jdbc:postgresql://localhost:5432/moto_frete
spring.datasource.username=postgres
spring.datasource.password=postgres
```

```
mvn spring-boot:run
```

```
http://localhost:8080
```

## 🌐 Executando o Frontend (Angular)
Pré-requisitos

Node.js (LTS)

Angular CLI

Instalar dependências

```
npm install
```

```
ng serve
```

```
http://localhost:4200
```

## 🔗 Comunicação Frontend ↔ Backend

Frontend consome a API via HttpClient

Uso de Observables (RxJS)

Endpoints protegidos por JWT

Headers de autenticação:
