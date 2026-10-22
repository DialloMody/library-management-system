package com.mody.library.controller;

import com.mody.library.controller.dto.BookResponse;
import com.mody.library.model.Book;
import com.mody.library.service.LibraryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final LibraryService libraryService;

    public BookController(LibraryService libraryService) {
        this.libraryService = libraryService;
    }

    @GetMapping("/{isbn}")
    public ResponseEntity<BookResponse> findBookByIsbn(@PathVariable String isbn)
    {
        return libraryService.findBookByIsbn(isbn)
                .map(this::toResponse)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<BookResponse> findAll()
    {
        return libraryService.findAllBooks()
                .stream()
                .map(this::toResponse)
                .toList();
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
