package com.mody.library.model;

import java.util.Objects;

public final class Book
{
    private final String isbn;
    private final String title;
    private final String author;
    private final int publicationYear;

    public Book(String isbn, String title, String author, int publicationYear)
    {
        Objects.requireNonNull(isbn, "ISBN cannot be null.");
        Objects.requireNonNull(title, "Title cannot be null.");
        Objects.requireNonNull(author, "Author cannot be null.");


        if (isbn.isBlank())
        {
            throw new IllegalArgumentException("ISBN cannot be blank.");
        }

        if (title.isBlank())
        {
            throw new IllegalArgumentException("Title cannot be blank.");
        }

        if (author.isBlank())
        {
            throw new IllegalArgumentException("Author cannot be blank.");
        }

        if (publicationYear <= 0)
        {
            throw new IllegalArgumentException("Publication year must be greater than zero.");
        }

        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;

    }

    public String getIsbn()
    {
        return isbn;
    }

    public String getTitle()
    {
        return title;
    }

    public String getAuthor()
    {
        return author;
    }

    public int getPublicationYear()
    {
        return publicationYear;
    }

    @Override
    public boolean equals(Object o)
    {
        if (!(o instanceof Book book)) {
            return false;
        }

        return Objects.equals(isbn, book.isbn);
    }

    @Override
    public int hashCode()
    {
        return Objects.hashCode(isbn);
    }
}
