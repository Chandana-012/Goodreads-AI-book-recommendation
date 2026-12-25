package com.example.goodreads.serviceimpl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.goodreads.entity.Author;
import com.example.goodreads.entity.Book;
import com.example.goodreads.entity.Publisher;
import com.example.goodreads.exception.AuthorNotFoundException;
import com.example.goodreads.exception.BookNotFoundException;
import com.example.goodreads.exception.PublisherNotFoundException;
import com.example.goodreads.repository.AuthorRepository;
import com.example.goodreads.repository.BookRepository;
import com.example.goodreads.repository.PublisherRepository;

@ExtendWith(MockitoExtension.class)
public class BookServiceImplTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private PublisherRepository publisherRepository;

    @Mock
    private AuthorRepository authorRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    // ---------- getBookById() ----------

    @Test
    @DisplayName("getBookById(2) when book exists -> returns the book")
    public void testGetBookById_WhenBookExists_ShouldReturnBook() {
        // ARRANGE
        Book fakeBook = new Book(2, "Life of Pi", "life_of_pi.jpg");
        when(bookRepository.findById(2)).thenReturn(Optional.of(fakeBook));

        // ACT
        Book result = bookService.getBookById(2);

        // ASSERT
        assertEquals("Life of Pi", result.getName());
        verify(bookRepository).findById(2);
    }

    @Test
    @DisplayName("getBookById(999) when book missing -> throws BookNotFoundException")
    public void testGetBookById_WhenBookNotFound_ShouldThrowException() {
        // ARRANGE
        when(bookRepository.findById(999)).thenReturn(Optional.empty());

        // ACT + ASSERT
        BookNotFoundException exception = assertThrows(
                BookNotFoundException.class,
                () -> bookService.getBookById(999));

        assertEquals("Book not found with id: 999", exception.getMessage());
    }

    // ---------- addBook() ----------

    @Test
    @DisplayName("addBook() with valid publisher and authors -> saves the book")
    public void testAddBook_WhenPublisherAndAuthorsExist_ShouldSaveBook() {
        // ARRANGE: the book that comes from the request body
        Author author1 = new Author();
        author1.setAuthorId(1);
        Author author4 = new Author();
        author4.setAuthorId(4);

        Book newBook = new Book(0, "The Alchemist", "alchemist.jpg");
        newBook.setPublisher(new Publisher(5, null));
        newBook.setAuthors(List.of(author1, author4));

        // ARRANGE: what the fake repositories should return
        Publisher penguin = new Publisher(5, "Penguin Random House");
        Book savedBook = new Book(26, "The Alchemist", "alchemist.jpg");

        when(publisherRepository.findById(5)).thenReturn(Optional.of(penguin));
        when(authorRepository.findById(1)).thenReturn(Optional.of(author1));
        when(authorRepository.findById(4)).thenReturn(Optional.of(author4));
        when(bookRepository.save(newBook)).thenReturn(savedBook);

        // ACT
        Book result = bookService.addBook(newBook);

        // ASSERT
        assertEquals(26, result.getId());
        assertEquals("Penguin Random House", newBook.getPublisher().getPublisherName());
        verify(bookRepository, times(1)).save(newBook);
    }

    @Test
    @DisplayName("addBook() with unknown publisher -> throws, book is NOT saved")
    public void testAddBook_WhenPublisherNotFound_ShouldThrowAndNotSave() {
        // ARRANGE
        Book newBook = new Book(0, "The Alchemist", "alchemist.jpg");
        newBook.setPublisher(new Publisher(50, null));
        when(publisherRepository.findById(50)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(PublisherNotFoundException.class, () -> bookService.addBook(newBook));

        // VERIFY: save() must never be called
        verify(bookRepository, never()).save(any(Book.class));
    }

    @Test
    @DisplayName("addBook() when an author is missing -> throws AuthorNotFoundException, book is NOT saved")
    public void testAddBook_WhenSomeAuthorsNotFound_ShouldThrowAndNotSave() {
        // ARRANGE: request has authors 1 and 99, but only author 1 exists
        Author author1 = new Author();
        author1.setAuthorId(1);
        Author author99 = new Author();
        author99.setAuthorId(99);

        Book newBook = new Book(0, "The Alchemist", "alchemist.jpg");
        newBook.setPublisher(new Publisher(5, null));
        newBook.setAuthors(List.of(author1, author99));

        when(publisherRepository.findById(5))
                .thenReturn(Optional.of(new Publisher(5, "Penguin Random House")));
        when(authorRepository.findById(1)).thenReturn(Optional.of(author1));
        when(authorRepository.findById(99)).thenReturn(Optional.empty());

        // ACT + ASSERT
        AuthorNotFoundException exception = assertThrows(
                AuthorNotFoundException.class,
                () -> bookService.addBook(newBook));

        assertEquals("Author not found with id: 99", exception.getMessage());
        verify(bookRepository, never()).save(any(Book.class));
    }

    // ---------- deleteBook() ----------

    @Test
    @DisplayName("deleteBook(26) when book exists -> deleteById(26) is called")
    public void testDeleteBook_WhenBookExists_ShouldCallDeleteById() {
        // ARRANGE
        when(bookRepository.findById(26)).thenReturn(Optional.of(new Book(26, "The Alchemist", "alchemist.jpg")));

        // ACT
        bookService.deleteBook(26);

        // VERIFY: deleteBook() returns nothing, so we check the call instead
        verify(bookRepository, times(1)).deleteById(26);
    }

    @Test
    @DisplayName("deleteBook(999) when book missing -> throws, deleteById is NEVER called")
    public void testDeleteBook_WhenBookNotFound_ShouldNotCallDeleteById() {
        // ARRANGE
        when(bookRepository.findById(999)).thenReturn(Optional.empty());

        // ACT + ASSERT
        assertThrows(BookNotFoundException.class, () -> bookService.deleteBook(999));

        // VERIFY
        verify(bookRepository, never()).deleteById(anyInt());
    }
}
