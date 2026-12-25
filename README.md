# Goodreads – Spring AI Session 4: Building an AI Feature in Goodreads

This is the Goodreads project where the Mockito session ended.

Today we add one AI feature: **"What should I read next?"**, picked from **our own book list**.

```
GET /books/1/next-read          (with a valid token)

200 OK
{
  "bookId": 3,
  "title": "Harry Potter and the Chamber of Secrets",
  "reason": "It continues Harry's story at Hogwarts with a new mystery to solve."
}
```

The answer is always a book we have, with its `bookId`, so a frontend can link straight to `GET /books/3`.

Nothing new from Spring AI. The two ideas from RecipeBuddy, used on **our own data**:

1. A **prompt template**, filled with a book from our database.
2. **`.entity(BookSuggestion.class)`**: a Java object back.

| Step | File | What you do |
|---|---|---|
| 1 | `pom.xml` | Spring AI, already added for you |
| 2 | `application.properties` | The AI lines from RecipeBuddy |
| 3 | `model/BookSuggestion.java` | What the AI must fill in |
| 4 | `service/RecommendationService.java` + `serviceimpl/RecommendationServiceImpl.java` | Load the book and our list, ask the AI |
| 5 | `controller/BookController.java` | `GET /books/{bookId}/next-read` |

**Nothing else changes.** `BookServiceImpl`, security, the aspect and the Mockito tests stay exactly as they are. The places to change are marked `TODO`.

> Before you start: `export AI_API_KEY=your-key` in the terminal you run the app from.

---

## Step 1 – pom.xml (already added)

The same two entries as RecipeBuddy: the starter, and the BOM that fixes the version.

```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
```

```xml
<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>org.springframework.ai</groupId>
            <artifactId>spring-ai-bom</artifactId>
            <version>2.0.2</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

## Step 2 – application.properties

Add at the end. These are the lines from RecipeBuddy.

```properties
# AI provider: Google Gemini, free key from Google AI Studio (same as RecipeBuddy)
spring.ai.openai.base-url=https://generativelanguage.googleapis.com/v1beta/openai
spring.ai.openai.api-key=${AI_API_KEY}
spring.ai.openai.chat.model=gemini-3.5-flash-lite
spring.ai.openai.chat.temperature=0.3
spring.ai.openai.chat.max-tokens=400
```

## Step 3 – BookSuggestion

What the AI must fill in. A plain class, like `Recipe` in RecipeBuddy. It goes in `model`, not `entity`, because it is not a table.

```java
package com.example.goodreads.model;

// What the AI must fill in: one book from OUR catalogue to read next.
public class BookSuggestion {

    private int bookId;
    private String title;
    private String reason;

    public int getBookId() {
        return bookId;
    }

    public void setBookId(int bookId) {
        this.bookId = bookId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
```

## Step 4 – The service

**`service/RecommendationService.java`**

```java
package com.example.goodreads.service;

import com.example.goodreads.model.BookSuggestion;

public interface RecommendationService {

    BookSuggestion getNextRead(int bookId);
}
```

**`serviceimpl/RecommendationServiceImpl.java`**

```java
package com.example.goodreads.serviceimpl;

import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.goodreads.entity.Book;
import com.example.goodreads.exception.BookNotFoundException;
import com.example.goodreads.model.BookSuggestion;
import com.example.goodreads.repository.BookRepository;
import com.example.goodreads.service.RecommendationService;

@Service
public class RecommendationServiceImpl implements RecommendationService {

    // {title}, {publisher} and {catalogue} are all filled from OUR database
    private static final String NEXT_READ_TEMPLATE = """
            A reader just finished "{title}", published by {publisher}.
            Recommend the one book they would enjoy next.
            Choose only from this list of our books (id - title):
            {catalogue}
            Give the bookId and title exactly as in the list, and one short sentence saying why.
            """;

    @Autowired
    private BookRepository bookRepository;

    private final ChatClient chatClient;

    public RecommendationServiceImpl(ChatClient.Builder builder) {
        this.chatClient = builder
                .defaultSystem("You are a friendly librarian.")
                .build();
    }

    @Override
    public BookSuggestion getNextRead(int bookId) {
        // 1. The book the reader finished. A wrong id is a 404, and the AI is never called.
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new BookNotFoundException(bookId));

        // 2. Every OTHER book we have, one per line: "2 - Life of Pi"
        String catalogue = bookRepository.findAll().stream()
                .filter(b -> b.getId() != bookId)
                .map(b -> b.getId() + " - " + b.getName())
                .collect(Collectors.joining("\n"));

        // 3. Fill the template with our data, and get a BookSuggestion back
        return chatClient.prompt()
                .user(u -> u.text(NEXT_READ_TEMPLATE)
                        .param("title", book.getName())
                        .param("publisher", book.getPublisher().getPublisherName())
                        .param("catalogue", catalogue))
                .call()
                .entity(BookSuggestion.class);
    }
}
```

| Part | What it does |
|---|---|
| `findById` | The book the reader finished. A wrong id stops here with a 404, and the AI is never called |
| `findAll()` + `filter` | Every other book we have. The finished book is left out, so it is never suggested back |
| `b.getId() + " - " + b.getName()` | One line per book, like `2 - Life of Pi`, so the AI can give back the id |
| `{catalogue}` | The third slot. The whole list goes into the prompt |

**The one new idea today: our data first, then the AI.** The AI knows nothing about our database. We load the finished book **and** our list ourselves, and put both into the prompt. The AI only chooses from what we send it, so every suggestion is a book the user can open in Goodreads.

The AI is in its own service, not in `BookServiceImpl`, so the Mockito tests do not change.

## Step 5 – One endpoint in BookController

The field, next to `bookService`:

```java
    @Autowired
    private RecommendationService recommendationService;
```

The method, at the end of the class:

```java
    // GET /books/1/next-read: the AI recommends what to read after this book
    @GetMapping("/books/{bookId}/next-read")
    public ResponseEntity<BookSuggestion> getNextRead(@PathVariable("bookId") int bookId) {
        return ResponseEntity.ok(recommendationService.getNextRead(bookId));
    }
```

No security code: every `/books` URL already needs a token, so this one does too.

## Run and test

```bash
export AI_API_KEY="your-key"
mvn spring-boot:run
```

| # | Postman | Expected |
|---|---|---|
| 1 | `POST /auth/register` body `{ "username": "ravi", "password": "ravi123", "role": "USER" }` | `User registered successfully` |
| 2 | `POST /auth/login`, same body | `{ "token": "..." }`. Copy the token |
| 3 | `GET /books/1/next-read`, Authorization → Bearer Token | **200**, a book from our list to read after *Harry Potter and the Sorcerer's Stone*, with its `bookId` |
| 4 | `GET /books/{that bookId}` | **200**, the suggested book really is in Goodreads |
| 4b | `GET /books/4/next-read` | **200**, a different pick for *East of Eden* |
| 5 | `GET /books/999/next-read` | **404** `Book not found with id: 999`. No AI call was made |

`mvn test` still passes: `src/test/resources/application.properties` (already given) holds a dummy key, and the tests never call the AI.

---

## Common mistakes

| Mistake | What happens, and the fix |
|---|---|
| No token in Postman | Rejected before the controller. Log in and add the Bearer token |
| Putting `BookSuggestion` in `entity` | It is not a table. It goes in `model` |
| A slot name that does not match `.param(...)` | The call fails saying the variable is missing. Names must match exactly |
| Forgetting to leave out the finished book | The AI may suggest the same book back. Keep the `filter` |
| Adding the AI code to `BookServiceImpl` | The Mockito tests break. Keep it in its own service |
| `ClassNotFoundException` or `NoClassDefFoundError` at startup | Old compiled files in `target/`. Run `mvn clean spring-boot:run` |
| `Database may be already in use` / `The file is locked` | Another run of the app is still open. Stop it (Ctrl+C, or `kill` the java process), then start again |
| `Port 8080 was already in use` | Same cause: an old run is still open. `fuser -k 8080/tcp`, then start again |

**Practice:** add `String genre` to `BookSuggestion` (field, getter, setter) and call again. The AI fills it in, because the class is the contract.

**Think about it:** the AI is asked to choose from our list, but it is still an AI. How would you check, in Java, that the `bookId` it returned really exists? (Hint: you already have `findById`.)
