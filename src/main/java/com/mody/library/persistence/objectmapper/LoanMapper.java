package com.mody.library.persistence.objectmapper;

import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.BookCopyEntity;
import com.mody.library.persistence.entity.LoanEntity;
import com.mody.library.persistence.entity.MemberEntity;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.util.Objects;

@Component
public class LoanMapper
{
    private final MemberMapper memberMapper;
    private final BookCopyMapper bookCopyMapper;
    private final Clock clock;

    public LoanMapper(MemberMapper memberMapper, BookCopyMapper bookCopyMapper, Clock clock)
    {
        this.memberMapper = memberMapper;
        this.bookCopyMapper = bookCopyMapper;
        this.clock = clock;
    }

    public LoanEntity toEntity(Loan loan)
    {
        Objects.requireNonNull(loan, "Loan object must not be null.");

        MemberEntity memberEntity = memberMapper.toEntity(loan.getMember());
        BookCopyEntity bookCopyEntity = bookCopyMapper.toEntity(loan.getBookCopy());

        return new LoanEntity(
                loan.getId(),
                memberEntity,
                bookCopyEntity,
                loan.getBorrowedAt(),
                loan.getDueDate(),
                loan.getReturnedAt(),
                loan.getStatus()
                );
    }

    public Loan toDomain(LoanEntity loanEntity)
    {
        Objects.requireNonNull(loanEntity, "Loan entity must not be null.");

        Member member =  memberMapper.toDomain(loanEntity.getMember());
        BookCopy bookCopy = bookCopyMapper.toDomain(loanEntity.getBookCopy());

        return Loan.reconstruct(
                loanEntity.getId(),
                member,
                bookCopy,
                loanEntity.getBorrowedAt(),
                loanEntity.getDueDate(),
                loanEntity.getReturnedAt(),
                loanEntity.getStatus(),
                clock
        );
    }
}
