package com.mody.library.policy;

import com.mody.library.enums.MemberType;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Member;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class BorrowingPolicyTest
{
    private final BorrowingPolicy policy = new StandardBorrowingPolicy();

    @Test
    void  shouldAllowMemberToBorrowBook()
    {
        assertTrue(policy.canBorrow(createMember(), createBookCopy()));
    }

    @Test
    void shouldNotAllowBorrowingWhenBookCopyIsBorrowed()
    {
        BookCopy bookCopy = createBookCopy();
        bookCopy.borrow();

        assertFalse(policy.canBorrow(createMember(), bookCopy));
    }

    @Test
    void shouldThrowExceptionWhenBookCopyIsNull()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () -> policy.canBorrow(createMember(), null));

        assertEquals("Book copy cannot be null.", e.getMessage());
    }

    @Test
    void  shouldThrowExceptionWhenMemberIsNull()
    {
        NullPointerException e = assertThrows(NullPointerException.class,
                () ->  policy.canBorrow(null, createBookCopy()));

        assertEquals("Member cannot be null.", e.getMessage());
    }

    @Test
    void shouldNotAllowIfBookCopyStatusIsReserved()
    {
        BookCopy bookCopy = createBookCopy();
        bookCopy.reserve();

        assertFalse(policy.canBorrow(createMember(), bookCopy));
    }

    @Test
    void shouldNotAllowIfBookCopyIsLost()
    {
        BookCopy bookCopy = createBookCopy();
        bookCopy.markAsLost();

        assertFalse(policy.canBorrow(createMember(), bookCopy));
    }

    private Member createMember()
    {
        return Member.reconstitute(
                UUID.randomUUID(),
            "john smith",
                "john@example.com",
                MemberType.STANDARD
        );
    }

    private BookCopy createBookCopy()
    {
        Book book = new Book(
            "9780134685991",
            "Effective Java",
            "Joshua Bloch",
            2018
    );
        return new BookCopy(book);
    }
}
