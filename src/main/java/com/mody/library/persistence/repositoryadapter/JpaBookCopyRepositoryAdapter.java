package com.mody.library.persistence.repositoryadapter;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.model.BookCopy;
import com.mody.library.persistence.objectmapper.BookCopyMapper;
import com.mody.library.persistence.repository.BookCopyJpaRepository;
import com.mody.library.repository.BookCopyRepository;
import org.springframework.stereotype.Repository;

import java.util.*;
@Repository
public class JpaBookCopyRepositoryAdapter implements BookCopyRepository
{
    private final BookCopyJpaRepository bookCopyJpaRepo;
    private final BookCopyMapper bookCopyMapper;

    public JpaBookCopyRepositoryAdapter(BookCopyJpaRepository bookCopyJpaRepository, BookCopyMapper bookCopyMapper)
    {
        this.bookCopyJpaRepo = bookCopyJpaRepository;
        this.bookCopyMapper = bookCopyMapper;
    }

    @Override
    public void save(BookCopy bookCopy)
    {
        Objects.requireNonNull(bookCopy, "Book copy cannot be null.");

        bookCopyJpaRepo.save(bookCopyMapper.toEntity(bookCopy));
    }

    @Override
    public Optional<BookCopy> findById(UUID id)
    {
        Objects.requireNonNull(id, "Book copy id cannot be null.");
        return bookCopyJpaRepo.findById(id).map(bookCopyMapper::toDomain);
    }

    @Override
    public List<BookCopy> findAll()
    {
        return bookCopyJpaRepo.findAll().stream().map(bookCopyMapper::toDomain).toList();
    }

    @Override
    public List<BookCopy> findByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank())
        { throw new IllegalArgumentException("ISBN cannot be blank."); }

        return bookCopyJpaRepo.findByBook_Isbn(isbn)
                .stream()
                .map(bookCopyMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<BookCopy> findAvailableByBookIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank())
        {
            throw new IllegalArgumentException("ISBN cannot be blank.");
        }

        return bookCopyJpaRepo.findByBook_IsbnAndStatus(isbn, BookCopyStatus.AVAILABLE)
                .map(bookCopyMapper::toDomain);
    }

    @Override
    public void delete(UUID id)
    {
        Objects.requireNonNull(id, "Book copy id cannot be null.");

        if (bookCopyJpaRepo.existsById(id))
        {
            bookCopyJpaRepo.deleteById(id);
        }
        else
        {
            throw new IllegalStateException("Book copy with id " + id + " does not exist.");
        }
    }
}
