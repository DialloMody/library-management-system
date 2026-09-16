package com.mody.library.persistence.objectmapper;

import com.mody.library.model.Book;
import com.mody.library.persistence.entity.BookEntity;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component
public class BookMapper
{
    public BookEntity toEntity(Book book)
    {
        Objects.requireNonNull(book, "Book cannot be null.");
        return new BookEntity(book.getIsbn(), book.getTitle(), book.getAuthor(), book.getPublicationYear());
    }

    public Book toDomain(BookEntity bookEntity)
    {
        Objects.requireNonNull(bookEntity, "BookEntity cannot be null.");
        return new Book(bookEntity.getIsbn(),  bookEntity.getTitle(), bookEntity.getAuthor(), bookEntity.getPublicationYear());
    }
}
