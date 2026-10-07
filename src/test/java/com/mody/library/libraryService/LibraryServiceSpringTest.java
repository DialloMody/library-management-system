package com.mody.library.libraryService;

import com.mody.library.LibraryApplication;
import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.repository.*;
import com.mody.library.service.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = LibraryApplication.class)
class LibraryServiceSpringTest
{
    @Autowired
    private LibraryService libraryService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private BookCopyRepository bookCopyRepository;

    @Autowired
    private BookRepository bookRepository;

    @Test
    void shouldLoadLibraryService()
    {
        assertNotNull(libraryService);
    }

    @Test
    void shouldBorrowBookUsingJpaBookRepository()
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        bookRepository.save(book);

        BookCopy copy = new BookCopy(book);
        bookCopyRepository.save(copy);

        Loan loan = libraryService.borrowBook(
                member.getId(),
                book.getIsbn()
        );

        assertEquals(member.getId(), loan.getMember().getId());
        assertEquals(copy.getId(), loan.getBookCopy().getId());

        BookCopy loadedCopy = bookCopyRepository
                .findById(copy.getId())
                .orElseThrow(null);


        assertEquals(BookCopyStatus.BORROWED, loadedCopy.getStatus());
    }

    @Test
    void shouldLoadMemberUsingJpaMemberRepository()
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        memberRepository.save(member);

        Optional<Member> loadedMember = memberRepository.findById(member.getId());

        assertTrue(loadedMember.isPresent());
        assertEquals(member.getId(), loadedMember.get().getId());
        assertEquals(member.getName(), loadedMember.get().getName());
        assertEquals(member.getEmail(), loadedMember.get().getEmail());
        assertEquals(member.getType(), loadedMember.get().getType());
    }

}
