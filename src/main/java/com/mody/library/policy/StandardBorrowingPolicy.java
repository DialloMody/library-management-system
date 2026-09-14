package com.mody.library.policy;

import com.mody.library.enums.BookCopyStatus;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Member;

import java.util.Objects;

public class StandardBorrowingPolicy implements BorrowingPolicy
{

    @Override
    public boolean canBorrow(Member member, BookCopy bookCopy)
    {
        Objects.requireNonNull(member, "Member cannot be null.");
        Objects.requireNonNull(bookCopy, "Book copy cannot be null.");

        return bookCopy.getStatus() ==  BookCopyStatus.AVAILABLE;
    }
}
