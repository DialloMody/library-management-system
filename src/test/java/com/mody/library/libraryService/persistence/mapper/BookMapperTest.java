package com.mody.library.libraryService.persistence.mapper;

import com.mody.library.model.Book;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.entity.BookEntity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class BookMapperTest
{
    private final BookMapper bookMapper = new BookMapper();

    @Test
    void shouldMapBookToBookEntity()
    {
        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookEntity entity = bookMapper.toEntity(book);

        assertEquals("9780134685991", entity.getIsbn());
        assertEquals("Effective Java", entity.getTitle());
        assertEquals("Joshua Bloch", entity.getAuthor());
        assertEquals(2018, entity.getPublicationYear());
    }

    @Test
    void shouldMapBookEntityToBook()
    {
        BookEntity bookEntity = new BookEntity(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book book = bookMapper.toDomain(bookEntity);

        assertEquals(bookEntity.getIsbn(), book.getIsbn());
        assertEquals(bookEntity.getTitle(), book.getTitle());
        assertEquals(bookEntity.getAuthor(), book.getAuthor());
        assertEquals(bookEntity.getPublicationYear(), book.getPublicationYear());
    }

    @Test
    void shouldRejectNullBook()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> bookMapper.toEntity(null));
        assertEquals("Book cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectNullBookEntity()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> bookMapper.toDomain(null));
        assertEquals("BookEntity cannot be null.", e.getMessage());
    }
}
