package com.mody.library.policy;

import com.mody.library.model.BookCopy;
import com.mody.library.model.Member;

public interface BorrowingPolicy
{
    boolean canBorrow(Member member, BookCopy bookCopy);
}
