# Goodreads – AI-Powered Book Recommendation System

A backend application built using **Java and Spring Boot** that provides REST APIs for managing books, authors, and publishers. It includes JWT-based authentication, role-based authorization, validation, exception handling, logging, AOP, and an AI-powered book recommendation feature using **Spring AI and Google Gemini**.

The application allows users to explore the available book catalogue and receive next-book suggestions from books already stored in the database.

---

## 1. Project Overview

Goodreads is a RESTful backend application developed to implement real-world Spring Boot concepts.

The project started with basic REST API development and gradually evolved into a backend application with database relationships, security, validation, testing, and AI integration.

The AI recommendation feature allows users to select a book they have completed and request a suggestion for what to read next.

---

## 2. Technologies Used

| Category | Technologies |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| REST API | Spring Web |
| Security | Spring Security, JWT |
| Password Encryption | BCrypt |
| ORM | Hibernate |
| Database Access | Spring Data JPA |
| Database | H2 Database |
| AI Integration | Spring AI, Google Gemini |
| Validation | Jakarta Bean Validation |
| Logging | Log4j2 |
| AOP | Spring AOP |
| Testing | JUnit, Mockito |
| API Testing | Postman |
| Build Tool | Maven |

---

## 3. Application Features

### 3.1 Book Management

- Create new books.
- Retrieve all available books.
- Retrieve an individual book using its ID.
- Update existing book details.
- Delete books.
- Search books using custom query logic.
- Retrieve books using pagination.

### 3.2 Author Management

- Add authors.
- Retrieve author information.
- Update author details.
- Delete authors.
- Associate authors with books.

### 3.3 Publisher Management

- Add publishers.
- Retrieve publisher information.
- Update publisher details.
- Delete publishers.
- Associate publishers with books.

### 3.4 Database Relationships

The application uses JPA entity relationships to connect books, authors, and publishers.

- **Book and Publisher:** Many-to-One relationship. Multiple books can belong to one publisher.
- **Book and Author:** Many-to-Many relationship. A book can have multiple authors, and an author can be associated with multiple books.

Spring Data JPA and Hibernate manage database operations and entity relationships.

### 3.5 Authentication and Authorization

The application uses Spring Security to protect its REST APIs.

Implemented security features:

- User registration and login.
- Password hashing using BCrypt.
- JWT token generation after successful login.
- JWT validation for incoming requests.
- Stateless authentication.
- Role-based authorization using `ADMIN` and `USER`.
- Method-level security using `@PreAuthorize`.

**Role permissions:**

| Operation | ADMIN | USER |
|---|---|---|
| View books | Yes | Yes |
| Search books | Yes | Yes |
| Add books | Yes | No |
| Update books | Yes | No |
| Delete books | Yes | No |

Users log in to receive a JWT and send that token in the Authorization header when accessing protected endpoints.

### 3.6 Validation and Exception Handling

The application validates incoming data before processing it.

Implemented concepts:

- `@NotBlank` for required text fields.
- `@NotNull` for required object fields.
- `@Valid` in controller methods.
- Custom exceptions for missing books, authors, and publishers.
- Centralized exception handling using `@ControllerAdvice`.
- Error responses containing status, error, message, and request path.

This helps prevent invalid data from being stored and provides meaningful error messages to API clients.

### 3.7 Logging, AOP and Testing

**Logging:**
- Log4j2 is used to record application events and support debugging.

**Aspect-Oriented Programming:**
- Spring AOP is used to separate common concerns from business logic.
- An aspect applies logging and execution-time monitoring around service-layer methods.

**Unit Testing:**
- JUnit is used to write and execute test cases.
- Mockito is used to mock dependencies such as repositories.
- Service-layer methods are tested independently.

Run the test suite using:

```bash
mvn test
```

---

## 4. AI-Powered Book Recommendation

The application integrates **Google Gemini through Spring AI** to provide next-book recommendations.

### What Does It Do?

When a user finishes reading a book, they can request a recommendation for what to read next.

The AI suggests another book from the existing Goodreads catalogue and provides a short explanation for the recommendation.

### API Endpoint

```http
GET /books/{bookId}/next-read
```

A valid JWT token is required.

### Example Request

```http
GET /books/1/next-read
Authorization: Bearer <your-token>
```

### Example Response

```json
{
  "bookId": 3,
  "title": "Harry Potter and the Chamber of Secrets",
  "reason": "It continues Harry's story at Hogwarts with a new mystery to solve."
}
```

*Note: This is an illustrative response.*

### How the AI Recommendation Works

1. The user selects a book they have completed.
2. The application receives the selected book ID.
3. The backend retrieves the selected book from the database.
4. It retrieves the available books from the catalogue, excluding the completed book.
5. The book details and catalogue are passed into a prompt template.
6. Spring AI uses `ChatClient` to communicate with Google Gemini.
7. Gemini selects a suitable book from the supplied catalogue.
8. The response is converted into a Java `BookSuggestion` object.
9. The API returns the recommended book ID, title, and reason.

**Important:** The AI does not independently access the database. The backend supplies the catalogue in the prompt, helping ensure that the recommendation refers to a book available in the application.

### AI Integration Technologies

- Spring AI
- Google Gemini
- `ChatClient`
- Prompt templates
- Java object mapping using `.entity(BookSuggestion.class)`

The recommendation functionality is implemented in a separate `RecommendationService`, keeping it independent of the existing book management service.

---

## 5. Application Workflow

### Step 1 – Register

A new user registers with a username, password, and role (`ADMIN` or `USER`).

```http
POST /auth/register
```

### Step 2 – Login

The registered user logs in with their credentials.

```http
POST /auth/login
```

The application verifies the credentials and returns a JWT token.

### Step 3 – Access Protected APIs

The user includes the JWT in the Authorization header:

```http
Authorization: Bearer <your-token>
```

Spring Security validates the token and checks the user's permissions.

### Step 4 – Manage and Explore Books

- ADMIN users can perform permitted book management operations.
- USER users can retrieve and search available books.
- Books can be accessed through the REST API.

### Step 5 – Get an AI Recommendation

After completing a book, the user can call the next-read endpoint to receive an AI-generated suggestion from the available catalogue.

---

## 6. Author

**Chandana**

B.Tech – Information Technology

GitHub: [Chandana-012](https://github.com/Chandana-012)

---

**Project:** Goodreads – AI-Powered Book Recommendation System

**Built with:** Java, Spring Boot, Spring Security, JWT, Spring Data JPA, H2 Database, Spring AI, and Google Gemini.
