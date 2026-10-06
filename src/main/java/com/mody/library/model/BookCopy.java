package com.mody.library.model;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.exception.InvalidBookCopyStateException;

import java.util.Objects;
import java.util.UUID;

public class BookCopy {

    private final UUID id;
    private final Book book;
    private BookCopyStatus status;

    public BookCopy( Book book )
    {
        Objects.requireNonNull(book, "Book copy cannot be null.");

        this.id = UUID.randomUUID();
        this.book = book;
        this.status = BookCopyStatus.AVAILABLE;
    }

    private BookCopy(UUID id, Book book, BookCopyStatus status)
    {
        this.id = id;
        this.book = book;
        this.status = status;
    }

    public UUID getId() {
        return id;
    }

    public Book getBook() {
        return book;
    }

    public BookCopyStatus getStatus() {
        return status;
    }

    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof BookCopy copy))
        {
            return false;
        }

        return Objects.equals(id, copy.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    public void borrow()
    {
        if (status != BookCopyStatus.AVAILABLE)
        {
            throw new InvalidBookCopyStateException("Book copy cannot be borrowed when its status is " + status + ".");
        }

        status = BookCopyStatus.BORROWED;
    }

    public void reserve()
    {
        if (status != BookCopyStatus.AVAILABLE)
        {
            throw new InvalidBookCopyStateException("Book copy cannot be reserved when its status is " + status + ".");
        }

        status = BookCopyStatus.RESERVED;
    }

    public void returnCopy()
    {
        if (status != BookCopyStatus.BORROWED)
        {
            throw new InvalidBookCopyStateException("Book copy cannot be returned when its status is " + status + ".");
        }

        status = BookCopyStatus.AVAILABLE;
    }

    public void markAsLost()
    {
        if (status != BookCopyStatus.AVAILABLE) {
            throw new InvalidBookCopyStateException(
                    "Book copy cannot be marked as lost when its status is " + status + "."
            );
        }

        status = BookCopyStatus.LOST;
    }

    public static BookCopy reconstruct(UUID id, Book book, BookCopyStatus status)
    {
        return new BookCopy(id,book,status);
    }

}
