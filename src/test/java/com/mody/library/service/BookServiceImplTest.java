package com.mody.library.service;

import com.mody.library.exception.BookAlreadyExistsException;
import com.mody.library.model.Book;
import com.mody.library.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceImplTest
{
    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookServiceImpl bookService;

    @Test
    void shouldAddBookSuccessfully()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book result = bookService.add(book);

        assertEquals(result, book);
        verify(bookRepository).save(book);
    }

    @Test
    void shouldThrowWhenBookAlreadyExists()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        when(bookRepository.findByIsbn(book.getIsbn())).thenReturn(Optional.of(book));

        BookAlreadyExistsException exception = assertThrows(BookAlreadyExistsException.class, () -> bookService.add(book));

        assertEquals("Book already exists.", exception.getMessage());

        verify(bookRepository).findByIsbn(book.getIsbn());
        verify(bookRepository, never()).save(any(Book.class));
    }
}
