package com.mody.library.repository;

import com.mody.library.model.BookCopy;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookCopyRepository
{
    void save(BookCopy bookCopy);

    Optional<BookCopy> findById(UUID id);

    List<BookCopy> findAll();

    List<BookCopy> findByBookIsbn(String isbn);

    Optional<BookCopy> findAvailableByBookIsbn(String isbn);

    void delete(UUID id);

//    List<BookCopy> findAvailableCopiesByBookIsbn(String isbn);

}
