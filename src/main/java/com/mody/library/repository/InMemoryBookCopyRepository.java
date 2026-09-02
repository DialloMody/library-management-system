package com.mody.library.repository;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.model.BookCopy;

import java.util.*;

public class InMemoryBookCopyRepository implements BookCopyRepository
{
    private final Map<UUID, BookCopy> copies = new HashMap<>();

    @Override
    public void save(BookCopy bookCopy)
    {
        Objects.requireNonNull(bookCopy, "Book copy cannot be null.");
        copies.put(bookCopy.getId(), bookCopy);
    }

    @Override
    public Optional<BookCopy> findById(UUID id)
    {
        Objects.requireNonNull(id, "Book copy ID cannot be null.");
        return Optional.ofNullable(copies.get(id));
    }

    @Override
    public List<BookCopy> findAll()
    {
        return List.copyOf(copies.values());
    }

    @Override
    public List<BookCopy> findByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "Book ISBN cannot be null.");
        if (isbn.isBlank()) { throw new IllegalArgumentException("Book ISBN cannot be blank."); }

        return copies.values().stream()
                .filter(copy -> copy.getBook().getIsbn().equals(isbn))
                .toList();
    }

    @Override
    public Optional<BookCopy> findAvailableByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "Book ISBN cannot be null.");

        if (isbn.isBlank())
        {
            throw new IllegalArgumentException("Book ISBN cannot be blank.");
        }

        return copies.values()
                .stream()
                .filter(copy -> copy.getBook().getIsbn().equals(isbn)
                        && copy.getStatus() ==  BookCopyStatus.AVAILABLE)
                .findFirst();
    }

    @Override
    public void delete(UUID id)
    {
        Objects.requireNonNull(id, "Book copy ID cannot be null.");
        copies.remove(id);
    }
}
