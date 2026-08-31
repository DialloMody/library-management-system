package com.mody.library.model;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.exception.InvalidBookCopyStateException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BookCopyTest
{
    @Test
    void shouldCreateBookCopy()
    {
        Book book = createBook();
        BookCopy copy = new BookCopy( book );

        assertEquals(book, copy.getBook());
        assertEquals(BookCopyStatus.AVAILABLE, copy.getStatus());
    }

    @Test
    void shouldRejectNullBook()
    {
        NullPointerException e = assertThrows(NullPointerException.class, () -> new BookCopy( null ) );

        assertEquals("Book copy cannot be null.", e.getMessage());
    }

    @Test
    void shouldNotConsiderDifferentCopiesEqual()
    {
        BookCopy copy1 = createBookCopy();
        BookCopy copy2 = createBookCopy();

        assertNotEquals(copy1, copy2);
    }

    @Test
    void shouldConsiderCopyEqualToItself()
    {
        BookCopy copy =  createBookCopy();

        assertEquals(copy, copy);
    }

    @Test
    void shouldNotConsiderCopiesWithDifferentIdEqual()
    {
        Book book = createBook();

        BookCopy copy = new BookCopy( book );

        BookCopy copy1 = new BookCopy( book );

        assertNotEquals(copy, copy1);
    }

    @Test
    void shouldNotConsiderBookCopyEqualToNull()
    {
        BookCopy copy = createBookCopy();

        assertNotEquals(copy, null);
    }

    @Test
    void shouldBorrowAvailableCopy()
    {
        BookCopy copy = createBookCopy();
        copy.borrow();
        assertEquals(BookCopyStatus.BORROWED, copy.getStatus() );
    }

    @Test
    void shouldReserveAvailableCopy()
    {
        BookCopy copy = createBookCopy();
        copy.reserve();
        assertEquals(BookCopyStatus.RESERVED, copy.getStatus() );
    }

    @Test
    void shouldReturnBorrowedCopy()
    {
        BookCopy copy = createBookCopy();
        copy.borrow();
        copy.returnCopy();
        assertEquals(BookCopyStatus.AVAILABLE, copy.getStatus() );
    }

    @Test
    void shouldMarkAvailableCopyAsLost()
    {
        BookCopy copy = createBookCopy();
        copy.markAsLost();
        assertEquals(BookCopyStatus.LOST, copy.getStatus() );
    }

    @Test
    void shouldNotBorrowBorrowedCopy()
    {
        BookCopy copy = createBookCopy();
        copy.borrow();

        InvalidBookCopyStateException e =
                assertThrows(InvalidBookCopyStateException.class, () -> copy.borrow());

        assertEquals("Book copy cannot be borrowed when its status is BORROWED.", e.getMessage());
    }

    @Test
    void shouldNotReserveReservedCopy()
    {
        BookCopy copy = createBookCopy();

        copy.reserve();

        InvalidBookCopyStateException exception =
                assertThrows(
                        InvalidBookCopyStateException.class,
                        () -> copy.reserve()
                );

        assertEquals(
                "Book copy cannot be reserved when its status is RESERVED.",
                exception.getMessage()
        );
    }

    @Test
    void shouldNotReserveBorrowedCopy()
    {
        BookCopy copy = createBookCopy();
        copy.borrow();

        InvalidBookCopyStateException e =
                assertThrows(InvalidBookCopyStateException.class, () -> copy.reserve());

        assertEquals("Book copy cannot be reserved when its status is BORROWED.", e.getMessage());
    }

    @Test
    void shouldNotReturnAvailableCopy()
    {
        BookCopy copy = createBookCopy();

        InvalidBookCopyStateException e =
                assertThrows(InvalidBookCopyStateException.class, () -> copy.returnCopy());
        assertEquals("Book copy cannot be returned when its status is AVAILABLE.", e.getMessage());
    }

    @Test
    void shouldNotReturnReservedCopy()
    {
        BookCopy copy = createBookCopy();

        copy.reserve();

        InvalidBookCopyStateException exception =
                assertThrows(
                        InvalidBookCopyStateException.class,
                        () -> copy.returnCopy()
                );

        assertEquals(
                "Book copy cannot be returned when its status is RESERVED.",
                exception.getMessage()
        );
    }

    @Test
    void shouldNotBorrowLostCopy()
    {
        BookCopy copy = createBookCopy();
        copy.markAsLost();

        InvalidBookCopyStateException e =
                assertThrows(InvalidBookCopyStateException.class, () -> copy.borrow());

        assertEquals("Book copy cannot be borrowed when its status is LOST.", e.getMessage());
    }

    @Test
    void shouldNotReturnLostCopy()
    {
        BookCopy copy = createBookCopy();
        copy.markAsLost();

        InvalidBookCopyStateException e =  assertThrows(InvalidBookCopyStateException.class, () -> copy.returnCopy());
        assertEquals("Book copy cannot be returned when its status is LOST.", e.getMessage());
    }

    private Book createBook()
    {
        return new Book(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018
    );
    }

    private BookCopy createBookCopy()
    {
        Book book = createBook();

        return new BookCopy( book );
    }
}
