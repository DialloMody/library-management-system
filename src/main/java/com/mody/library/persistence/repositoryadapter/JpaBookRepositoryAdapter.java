package com.mody.library.persistence.repositoryadapter;

import com.mody.library.model.Book;
import com.mody.library.persistence.entity.BookEntity;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.repository.BookJpaRepository;
import com.mody.library.repository.BookRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Repository
public class JpaBookRepositoryAdapter implements BookRepository
{
    private final BookJpaRepository bookJpaRepository;
    private final BookMapper bookMapper;

    public JpaBookRepositoryAdapter(BookJpaRepository bookJpaRepository, BookMapper bookMapper)
    {
        this.bookJpaRepository = bookJpaRepository;
        this.bookMapper = bookMapper;
    }

    @Override
    public void save(Book book)
    {
        Objects.requireNonNull(book, "Book cannot be null.");

        BookEntity bookEntity = bookMapper.toEntity(book);

        bookJpaRepository.save(bookEntity);
    }

    @Override
    public Optional<Book> findByIsbn(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        return bookJpaRepository.findById(isbn)
                .map(bookMapper::toDomain);
    }

    @Override
    public List<Book> findAll()
    {
        return bookJpaRepository.findAll().stream().map(bookMapper::toDomain).toList();
    }

    @Override
    public void delete(String isbn)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");

        if (isbn.isBlank()) { throw new IllegalArgumentException("ISBN cannot be blank."); }

        bookJpaRepository.deleteById(isbn);
    }
}
