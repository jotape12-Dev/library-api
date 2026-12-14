# 📚 Library API

API REST para gerenciamento de livros de uma biblioteca.

## 🚀 Tecnologias

- **Java 17**
- **Spring Boot 4.0.2** (Web MVC, Data JPA, Validation)
- **PostgreSQL** (via Docker)
- **Swagger / OpenAPI 3** (springdoc)
- **Lombok**
- **JUnit 5, Mockito, MockMvc e H2** nos testes

## ⚙️ Como rodar

1. Clone o repositório.
2. Defina a senha do banco (nenhuma senha fica no repositório):
   ```bash
   export DB_PASSWORD=escolha_uma_senha
   ```
   Variáveis opcionais: `DB_URL` (padrão `jdbc:postgresql://localhost:5432/library`), `DB_USERNAME` (padrão `postgres`) e `SHOW_SQL` (padrão `false`).
3. Suba o PostgreSQL com Docker:
   ```bash
   docker run --name library-db -e POSTGRES_PASSWORD=$DB_PASSWORD -e POSTGRES_DB=library -p 5432:5432 -d postgres
   ```
4. Execute o projeto:
   ```bash
   ./mvnw spring-boot:run
   ```
5. Acesse o Swagger: http://localhost:8080/swagger-ui/index.html

## 🧪 Testes

```bash
./mvnw test
```

Os testes não precisam de PostgreSQL (usam H2 em memória) e cobrem:
- regras do service: ISBN duplicado (`409`), livro inexistente (`404`), atualização mantendo o ISBN;
- fluxo completo via HTTP: cadastrar, listar, atualizar, deletar e respostas `400`, `404` e `409`.

## 🔌 Endpoints

| Método | Rota | Descrição | Respostas |
|---|---|---|---|
| POST | `/livros` | Cadastra um livro (título, autor e ISBN obrigatórios) | `201`, `400`, `409` (ISBN já cadastrado) |
| GET | `/livros` | Lista todos os livros | `200` |
| PUT | `/livros/{id}` | Atualiza título e autor | `204`, `400`, `404` |
| DELETE | `/livros/{id}` | Remove um livro | `204`, `404` |

Exemplo de cadastro:
```json
{ "titulo": "Clean Code", "autor": "Robert C. Martin", "isbn": "9780132350884", "dataPublicacao": "2008-08-01" }
```

Projeto desenvolvido para estudo de Java e Spring Boot.
