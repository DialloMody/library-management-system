package com.mody.library.controller;

import com.mody.library.exception.BookAlreadyExistsException;
import com.mody.library.exception.BookCopyNotFoundException;
import com.mody.library.exception.BookNotFoundException;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.repository.BookRepository;
import com.mody.library.service.BookService;
import com.mody.library.service.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookController.class)
public class BookControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibraryService libraryService;

    @MockitoBean
    private BookService bookService;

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

    @Test
    void shouldCreateBookSuccessfully() throws Exception
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        when(bookService.add(any(Book.class))).thenReturn(book);

        String requestBody = """
                {
                    "isbn": "9780134685991",
                    "title": "Effective Java",
                    "author": "Joshua Bloch",
                    "publicationYear": 2018
                }""";

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.title").value(book.getTitle()))
                .andExpect(jsonPath("$.author").value(book.getAuthor()))
                .andExpect(jsonPath("$.publicationYear").value(book.getPublicationYear()));

        verify(bookService).add(any(Book.class));
    }

    @Test
    void shouldReturnConflictWhenBookAlreadyExists() throws Exception
    {
        String isbn = "9780134685991";

        when(bookService.add(any(Book.class))).thenThrow(new BookAlreadyExistsException("Book already exists."));

        String requestBody = """
                {
                    "isbn": "9780134685991",
                    "title": "Effective Java",
                    "author": "Joshua Bloch",
                    "publicationYear": 2018
                }""";

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Book already exists."));
    }

    @Test
    void shouldReturnBadRequestWhenTitleIsMissing() throws Exception
    {
        String requestBody = """
                {
                    "isbn": "9780134685991",
                    "author": "Joshua Bloch",
                    "publicationYear": 2018
                }
        """;

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Title is required."));

        verifyNoInteractions(bookService);
    }

    @Test
    void shouldReturnBadRequestWhenPublicationYearIsInvalid() throws Exception
    {
        String requestBody = """
                {
                "isbn": "9780134685991",
                "title": "Effective Java",
                "author": "Joshua Bloch",
                "publicationYear": -1
            }
            """;

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Publication year must be positive."));

        verifyNoInteractions(bookService);
    }

    @Test
    void shouldReturnBadRequestWhenIsbnIsBlank() throws Exception
    {
        String requestBody = """
                {
                    "isbn": " ",
                    "title": "Effective Java",
                    "author": "Joshua Bloch",
                    "publicationYear": 2018
                }
        """;

        mockMvc.perform(post("/api/books")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("ISBN is required."));

        verifyNoInteractions(bookService);
    }

    @Test
    void shouldReturnBadRequestWhenAuthorIsBlank() throws Exception
    {
        String requestBody = """
            {
                "isbn": "9780134685991",
                "title": "Effective Java",
                "author": " ",
                "publicationYear": 2018
            }
            """;

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Author is required."));

        verifyNoInteractions(bookService);
    }

    @Test
    void shouldUpdateBookSuccessfully() throws Exception
    {
        Book updatedBook = new Book(
                "9780134685991",
                "Effective Java, Third Edition",
                "Joshua Bloch",
                2018
        );

        when(bookService.update(any(Book.class)))
                .thenReturn(updatedBook);

        mockMvc.perform(put("/api/books/{isbn}", updatedBook.getIsbn())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                                "title": "Effective Java, Third Edition",
                                "author": "Joshua Bloch",
                                "publicationYear": 2018
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("9780134685991"))
                .andExpect(jsonPath("$.title").value("Effective Java, Third Edition"))
                .andExpect(jsonPath("$.author").value("Joshua Bloch"))
                .andExpect(jsonPath("$.publicationYear").value(2018));

        verify(bookService, times(1)).update(any(Book.class));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingBookThatDoesNotExist() throws Exception
    {
        when(bookService.update(any(Book.class))).thenThrow(
                new BookNotFoundException("Not Found"));

        mockMvc.perform(put("/api/books/{isbn}", "9780134685991")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                                {
                                    "title": "Effective Java, Third Edition",
                                    "author": "Joshua Bloch",
                                    "publicationYear": 2018
                                }
                                """
                ))
                .andExpect(status().isNotFound());

        verify(bookService, times(1)).update(any(Book.class));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingBookWithBlankTitle() throws Exception
    {
        mockMvc.perform(put("/api/books/{isbn}", "9780134685991")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                                {
                                     "title": " ",
                                     "author": "Joshua Bloch",
                                     "publicationYear": 2018
                                }
                                """
                ))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).update(any(Book.class));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingBookWithBlankAuthor() throws Exception
    {
        mockMvc.perform(put("/api/books/{isbn}", "9780134685991")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                                {
                                    "title": "Effective Java, Third Edition",
                                    "author": " ",
                                    "publicationYear": 2018
                                }
                                """
                ))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).update(any(Book.class));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingBookWithInvalidPublicationYear() throws Exception
    {
        mockMvc.perform(put("/api/books/{isbn}", "9780134685991")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                                {
                                    "title": "Effective Java, Third Edition",
                                    "author": "Joshua Bloch",
                                    "publicationYear": 0
                                }
                                """
                ))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).update(any(Book.class));
    }

    @Test
    void shouldReturnBadRequestWhenUpdatingBookWithBlankIsbn() throws Exception
    {
        mockMvc.perform(put("/api/books/{isbn}", " ")
        .contentType(MediaType.APPLICATION_JSON)
                .content(
                        """
                                {
                                    "title": "Effective Java, Third Edition",
                                    "author": "Joshua Bloch",
                                    "publicationYear": 2018
                                }
                                """
                ))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).update(any(Book.class));
    }

    @Test
    void shouldDeleteBookSuccessfully() throws Exception
    {
        mockMvc.perform(delete("/api/books/{isbn}", "9780134685991"))
                .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturnNotFoundWhenDeletingBookThatDoesNotExist() throws Exception
    {
        String isbn = "9780134685991";

        doThrow(new BookNotFoundException("Book not found.")).when(bookService).delete(isbn);

        mockMvc.perform(delete("/api/books/{isbn}", isbn))
                .andExpect(status().isNotFound());

        verify(bookService).delete(isbn);
    }

    @Test
    void shouldReturnBadRequestWhenDeletingBookWithBlankIsbn() throws Exception
    {
        mockMvc.perform(delete("/api/books/{isbn}", " "))
                .andExpect(status().isBadRequest());

        verify(bookService, never()).delete(any(String.class));
    }

    @Test
    void shouldReturnBookCopiesByIsbn() throws Exception
    {
        String isbn = "9780134685991";

        List<BookCopy> copies = List.of(
                new BookCopy(new Book(isbn, "Effective Java", "Joshua Bloch", 2018)),
                new BookCopy(new Book(isbn, "Effective Java", "Joshua Bloch", 2018))
        );

        when(libraryService.findBookCopies(isbn)).thenReturn(copies);

        mockMvc.perform(get("/api/books/{isbn}/copies", isbn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").exists())
                .andExpect(jsonPath("$[0].status").value("AVAILABLE"))
                .andExpect(jsonPath("$[1].id").exists())
                .andExpect(jsonPath("$[1].status").value("AVAILABLE"));

        verify(libraryService).findBookCopies(isbn);

    }

    @Test
    void shouldReturnEmptyListWhenBookHasNoCopies() throws Exception
    {
        String isbn = "9780134685991";

        when(libraryService.findBookCopies(isbn)).thenReturn(List.of());

        mockMvc.perform(get("/api/books/{isbn}/copies", isbn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(libraryService).findBookCopies(isbn);
    }

    @Test
    void shouldCreateBookCopy() throws Exception
    {
        String isbn = "9780134685991";
        UUID copyId = UUID.randomUUID();

        BookCopy bookCopy = new BookCopy(
                new Book(isbn, "Effective Java", "Joshua Bloch", 2018)
        );

        when(libraryService.addBookCopy(isbn)).thenReturn(bookCopy);

        mockMvc.perform(post("/api/books/{isbn}/copies", isbn))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(bookCopy.getId().toString()))
                .andExpect(jsonPath("$.status").value("AVAILABLE"));

        verify(libraryService).addBookCopy(isbn);
    }

    @Test
    void shouldReturnNotFoundWhenAddingCopyToNonExistingBook() throws Exception
    {
        String isbn = "9780134685991";

        when(libraryService.addBookCopy(isbn)).thenThrow(new BookNotFoundException("Book not found."));

        mockMvc.perform(post("/api/books/{isbn}/copies", isbn))
                .andExpect(status().isNotFound());

        verify(libraryService).addBookCopy(isbn);
    }

    @Test
    void shouldDeleteBookCopy() throws Exception
    {
        String isbn = "9780134685991";
        UUID copyId = UUID.randomUUID();

        doNothing().when(libraryService).deleteBookCopy(isbn, copyId);

        mockMvc.perform( delete("/api/books/{isbn}/copies/{copyId}", isbn, copyId))
                .andExpect(status().isNoContent());

        verify(libraryService).deleteBookCopy(isbn, copyId);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingNonExistingBookCopy() throws Exception
    {
        String isbn = "9780134685991";
        UUID copyId = UUID.randomUUID();

        doThrow(new BookCopyNotFoundException("Book copy not found."))
                .when(libraryService).deleteBookCopy(isbn, copyId);

        mockMvc.perform(delete( "/api/books/{isbn}/copies/{copyId}",
                isbn,
                copyId
        ))
                .andExpect(status().isNotFound());

        verify(libraryService).deleteBookCopy(isbn, copyId);
    }

    @Test
    void shouldMarkBookCopyAsLost() throws Exception
    {
        String isbn = "9780134685991";

        UUID copyId = UUID.randomUUID();

        doNothing().when(libraryService).markBookCopyAsLost(copyId);

        mockMvc.perform(patch("/api/books/{isbn}/copies/{copyId}/lost", isbn, copyId))
                .andExpect(status().isNoContent());

        verify(libraryService).markBookCopyAsLost(copyId);
    }

    @Test
    void shouldReturnNotFoundWhenMarkingNonExistingBookCopyAsLost() throws Exception
    {
        String isbn = "9780134685991";
        UUID copyId = UUID.randomUUID();

        doThrow(new BookCopyNotFoundException("Book copy not found."))
                .when(libraryService).markBookCopyAsLost(copyId);

        mockMvc.perform(patch("/api/books/{isbn}/copies/{copyId}/lost", isbn, copyId))
                .andExpect(status().isNotFound());

        verify(libraryService).markBookCopyAsLost(copyId);
    }
}
