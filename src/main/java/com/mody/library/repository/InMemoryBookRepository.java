package com.mody.library.repository;

import com.mody.library.model.Book;

import java.util.*;

public class InMemoryBookRepository implements BookRepository
{
    private final Map<String, Book> books = new HashMap<>();

    @Override
    public void save(Book book)
    {
        Objects.requireNonNull(book, "Book cannot be null.");
        books.put(book.getIsbn(), book);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");
        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        return Optional.ofNullable(books.get(isbn));
    }

    @Override
    public List<Book> findAll()
    {
        return List.copyOf(books.values());
    }

    @Override
    public void delete(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");
        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }
        books.remove(isbn);
    }
}
