package com.mody.library.repository;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class InMemoryBookCopyRepositoryTest
{
    private InMemoryBookCopyRepository repository;

    @BeforeEach
    void  setUp()
    {
        repository = new InMemoryBookCopyRepository();
    }

    @Test
    void shouldSaveBookCopy()
    {
        BookCopy bookCopy = createBookCopy();
        repository.save(bookCopy);
        List<BookCopy> copies = repository.findAll();

        assertEquals(1, copies.size());
        assertEquals(bookCopy, copies.get(0));
    }

    @Test
    void shouldFindBookCopyById()
    {
        BookCopy bookCopy = createBookCopy();
        repository.save(bookCopy);

        Optional<BookCopy> result = repository.findById(bookCopy.getId());
        assertTrue(result.isPresent());
        assertEquals(bookCopy, result.get());
    }

    @Test
    void shouldReturnEmptyWhenBookCopyDoesNotExist()
    {
        UUID id =  UUID.randomUUID();

        Optional<BookCopy> result = repository.findById(id);
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldReturnAllBookCopies()
    {
        Book book1 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy1 = new BookCopy(book1);

        Book book2 = new Book(
                "9782070612758",
                "Le Petit Prince",
                "Antoine de Saint-Exupéry",
                1943
        );

        BookCopy bookCopy2 = new BookCopy(book2);

        repository.save(bookCopy1);
        repository.save(bookCopy2);

        List<BookCopy> copies = repository.findAll();

        assertEquals(2, copies.size());
        assertTrue(copies.contains(bookCopy1));
        assertTrue(copies.contains(bookCopy2));

    }

    @Test
    void shouldFindCopiesByBookIsbn()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);
        repository.save(bookCopy);

        List<BookCopy> result =  repository.findByBookIsbn(book.getIsbn());

        assertEquals(1, result.size());
        assertTrue(result.contains(bookCopy));
    }

    @Test
    void shouldReturnEmptyListWhenNoCopiesMatchBookIsbn()
    {
        String isbn = "9782717721133";

        List<BookCopy> result = repository.findByBookIsbn(isbn);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldFindAvailableCopyByBookIsbn()
    {
        BookCopy bookCopy = createBookCopy();
        repository.save(bookCopy);

        Optional<BookCopy> resultat = repository.findAvailableByBookIsbn(bookCopy.getBook().getIsbn());

        assertTrue(resultat.isPresent());
        assertEquals(bookCopy, resultat.get());
        assertEquals(BookCopyStatus.AVAILABLE, resultat.get().getStatus());
    }

    @Test
    void shouldReturnEmptyWhenNoAvailableCopyExists()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);
        bookCopy.borrow();
        repository.save(bookCopy);
        Optional<BookCopy> result = repository.findAvailableByBookIsbn(book.getIsbn());

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldIgnoreBorrowedCopyWhenFindingAvailableCopy()
    {
        Book book = createBook();

        BookCopy borrowedCopy = new BookCopy(book);
        borrowedCopy.borrow();

        BookCopy availableCopy = new BookCopy(book);

        repository.save(borrowedCopy);
        repository.save(availableCopy);

        Optional<BookCopy> result =
                repository.findAvailableByBookIsbn(book.getIsbn());

        assertTrue(result.isPresent());
        assertEquals(availableCopy, result.get());
    }

    @Test
    void shouldRejectNullIsbnWhenFindingAvailableCopy()
    {
        NullPointerException exception = assertThrows(
                NullPointerException.class,
                () -> repository.findAvailableByBookIsbn(null)
        );

        assertEquals(
                "Book ISBN cannot be null.",
                exception.getMessage()
        );
    }

    @Test
    void shouldRejectBlankIsbnWhenFindingAvailableCopy()
    {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> repository.findAvailableByBookIsbn("")
        );

        assertEquals(
                "Book ISBN cannot be blank.",
                exception.getMessage()
        );
    }

    @Test
    void shouldDeleteBookCopy()
    {
        BookCopy bookCopy = createBookCopy();
        repository.save(bookCopy);
        List<BookCopy> copies = repository.findAll();
        assertEquals(1, copies.size());
        repository.delete(bookCopy.getId());
        assertEquals(0, repository.findAll().size());

    }

    @Test
    void shouldRejectNullBookCopy()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.save(null));
        assertEquals("Book copy cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIdWhenFindingBookCopy()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.findById(null));
        assertEquals("Book copy ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIdWhenDeletingBookCopy()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> repository.delete(null));
        assertEquals("Book copy ID cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullIsbnWhenFindingCopies()
    {
        NullPointerException e =  assertThrows(NullPointerException.class, () -> repository.findByBookIsbn(null));
        assertEquals("Book ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankIsbnWhenFindingCopies()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> repository.findByBookIsbn(""));
        assertEquals("Book ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldReturnUnmodifiableListFromFindAll()
    {
        BookCopy bookCopy = createBookCopy();
        repository.save(bookCopy);

        List<BookCopy> copies = repository.findAll();
        assertThrows(UnsupportedOperationException.class, copies::clear);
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

    private BookCopy createBookCopy()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        return new BookCopy(book);
    }

}
