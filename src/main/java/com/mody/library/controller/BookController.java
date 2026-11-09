package com.mody.library.controller;

import com.mody.library.controller.dto.BookCopyResponse;
import com.mody.library.controller.dto.BookResponse;
import com.mody.library.controller.dto.CreateBookRequest;
import com.mody.library.controller.dto.UpdateBookRequest;
import com.mody.library.exception.BookNotFoundException;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.service.BookService;
import com.mody.library.service.LibraryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/books")
public class BookController
{
    private final LibraryService libraryService;
    private final BookService bookService;

    public BookController(LibraryService libraryService, BookService bookService)
    {
        this.libraryService = libraryService;
        this.bookService = bookService;
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<BookResponse> findBookByIsbn(@PathVariable String isbn)
    {
        Book book = libraryService.findBookByIsbn(isbn)
                .orElseThrow(() -> new BookNotFoundException("Book not found."));

        return ResponseEntity.ok(toResponse(book));
    }

    @GetMapping
    public List<BookResponse> findAll()
    {
        return libraryService.findAllBooks()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/{isbn}/copies")
    public List<BookCopyResponse> findBookCopies(@PathVariable String isbn)
    {
        return libraryService.findBookCopies(isbn)
                .stream()
                .map(copy -> new BookCopyResponse(copy.getId(), copy.getStatus()))
                .toList();
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(@Valid @RequestBody CreateBookRequest request )
    {
        Book book = new Book(
                request.isbn(),
                request.title(),
                request.author(),
                request.publicationYear()
        );

        Book savedBook = bookService.add(book);

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(savedBook));
    }

    @PostMapping("/{isbn}/copies")
    public ResponseEntity<BookCopyResponse>  addBookCopy(@PathVariable String isbn)
    {
        BookCopy bookCopy = libraryService.addBookCopy(isbn);

        BookCopyResponse response = new BookCopyResponse(bookCopy.getId(), bookCopy.getStatus());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{isbn}")
    public ResponseEntity<BookResponse> updateBook(
            @PathVariable @NotBlank(message = "ISBN is required.") String isbn,
            @Valid @RequestBody UpdateBookRequest request )
    {
        Book book = new Book(
                isbn,
                request.title(),
                request.author(),
                request.publicationYear()
        );

        Book updatedBook = bookService.update(book);

        return ResponseEntity.ok(toResponse(updatedBook));
    }

    @DeleteMapping("/{isbn}")
    public ResponseEntity<BookResponse> deleteBook(
            @PathVariable
            @NotBlank(message = "ISBN is required.") String isbn )
    {
        bookService.delete(isbn);

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{isbn}/copies/{copyId}")
    public ResponseEntity<Void> deleteBookCopy(@PathVariable String isbn, @PathVariable UUID copyId)
    {
        libraryService.deleteBookCopy(isbn, copyId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{isbn}/copies/{copyId}/lost")
    public ResponseEntity<Void> markBookCopyAsLost(@PathVariable String isbn,
                                                   @PathVariable UUID copyId)
    {
        libraryService.markBookCopyAsLost(copyId);

        return ResponseEntity.noContent().build();
    }

    private BookResponse toResponse(Book book)
    {
        return new BookResponse(
                book.getIsbn(),
                book.getTitle(),
                book.getAuthor(),
                book.getPublicationYear()
        );
    }
}
