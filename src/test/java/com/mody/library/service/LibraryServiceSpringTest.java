package com.mody.library.service;

import com.mody.library.LibraryApplication;
import com.mody.library.enums.BookCopyStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.exception.DuplicateMemberEmailException;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.repository.*;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = LibraryApplication.class)
@Transactional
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
                .orElseThrow();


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

    @Test
    void shouldRejectMemberRegistrationWithDuplicateEmail()
    {
        libraryService.registerMember(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        DuplicateMemberEmailException exception = assertThrows(
                DuplicateMemberEmailException.class,
                () -> libraryService.registerMember(
                        "Jane Smith",
                        "john@example.com",
                        MemberType.PREMIUM
                )
        );

        assertEquals("Email is already registered.", exception.getMessage());

        assertEquals(1, memberRepository.findAll().size());
    }

    @Test
    void shouldRejectMemberRegistrationWithDuplicateEmailIgnoringCase()
    {
        libraryService.registerMember(
                "John Smith",
                "john@example.com",
                MemberType.PREMIUM
        );

        DuplicateMemberEmailException exception = assertThrows(
                DuplicateMemberEmailException.class,
                () -> libraryService.registerMember(
                        "Jane Smith",
                        "JOHN@EXAMPLE.COM",
                        MemberType.PREMIUM
                )
        );

        assertEquals("Email is already registered.", exception.getMessage());
    }

    @Test
    void shouldRegisterMultipleMembersWithDistinctEmails()
    {
        Member member1 = libraryService.registerMember(
                "John Smith",
                "john@example.com",
                MemberType.PREMIUM
        );

        Member member2 = libraryService.registerMember(
                "Jane Smith",
                "jane@example.com",
                MemberType.STANDARD
        );

        assertNotEquals(member1.getId(), member2.getId());

        assertEquals(2, memberRepository.findAll().size());

        assertTrue(memberRepository.findById(member1.getId()).isPresent());
        assertTrue(memberRepository.findById(member2.getId()).isPresent());
    }
}
