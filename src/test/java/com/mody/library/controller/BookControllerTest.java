package com.mody.library.controller;

import com.mody.library.exception.BookNotFoundException;
import com.mody.library.model.Book;
import com.mody.library.service.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
public class BookControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibraryService libraryService;

    @Test
    void shouldReturnBookWhenBookExists() throws Exception
    {
        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );


        when(libraryService.findBookByIsbn(book.getIsbn())).thenReturn(Optional.of(book));

        mockMvc.perform(get("/api/books/{isbn}", book.getIsbn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.title").value(book.getTitle()))
                .andExpect(jsonPath("$.author").value(book.getAuthor()))
                .andExpect(jsonPath("$.publicationYear").value(book.getPublicationYear()));
    }

    @Test
    void shouldReturnNotFoundWhenBookDoesNotExist() throws Exception
    {
        String isbn = "978-00000000000";

        when(libraryService.findBookByIsbn(isbn)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/books/{isbn}", isbn))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Book not found."));
    }

    @Test
    void shouldFindAllBooks() throws Exception
    {
        Book firstBook = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        Book secondBook = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        when(libraryService.findAllBooks()).thenReturn(List.of(firstBook, secondBook));

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].isbn").value(firstBook.getIsbn()))
                .andExpect(jsonPath("$[0].title").value(firstBook.getTitle()))
                .andExpect(jsonPath("$[1].isbn").value(secondBook.getIsbn()))
                .andExpect(jsonPath("$[1].title").value(secondBook.getTitle()));
    }

    @Test
    void shouldReturnErrorResponseWhenBookNotFoundExceptionIsThrown() throws Exception
    {
        String isbn = "978-00000000000";

        when(libraryService.findBookByIsbn(isbn)).thenThrow(new BookNotFoundException("Book not found!"));

        mockMvc.perform(get("/api/books/{isbn}", isbn))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Book not found!"));
    }

    @Test
    void shouldReturnEmptyListWhenNoBooksExist() throws Exception
    {
        when(libraryService.findAllBooks()).thenReturn(List.of());

        mockMvc.perform(get("/api/books"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

    }
}
