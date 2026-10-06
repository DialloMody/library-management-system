package com.mody.library.libraryService.persistence.mapper;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.persistence.entity.BookCopyEntity;
import com.mody.library.persistence.entity.BookEntity;
import com.mody.library.persistence.objectmapper.BookCopyMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class BookCopyMapperTest
{
    @Autowired
    private BookCopyMapper bookCopyMapper;

    @Test
    void shouldMapBookCopyToEntity()
    {
        Book book = new Book(
                "978-1234567890",
                "Clean Code",
                "Robert C. Martin",
                2008
        );


        BookCopy bookCopy = new BookCopy(book);

        BookCopyEntity bookCopyEntity = bookCopyMapper.toEntity(bookCopy);

        assertEquals(bookCopy.getId(), bookCopyEntity.getId());

        assertEquals(book.getIsbn(), bookCopyEntity.getBook().getIsbn());
        assertEquals(book.getTitle(), bookCopyEntity.getBook().getTitle());
        assertEquals(book.getAuthor(), bookCopyEntity.getBook().getAuthor());
        assertEquals(book.getPublicationYear(), bookCopyEntity.getBook().getPublicationYear());

    }

    @Test
    void shouldMapEntityToBookCopy()
    {
        BookEntity bookEntity = new BookEntity(
                "978-1234567890",
                "Clean Code",
                "Robert C. Martin",
                2008
        );

        UUID id = UUID.randomUUID();

        BookCopyEntity entity = new  BookCopyEntity(id, bookEntity, BookCopyStatus.BORROWED );

        BookCopy bookCopy = bookCopyMapper.toDomain(entity);

        assertEquals(id, bookCopy.getId());
        assertEquals(bookEntity.getIsbn(), bookCopy.getBook().getIsbn());
        assertEquals(bookEntity.getTitle(), bookCopy.getBook().getTitle());
        assertEquals(bookEntity.getAuthor(), bookCopy.getBook().getAuthor());
        assertEquals(bookEntity.getPublicationYear(), bookCopy.getBook().getPublicationYear());

        assertEquals(BookCopyStatus.BORROWED, bookCopy.getStatus());
    }

    @Test
    void shouldRejectNullBookCopy()
    {
        assertThrows(NullPointerException.class, () -> bookCopyMapper.toDomain(null));
    }

    @Test
    void shouldRejectNullBookCopyEntity()
    {
        assertThrows(NullPointerException.class, () -> bookCopyMapper.toEntity(null));
    }
}
