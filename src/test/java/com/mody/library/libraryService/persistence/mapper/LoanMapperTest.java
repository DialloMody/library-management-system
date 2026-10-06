package com.mody.library.libraryService.persistence.mapper;

import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.persistence.entity.BookCopyEntity;
import com.mody.library.persistence.entity.BookEntity;
import com.mody.library.persistence.entity.LoanEntity;
import com.mody.library.persistence.entity.MemberEntity;
import com.mody.library.persistence.objectmapper.BookCopyMapper;
import com.mody.library.persistence.objectmapper.BookMapper;
import com.mody.library.persistence.objectmapper.LoanMapper;
import com.mody.library.persistence.objectmapper.MemberMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.*;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class LoanMapperTest
{
    @Autowired
    private MemberMapper memberMapper;

    @Autowired
    private BookMapper bookMapper;

    @Autowired
    private BookCopyMapper bookCopyMapper;

    @Autowired
    private LoanMapper loanMapper;

    private Clock clock;

    @BeforeEach
    void setUp()
    {
        clock = Clock.fixed(
                Instant.parse("2026-08-28T10:00:00Z"),
                ZoneOffset.UTC
        );
    }

    @Test
    void shouldMapLoanToEntity()
    {
        Member member = new Member("John Smith", "john@example.com", MemberType.STANDARD);
        Book book = new Book(
                "978-1234567890",
                "Clean Code",
                "Robert C. Martin",
                2008
        );

        BookCopy bookCopy = new BookCopy(book);

        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),
                clock);

        LoanEntity loanEntity = loanMapper.toEntity(loan);

        assertEquals(loanEntity.getId(), loan.getId());
        assertEquals(loanEntity.getMember().getId(), member.getId());
        assertEquals(loanEntity.getMember().getName(), member.getName());
        assertEquals(loanEntity.getMember().getEmail(), member.getEmail());
        assertEquals(loanEntity.getMember().getType(), member.getType());
        assertEquals(loanEntity.getBookCopy().getId(), bookCopy.getId());
        assertEquals(loanEntity.getBookCopy().getBook().getIsbn(), bookCopy.getBook().getIsbn());
        assertEquals(loanEntity.getBookCopy().getBook().getTitle(), bookCopy.getBook().getTitle());
        assertEquals(loanEntity.getBookCopy().getBook().getAuthor(), bookCopy.getBook().getAuthor());
        assertEquals(LoanStatus.ACTIVE, loanEntity.getStatus());
    }

    @Test
    void shouldMapEntityToLoan()
    {
        Member member = new Member("John Smith", "john@example.com", MemberType.STANDARD);
        MemberEntity memberEntity = memberMapper.toEntity(member);

        Book book = new Book(
                "978-1234567890",
                "Clean Code",
                "Robert C. Martin",
                2008
        );
        BookCopy bookCopy = new  BookCopy(book);

        BookCopyEntity bookCopyEntity = bookCopyMapper.toEntity(bookCopy);

        UUID id = UUID.randomUUID();

        LoanEntity  loanEntity = new LoanEntity(id,memberEntity,bookCopyEntity,LocalDate.now(clock),
                LocalDate.now(clock).plusDays(14),null,LoanStatus.ACTIVE);

        Loan loan = loanMapper.toDomain(loanEntity);

        assertEquals(id, loan.getId());
        assertEquals(memberEntity.getId(), loan.getMember().getId());
        assertEquals(memberEntity.getEmail(), loan.getMember().getEmail());
        assertEquals(memberEntity.getName(), loan.getMember().getName());
        assertEquals(memberEntity.getId(), loan.getMember().getId());
        assertEquals(memberEntity.getType(), loan.getMember().getType());
        assertEquals(bookCopyEntity.getId(), loan.getBookCopy().getId());
        assertEquals(bookCopyEntity.getBook().getTitle(), loan.getBookCopy().getBook().getTitle());
        assertEquals(bookCopyEntity.getBook().getAuthor(), loan.getBookCopy().getBook().getAuthor());
        assertEquals(bookCopyEntity.getBook().getIsbn(), loan.getBookCopy().getBook().getIsbn());
        assertEquals(bookCopyEntity.getBook().getPublicationYear(), loan.getBookCopy().getBook().getPublicationYear());
        assertEquals(LoanStatus.ACTIVE, loanEntity.getStatus());

    }

    @Test
    void shouldRejectNullLoan()
    {
        assertThrows(
                NullPointerException.class,
                () -> loanMapper.toEntity(null)
        );
    }

    @Test
    void shouldRejectNullLoanEntity()
    {
        assertThrows(
                NullPointerException.class,
                () -> loanMapper.toDomain(null)
        );
    }

}
