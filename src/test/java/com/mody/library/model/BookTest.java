package com.mody.library.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BookTest
{
    @Test
    void shouldRejectNullIsbn()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Book(null,"Effective Java", "Joshua Bloch", 2018));

        assertEquals("ISBN cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankIsbn()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Book("","Effective Java", "Joshua Bloch", 2018));

        assertEquals("ISBN cannot be blank.", e.getMessage());
    }

    @Test
    void shouldRejectNullTitle()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Book("9780134685991",null, "Joshua Bloch", 2018));

        assertEquals("Title cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankTitle()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Book("9780134685991","", "Joshua Bloch", 2018));

        assertEquals("Title cannot be blank.", e.getMessage());
    }

    @Test
    void shouldRejectNullAuthor()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> new Book("9780134685991","Effective Java", null, 2018));

        assertEquals("Author cannot be null.", e.getMessage());
    }

    @Test
    void shouldRejectBlankAuthor()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Book("9780134685991","Effective Java", "", 2018));

        assertEquals("Author cannot be blank.", e.getMessage());
    }

    @Test
    void shouldRejectInvalidPublicationYear()
    {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> new Book("9780134685991","Effective Java", "Joshua Bloch", 0));

        assertEquals("Publication year must be greater than zero.", e.getMessage());
    }

    @Test
    void shouldReturnBookProperties()
    {
        Book book = new Book("9780134685991","Effective Java", "Joshua Bloch", 2018);

        assertEquals("9780134685991", book.getIsbn());
        assertEquals("Effective Java", book.getTitle());
        assertEquals("Joshua Bloch", book.getAuthor());
        assertEquals(2018, book.getPublicationYear());
    }

    @Test
    void shouldConsiderBooksWithSameIsbnEqual()
    {
        Book book1 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book book2 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        assertEquals(book1, book2);
    }

    @Test
    void shouldReturnSameHashCodeForEqualBooks()
    {
        Book book1 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book book2 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        assertEquals(book1.hashCode(), book2.hashCode());
    }

    @Test
    void shouldNotConsiderBooksWithDifferentIsbnEqual()
    {
        Book book1 = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Book book2 = new Book(
                "9780134685992",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        assertNotEquals(book1, book2);
    }
}
