package com.mody.library.controller;

import com.mody.library.enums.LoanStatus;
import com.mody.library.enums.MemberType;
import com.mody.library.exception.BookNotAvailableException;
import com.mody.library.exception.LoanNotFoundException;
import com.mody.library.exception.MemberNotFoundException;
import com.mody.library.model.Book;
import com.mody.library.model.BookCopy;
import com.mody.library.model.Loan;
import com.mody.library.model.Member;
import com.mody.library.persistence.repository.LoanJpaRepository;
import com.mody.library.service.LibraryService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(LoanController.class)
public class LoanControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibraryService libraryService;

    @Test
    void shouldBorrowBook() throws Exception
    {
        UUID memberId = UUID.randomUUID();

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        BookCopy bookCopy = new BookCopy(book);

        Member member = Member.reconstitute(
                memberId,
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Loan loan = new Loan(
                member,
                bookCopy,
                java.time.LocalDate.of(2026,10,8),
                java.time.LocalDate.of(2026,10,22),
                java.time.Clock.systemUTC()
        );

        when(libraryService.borrowBook(
                memberId,
                book.getIsbn()
        )).thenReturn(loan);

        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": "%s"
                }
                """.formatted(memberId, book.getIsbn());

        mockMvc.perform(
                post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody)
        )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(loan.getId().toString()))
                .andExpect(jsonPath("$.memberId").value(memberId.toString()))
                .andExpect(jsonPath("$.bookCopyId").value(bookCopy.getId().toString()))
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(libraryService).borrowBook(memberId, book.getIsbn());
    }

    @Test
    void shouldReturnBook() throws Exception
    {
        UUID loanId = UUID.randomUUID();

        doNothing().when(libraryService).returnBook(loanId);

        mockMvc.perform(
                post("/api/loans/{loanId}/return", loanId)
        )
                .andExpect(status().isNoContent());

        verify(libraryService).returnBook(loanId);
    }

    @Test
    void shouldReturnConflictWhenBookIsNotAvailable() throws Exception
    {
        UUID memberId = UUID.randomUUID();
        String isbn = "978-0747532699";

        when(libraryService.borrowBook(memberId, isbn))
                .thenThrow(new BookNotAvailableException("Book not Available."));

        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": "%s"
                }
        """.formatted(memberId, isbn);

        mockMvc.perform(post("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Book not Available."));
    }

    @Test
    void shouldReturnBadRequestWhenMemberIdIsMissing() throws Exception
    {
        String requestBody = """
                {
                    "isbn": "978-0747532699"
                }
        """;

        mockMvc.perform(post("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnBadRequestWhenIsbnIsBlank() throws Exception
    {
        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": " "
                }
        """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnNotFoundWhenMemberDoesNotExist() throws Exception
    {
        UUID memberId = UUID.randomUUID();
        String isbn = "978-0747532699";

        when(libraryService.borrowBook(memberId, isbn)).thenThrow(new MemberNotFoundException("Member not found."));

        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": "%s"
                }
        """.formatted(memberId, isbn);

        mockMvc.perform(post("/api/loans")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Member not found."));

        verify(libraryService).borrowBook(memberId, isbn);
    }

    @Test
    void shouldReturnNotFoundWhenLoanDoesNotExist() throws Exception
    {
        UUID loanId = UUID.randomUUID();

        doThrow(new LoanNotFoundException("Loan not found."))
                .when(libraryService).returnBook(loanId);

        mockMvc.perform(post("/api/loans/{loanId}/return", loanId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Loan not found."));

        verify(libraryService).returnBook(loanId);
    }

    @Test
    void shouldFindLoanById() throws Exception
    {
        UUID memberId = UUID.randomUUID();

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        BookCopy bookCopy = new BookCopy(book);

        Member member = Member.reconstitute(
                memberId,
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Loan loan = new Loan(
                member,
                bookCopy,
                LocalDate.of(2026, 10, 8),
                LocalDate.of(2026, 10, 22),
                Clock.systemUTC()
        );

        when(libraryService.findLoanById(loan.getId()))
                .thenReturn(Optional.of(loan));

        mockMvc.perform(get("/api/loans/{loanId}", loan.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(loan.getId().toString()))
                .andExpect(jsonPath("$.memberId").value(memberId.toString()))
                .andExpect(jsonPath("$.bookCopyId").value(bookCopy.getId().toString()))
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        verify(libraryService).findLoanById(loan.getId());
    }

    @Test
    void shouldReturnNotFoundWhenFindingNonExistingLoan() throws Exception
    {
        UUID unknownLoanId = UUID.randomUUID();

        when(libraryService.findLoanById(unknownLoanId)).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/loans/{loanId}", unknownLoanId))
                .andExpect(status().isNotFound());

        verify(libraryService).findLoanById(unknownLoanId);
    }

    @Test
    void shouldFindLoansByMemberId() throws Exception
    {
        UUID memberId = UUID.randomUUID();

        Member member = Member.reconstitute(
                memberId,
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy firstCopy = new BookCopy(book);
        BookCopy secondCopy = new BookCopy(book);

        Loan firstLoan = new Loan(
                member,
                firstCopy,
                LocalDate.of(2026, 10, 8),
                LocalDate.of(2026, 10, 22),
                Clock.systemUTC()
        );

        Loan secondLoan = new Loan(
                member,
                secondCopy,
                LocalDate.of(2026, 10, 9),
                LocalDate.of(2026, 10, 23),
                Clock.systemUTC()
        );

        when(libraryService.findLoansByMemberId(memberId))
                .thenReturn(List.of(firstLoan, secondLoan));

        mockMvc.perform(get("/api/loans/member/{memberId}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstLoan.getId().toString()))
                .andExpect(jsonPath("$[1].id").value(secondLoan.getId().toString()))
                .andExpect(jsonPath("$[0].memberId").value(memberId.toString()))
                .andExpect(jsonPath("$[1].memberId").value(memberId.toString()));

        verify(libraryService).findLoansByMemberId(memberId);
    }

    @Test
    void shouldReturnEmptyListWhenMemberHasNoLoans() throws Exception
    {
        UUID memberId = UUID.randomUUID();

        when(libraryService.findAllLoans())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/loans/member/{memberId}", memberId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(libraryService).findLoansByMemberId(memberId);
    }

    @Test
    void shouldFindLoansByStatus() throws Exception
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Loan loan = new Loan(
                member,
                new BookCopy(book),
                LocalDate.now(Clock.systemUTC()),
                LocalDate.now(Clock.systemUTC()).plusDays(14),
                Clock.systemUTC()
        );

        when(libraryService.findLoansByStatus(LoanStatus.ACTIVE))
                .thenReturn(List.of(loan));

        mockMvc.perform(get("/api/loans/status/{status}", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(loan.getId().toString()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(libraryService).findLoansByStatus(LoanStatus.ACTIVE);
    }

    @Test
    void shouldFindReturnedLoansByStatus() throws Exception
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Loan loan = new Loan(
                member,
                new BookCopy(book),
                LocalDate.now(Clock.systemUTC()),
                LocalDate.now(Clock.systemUTC()).plusDays(14),
                Clock.systemUTC()
        );

        loan.returnLoan();

        when(libraryService.findLoansByStatus(LoanStatus.RETURNED))
                .thenReturn(List.of(loan));

        mockMvc.perform(get("/api/loans/status/{status}", "RETURNED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(loan.getId().toString()))
                .andExpect(jsonPath("$[0].status").value("RETURNED"));

        verify(libraryService).findLoansByStatus(LoanStatus.RETURNED);
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansMatchStatus() throws Exception
    {
        when(libraryService.findLoansByStatus(LoanStatus.ACTIVE)).thenReturn(List.of());

        mockMvc.perform(get("/api/loans/status/{status}", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(libraryService).findLoansByStatus(LoanStatus.ACTIVE);
    }

    @Test
    void shouldReturnBadRequestWhenLoanStatusIsInvalid() throws Exception
    {
        mockMvc.perform(get("/api/loans/status/{status}", "INVALID"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldFindloansByDueDate() throws Exception
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        BookCopy bookCopy = new BookCopy(book);

        LocalDate borrowedAt = LocalDate.now(Clock.systemUTC());
        LocalDate dueDate = borrowedAt.plusDays(14);

        Loan loan = new Loan(
                member,
                bookCopy,
                borrowedAt,
                dueDate,
                Clock.systemUTC()
        );

        when(libraryService.findLoansByDueDate(dueDate))
                .thenReturn(List.of(loan));

        mockMvc.perform(get("/api/loans/due-date/{dueDate}", dueDate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(loan.getId().toString()))
                .andExpect(jsonPath("$[0].dueDate").value(dueDate.toString()));

        verify(libraryService).findLoansByDueDate(dueDate);
    }

    @Test
    void shouldReturnEmptyListWhenNoLoansMatchDueDate() throws Exception
    {
        LocalDate dueDate = LocalDate.now(Clock.systemUTC()).plusDays(14);

        when(libraryService.findLoansByDueDate(dueDate))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/loans/due-date/{dueDate}", dueDate))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(libraryService).findLoansByDueDate(dueDate);
    }

    @Test
    void shouldReturnBadRequestWhenDueDateIsInvalid() throws Exception
    {
        mockMvc.perform(get("/api/loans/due-date/{dueDate}", "INVALID"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldFindOverdueLoans() throws Exception
    {
        LocalDate today = LocalDate.now(Clock.systemUTC());

        Loan overdueLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        when(libraryService.findOverdueLoans())
                .thenReturn(List.of(overdueLoan));

        mockMvc.perform(get("/api/loans/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id")
                        .value(overdueLoan.getId().toString()))
                .andExpect(jsonPath("$[0].dueDate")
                        .value(overdueLoan.getDueDate().toString()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(libraryService).findOverdueLoans();
    }

    @Test
    void shouldFindMultipleOverdueLoans() throws Exception
    {
        LocalDate today = LocalDate.now(Clock.systemUTC());

        Loan firstLoan = createLoan(
                today.minusDays(15),
                today.minusDays(1)
        );

        Loan secondLoan = createLoan(
                today.minusDays(20),
                today.minusDays(6)
        );

        when(libraryService.findOverdueLoans()).thenReturn(List.of(firstLoan, secondLoan));

        mockMvc.perform(get("/api/loans/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstLoan.getId().toString()))
                .andExpect(jsonPath("$[1].id").value(secondLoan.getId().toString()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"))
                .andExpect(jsonPath("$[1].status").value("ACTIVE"));

        verify(libraryService).findOverdueLoans();
    }

    @Test
    void shouldReturnEmptyListWhenNoOverdueLoansExist() throws Exception
    {
        when(libraryService.findOverdueLoans()).thenReturn(List.of());

        mockMvc.perform(get("/api/loans/overdue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(libraryService).findOverdueLoans();
    }

    private Loan createLoan(LocalDate borrowedAt, LocalDate dueDate)
    {
        Member member = new Member(
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        return new Loan(
                member,
                new BookCopy(book),
                borrowedAt,
                dueDate,
                Clock.systemUTC()
        );
    }
}