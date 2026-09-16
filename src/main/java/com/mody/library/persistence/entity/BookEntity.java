package com.mody.library.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "books")
public class BookEntity
{
    @Id
    private String isbn;

    private String title;
    private String author;
    private int publicationYear;

    protected BookEntity() {}

    public BookEntity(String isbn, String title, String author, int publicationYear)
    {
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


}
