package com.mody.library.persistence.entity;

import com.mody.library.enums.BookCopyStatus;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "book_copies")
public class BookCopyEntity
{
    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "book_isbn", nullable = false)
    private BookEntity book;

    @Enumerated(EnumType.STRING)
    private BookCopyStatus status;

    public BookCopyEntity()
    {}

    public BookCopyEntity(UUID id, BookEntity book, BookCopyStatus status)
    {
        this.id = id;
        this.book = book;
        this.status = status;
    }

    public UUID getId()
    {
        return id;
    }

    public BookEntity getBook()
    {
        return book;
    }

    public BookCopyStatus getStatus()
    {
        return status;
    }
}
