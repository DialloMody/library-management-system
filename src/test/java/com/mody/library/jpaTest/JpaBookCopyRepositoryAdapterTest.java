package com.mody.library.jpaTest;

import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.persistence.objectmapper.BookCopyMapper;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.repository.BookCopyJpaRepository;
import com.mody.library.persistence.repository.BookJpaRepository;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.persistence.repositoryadapter.JpaBookCopyRepositoryAdapter;
import com.mody.library.persistence.repositoryadapter.JpaBookRepositoryAdapter;
import com.mody.library.repository.BookCopyRepository;
import com.mody.library.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public class JpaBookCopyRepositoryAdapterTest
{
    @Autowired
    private LoanJpaRepository loanJpaRepository;

    @Autowired
    private BookJpaRepository bookJpaRepository;

    @Autowired
    private BookMapper bookMapper;

    private BookRepository bookRepository;

    @Autowired
    private BookCopyJpaRepository bookCopyJpaRepository;

    @Autowired
    private BookCopyMapper bookCopyMapper;

    private BookCopyRepository bookCopyRepository;

    @BeforeEach
    void setUp()
    {
        bookRepository = new JpaBookRepositoryAdapter(bookJpaRepository, bookMapper);

        bookCopyRepository = new JpaBookCopyRepositoryAdapter(bookCopyJpaRepository, bookCopyMapper);

        loanJpaRepository.deleteAll();
        bookCopyJpaRepository.deleteAll();
        bookJpaRepository.deleteAll();
    }

    @Test
    void shouldSaveAndFindBookCopy()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);

        bookCopyRepository.save(bookCopy);

        Optional<BookCopy> result =
                bookCopyRepository.findById(bookCopy.getId());

        assertTrue(result.isPresent());

        BookCopy loadedCopy = result.get();

        assertEquals(bookCopy.getId(), loadedCopy.getId());
        assertEquals(book.getIsbn(), loadedCopy.getBook().getIsbn());
        assertEquals(book.getAuthor(), loadedCopy.getBook().getAuthor());
        assertEquals(book.getTitle(), loadedCopy.getBook().getTitle());
        assertEquals(book.getPublicationYear(), loadedCopy.getBook().getPublicationYear());
        assertEquals(bookCopy.getStatus(), loadedCopy.getStatus());
    }

    @Test
    void shouldSaveAndFindAllBookCopies()
    {
        Book book1 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book book2 = new Book(
                "978-0-06-112008-4",
                "To Kill a Mockingbird",
                "Harper Lee",
                1960
        );

        bookRepository.save(book1);
        bookRepository.save(book2);

        BookCopy bookCopy1 = new BookCopy(book1);
        BookCopy bookCopy2 = new BookCopy(book2);

        bookCopyRepository.save(bookCopy1);
        bookCopyRepository.save(bookCopy2);

        List<BookCopy> bookCopies = bookCopyRepository.findAll();

        assertEquals(2, bookCopies.size());
        assertTrue(bookCopies.contains(bookCopy1));
        assertTrue(bookCopies.contains(bookCopy2));
    }

    @Test
    void shouldFindBookCopiesByBookIsbn()
    {
        Book book = new Book(
                "978-0-06-112008-4",
                "To Kill a Mockingbird",
                "Harper Lee",
                1960
        );
        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        List<BookCopy> bookCopies = bookCopyRepository.findByBookIsbn(book.getIsbn());

        assertEquals(1, bookCopies.size());
        assertEquals(bookCopy.getId(), bookCopies.get(0).getId());
        assertEquals(book.getIsbn(), bookCopies.get(0).getBook().getIsbn());
    }

    @Test
    void shouldFindAvailableBookCopyByBookIsbn()
    {
        Book book = new Book(
                "978-0-06-112008-4",
                "To Kill a Mockingbird",
                "Harper Lee",
                1960
        );
        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        Optional<BookCopy> result = bookCopyRepository.findAvailableByBookIsbn(book.getIsbn());

        assertTrue(result.isPresent());
        assertEquals(bookCopy.getId(), result.get().getId());
    }

    @Test
    void shouldDeleteBookCopy()
    {
        Book book = new Book(
                "978-0-06-112008-4",
                "To Kill a Mockingbird",
                "Harper Lee",
                1960
        );
        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopyRepository.save(bookCopy);

        List<BookCopy> bookCopies = bookCopyRepository.findAll();
        assertEquals(1, bookCopies.size());

        bookCopyRepository.delete(bookCopy.getId());
        Optional<BookCopy> result = bookCopyRepository.findById(bookCopy.getId());
        assertTrue(result.isEmpty());
    }

    @Test
    void shouldNotFindBorrowedBookCopyByBookIsbn()
    {
        Book book = new Book(
                "978-0-06-112008-4",
                "To Kill a Mockingbird",
                "Harper Lee",
                1960
        );

        bookRepository.save(book);

        BookCopy bookCopy = new BookCopy(book);
        bookCopy.borrow();

        bookCopyRepository.save(bookCopy);

        Optional<BookCopy> result = bookCopyRepository.findAvailableByBookIsbn(book.getIsbn());
        assertTrue(result.isEmpty());
    }
}
