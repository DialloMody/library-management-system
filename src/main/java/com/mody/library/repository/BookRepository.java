package com.mody.library.repository;

import com.mody.library.model.Book;

import java.util.List;
import java.util.Optional;

public interface BookRepository
{
    void save(Book book);

    Optional<Book> findByIsbn(String isbn);

    List<Book> findAll();

    void delete(String isbn);
}
