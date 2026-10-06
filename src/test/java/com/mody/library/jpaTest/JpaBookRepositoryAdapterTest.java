package com.mody.library.jpaTest;

import com.mody.library.model.Book;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.repository.BookCopyJpaRepository;
import com.mody.library.persistence.repository.BookJpaRepository;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.persistence.repositoryadapter.JpaBookRepositoryAdapter;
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
public class JpaBookRepositoryAdapterTest
{
    @Autowired
    private LoanJpaRepository loanJpaRepository;

    @Autowired
    private BookCopyJpaRepository bookCopyJpaRepository;

    @Autowired
    private BookJpaRepository bookJpaRepository;

    @Autowired
    private BookMapper bookMapper;

    private JpaBookRepositoryAdapter bookRepositoryAdapter;

    @BeforeEach
    public void setUp()
    {
        bookRepositoryAdapter = new JpaBookRepositoryAdapter(bookJpaRepository, bookMapper);

        loanJpaRepository.deleteAll();
        bookCopyJpaRepository.deleteAll();
        bookJpaRepository.deleteAll();
    }

    @Test
    void shouldSaveAndFindBook()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        bookRepositoryAdapter.save(book);

        Optional<Book> result = bookRepositoryAdapter.findByIsbn("9780134685991");

        assertTrue(result.isPresent());

        Book savedBook = result.get();

        assertEquals(book.getIsbn(), savedBook.getIsbn());
        assertEquals(book.getAuthor(), savedBook.getAuthor());
        assertEquals(book.getTitle(), savedBook.getTitle());
        assertEquals(book.getPublicationYear(), savedBook.getPublicationYear());
    }

    @Test
    void shoulSaveFindAllBook()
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

        bookRepositoryAdapter.save(book1);
        bookRepositoryAdapter.save(book2);

        List<Book> books = bookRepositoryAdapter.findAll();

        assertEquals(2, books.size());
        assertTrue(books.contains(book1));
        assertTrue(books.contains(book2));

    }

    @Test
    void shoulDeleteBook()
    {
        Book book = new Book(
                "978-0-06-112008-4",
                "To Kill a Mockingbird",
                "Harper Lee",
                1960
        );

        bookRepositoryAdapter.save(book);

        List<Book> books1 = bookRepositoryAdapter.findAll();

        assertEquals(1,  books1.size());

        bookRepositoryAdapter.delete("978-0-06-112008-4");

        List<Book> remainingBooks = bookRepositoryAdapter.findAll();

        assertTrue(remainingBooks.isEmpty());
        assertTrue(bookRepositoryAdapter.findByIsbn("978-0-06-112008-4").isEmpty());
    }
}
