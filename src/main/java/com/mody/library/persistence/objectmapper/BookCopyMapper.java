package com.mody.library.persistence.objectmapper;

import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.persistence.entity.BookCopyEntity;
import com.mody.library.persistence.entity.BookEntity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class BookCopyMapper
{
    private final BookMapper bookMapper;

    public BookCopyMapper(BookMapper bookMapper)
    {
        this.bookMapper = bookMapper;
    }

    public BookCopyEntity toEntity(BookCopy bookCopy)
    {
        Objects.requireNonNull(bookCopy, "Book copy cannot be null.");

        BookEntity bookEntity = bookMapper.toEntity(bookCopy.getBook());

        return new BookCopyEntity(
                bookCopy.getId(),
                bookEntity,
                bookCopy.getStatus()
        );
    }

    public BookCopy toDomain(BookCopyEntity bookCopyEntity)
    {
        Objects.requireNonNull(bookCopyEntity, "Book copy entity cannot be null.");

        Book book = bookMapper.toDomain(bookCopyEntity.getBook());

        return  BookCopy.reconstruct(
                bookCopyEntity.getId(),
                book,
                bookCopyEntity.getStatus()
        );
    }
}
