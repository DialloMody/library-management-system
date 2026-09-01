package com.mody.library.repository;

import com.mody.library.model.Book;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryBookRepositoryTest
{
    private InMemoryBookRepository repository;

    @BeforeEach
    void setUp()
    {
        repository = new InMemoryBookRepository();
    }

    @Test
    void shouldSaveBook()
    {
        Book book = createBook();
        repository.save(book);

        List<Book> books = repository.findAll();

        assertEquals(1, books.size());
        assertTrue(books.contains(book));
    }

    @Test
    void shouldFindBookByIsbn()
    {
        Book book = createBook();
        repository.save(book);

        Optional<Book> result = repository.findByIsbn(book.getIsbn());

        assertTrue(result.isPresent());
        assertEquals(book, result.get());
    }

    @Test
    void shouldReturnEmptyWhenBookDoesNotExist()
    {
        String isbn = "isbn";
        Optional<Book> result = repository.findByIsbn(isbn);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllBooks()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book book1 = new Book(
                "9782070612758",
                "Le Petit Prince",
                "Antoine de Saint-Exupéry",
                1943
        );

        repository.save(book);
        repository.save(book1);

        List<Book> books = repository.findAll();

        assertEquals(2, books.size());
        assertTrue(books.contains(book));
        assertTrue(books.contains(book1));
    }

    @Test
    void shouldDeleteBook()
    {
        Book book = createBook();

        repository.save(book);
        assertEquals(1, repository.findAll().size());

        repository.delete(book.getIsbn());
        assertEquals(0, repository.findAll().size());
    }

    @Test
    void shouldRejectNullBook()
    {
        Book book = null;

        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.save(book));
        assertEquals("Book cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIsbnWhenFindingBook()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findByIsbn(null));
        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIsbnWhenDeletingBook()
    {
        NullPointerException e =  assertThrows(NullPointerException.class, () -> repository.delete(null));
        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankIsbnWhenFindingBook()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> repository.findByIsbn(""));
        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldRejectBlankIsbnWhenDeletingBook()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> repository.delete(""));
        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldReturnUnmodifiableListFromFindAll()
    {
        Book book = createBook();
        repository.save(book);
        List<Book> books = repository.findAll();

        assertThrows(UnsupportedOperationException.class, books::clear);
    }

    private Book createBook()
    {
        return new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );
    }
}
