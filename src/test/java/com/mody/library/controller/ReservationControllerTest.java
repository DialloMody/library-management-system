package com.mody.library.controller;

import com.mody.library.enums.MemberType;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.exception.BookNotFoundException;
import com.mody.library.exception.MemberNotFoundException;
import com.mody.library.exception.ReservationNotFoundException;
import com.mody.library.model.Book;
import com.mody.library.model.Member;
import com.mody.library.model.Reservation;
import com.mody.library.service.LibraryService;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.core.IsNull.nullValue;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ReservationController.class)
@Import(ReservationControllerTest.TestConfig.class)
public class ReservationControllerTest
{
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LibraryService libraryService;

    @Autowired
    private Clock clock;

    @TestConfiguration
    static class TestConfig {

        @Bean
        Clock clock() {
            return Clock.systemUTC();
        }
    }

    @Test
    void shouldReserveBook() throws Exception
    {
        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        UUID memberId = UUID.randomUUID();

        Member member = Member.reconstitute(
                memberId,
                "John Smith",
                "john@example.com",
                MemberType.STANDARD
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.of(2026,10, 19),
                java.time.Clock.systemUTC()
        );

        when(libraryService.reserveBook(
                memberId,
                book.getIsbn()
        )).thenReturn(reservation);

        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": "%s"
                }
                """.formatted(memberId, book.getIsbn());

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(reservation.getId().toString()))
                .andExpect(jsonPath("$.memberId").value(memberId.toString()))
                .andExpect(jsonPath("$.isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.reservedAt").value("2026-10-19"))
                .andExpect(jsonPath("$.cancelledAt").value(nullValue()));

        verify(libraryService).reserveBook(memberId, book.getIsbn());
    }

    @Test
    void shouldCancelReservation() throws Exception
    {
        UUID reservationId = UUID.randomUUID();

        mockMvc.perform(post("/api/reservations/{reservationId}/cancel", reservationId))
                .andExpect(status().isNoContent());

        verify(libraryService).cancelReservation(reservationId);
    }

    @Test
    void shouldReturnNotFoundWhenMemberDoesNotExist() throws Exception
    {
        UUID memberId = UUID.randomUUID();

        Book book = new Book(
                "978-0747532699",
                "Harry Potter and the Philosopher's Stone",
                "J.K. Rowling",
                1997
        );

        when(libraryService.reserveBook(memberId, book.getIsbn())).thenThrow(
                new MemberNotFoundException("Member not found."));

        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": "%s"
                }
        """.formatted(memberId, book.getIsbn());

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Member not found."));
    }

    @Test
    void shouldReturnNotFoundWhenBookDoesNotExist() throws Exception
    {
        String isbn =  "978-0747532699";

        UUID memberId = UUID.randomUUID();

        when(libraryService.reserveBook(memberId, isbn)).thenThrow(new BookNotFoundException("Book not found."));

        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": "%s"
                }
        """.formatted(memberId, isbn);

        mockMvc.perform(post("/api/reservations")
                        .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Book not found."));

    }

    @Test
    void shouldReturnNotFoundWhenReservationDoesNotExist() throws Exception
    {
        UUID reservationId = UUID.randomUUID();

        doThrow(new ReservationNotFoundException("Reservation not found."))
                .when(libraryService)
                .cancelReservation(reservationId);

        mockMvc.perform(
                        post("/api/reservations/{reservationId}/cancel", reservationId)
                )
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Reservation not found."));

        verify(libraryService).cancelReservation(reservationId);
    }

    @Test
    void shouldReturnBadRequestWhenMemberIdIsMissing() throws Exception
    {
        String requestBody = """
                {
                    "isbn": "978-0747532699"
                 }
        """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Member ID is required."));

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnBadRequestWhenCreatingReservationWithBlankIsbn() throws Exception
    {
        String requestBody = """
                {
                    "memberId": "%s",
                    "isbn": " "
                }
        """.formatted(UUID.randomUUID());

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("ISBN is required."));

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception
    {
        String requestBody = """
                {
                    "isbn": "978-0747532699",
                 }
        """;

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed JSON Request."));

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnBadRequestWhenIsbnIsMissing() throws Exception
    {
        UUID memberId = UUID.randomUUID();

        String requestBody = """
                {
                    "memberId": "%s"
                 }
        """.formatted(memberId);

        mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("ISBN is required."));

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldFindReservationById() throws Exception
    {
        UUID reservationId = UUID.randomUUID();
        UUID memberId = UUID.randomUUID();

        Reservation reservation = new Reservation(
                Member.reconstitute(
                        memberId,
                        "John Smith",
                        "john@example.com",
                        MemberType.STANDARD
                ),
                new Book(
                        "978-0747532699",
                        "Harry Potter and the Philosopher's Stone",
                        "J.K. Rowling",
                        1997
                ),
                LocalDate.of(2026, 10, 19),
                Clock.systemUTC()
        );

        when(libraryService.findReservationById(reservationId))
                .thenReturn(Optional.of(reservation));

        mockMvc.perform(get("/api/reservations/{reservationId}", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reservation.getId().toString()))
                .andExpect(jsonPath("$.memberId").value(memberId.toString()))
                .andExpect(jsonPath("$.isbn").value("978-0747532699"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.reservedAt").value("2026-10-19"))
                .andExpect(jsonPath("$.cancelledAt").value(nullValue()));

        verify(libraryService).findReservationById(reservationId);
    }

    @Test
    void shouldFindAllReservations() throws Exception
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book("9780134685991", "Effective Java", "Joshua Bloch", 2018);

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(),
                Clock.systemUTC()
        );

        when(libraryService.findAllReservations()).thenReturn(List.of(reservation));

        mockMvc.perform(get("/api/reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].id").value(reservation.getId().toString()))
                .andExpect(jsonPath("$[0].memberId").value(member.getId().toString()))
                .andExpect(jsonPath("$[0].isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(libraryService).findAllReservations();
    }

    @Test
    void shouldFindReservationsByMemberId() throws Exception
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(),
                Clock.systemUTC()
        );

        when(libraryService.findReservationsByMemberId(member.getId()))
                .thenReturn(List.of(reservation));

        mockMvc.perform(get("/api/reservations/member/{memberId}", member.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(reservation.getId().toString()))
                .andExpect(jsonPath("$[0].memberId").value(member.getId().toString()))
                .andExpect(jsonPath("$[0].isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(libraryService).findReservationsByMemberId(member.getId());
    }

    @Test
    void shouldFindReservationsByBookIsbn() throws Exception
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(),
                Clock.systemUTC()
        );

        when(libraryService.findReservationsByBookIsbn(book.getIsbn()))
                .thenReturn(List.of(reservation));

        mockMvc.perform(get("/api/reservations/book/{isbn}", book.getIsbn()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(reservation.getId().toString()))
                .andExpect(jsonPath("$[0].memberId").value(member.getId().toString()))
                .andExpect(jsonPath("$[0].isbn").value(book.getIsbn()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(libraryService).findReservationsByBookIsbn(book.getIsbn());
    }

    @Test
    void shouldReturnBadRequestWhenMemberIdIsInvalid() throws Exception
    {
        mockMvc.perform(get("/api/reservations/member/not-a-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnBadRequestWhenFindingReservationsByBookWithBlankIsbn() throws Exception
    {
        mockMvc.perform(get("/api/reservations/book/{isbn}", " "))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldFulfillReservation() throws Exception
    {
        UUID reservationId = UUID.randomUUID();

        mockMvc.perform(post("/api/reservations/{reservationId}/fulfill", reservationId))
                .andExpect(status().isNoContent());

        verify(libraryService).fulfillReservation(reservationId);
    }

    @Test
    void shouldReturnNotFoundWhenFulfillingNonexistentReservation() throws Exception
    {
        UUID reservationId = UUID.randomUUID();

        doThrow(new ReservationNotFoundException("Reservation not found."))
                .when(libraryService)
                .fulfillReservation(reservationId);

        mockMvc.perform(post("/api/reservations/{reservationId}/fulfill", reservationId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Reservation not found."));

        verify(libraryService).fulfillReservation(reservationId);
    }

    @Test
    void shouldReturnBadRequestWhenFulfillingReservationWithInvalid() throws Exception
    {
        mockMvc.perform(post("/api/reservations/{reservationId}/fulfill", "invalid-uuid"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnConflictWhenFulfillingCancelledReservation() throws Exception
    {
        UUID reservationId = UUID.randomUUID();

        doThrow(new IllegalStateException("Reservation cannot be fulfilled when its status is CANCELLED."))
                .when(libraryService)
                .fulfillReservation(reservationId);

        mockMvc.perform(post("/api/reservations/{reservationId}/fulfill", reservationId))
                .andExpect(status().isConflict());

        verify(libraryService).fulfillReservation(reservationId);
    }

    @Test
    void shouldReturnConflictWhenFulfillingAlreadyFulfilledReservation() throws Exception
    {
        UUID reservationId = UUID.randomUUID();

        doThrow(new IllegalStateException("" +
                "Reservation cannot be fulfilled when its status is FULFILLED."))
                .when(libraryService).fulfillReservation(reservationId);

        mockMvc.perform(post("/api/reservations/{reservationId}/fulfill", reservationId))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Reservation cannot " +
                        "be fulfilled when its status is FULFILLED."));

        verify(libraryService).fulfillReservation(reservationId);
    }

    @Test
    void shouldFindReservationByStatus() throws Exception
    {
        Member member = Member.reconstitute(
                UUID.randomUUID(),
                "John Doe",
                "john@example.com",
                MemberType.STANDARD
        );

        Book book = new Book(
                "9780134685991",
                "Effective Java",
                "Joshua Bloch",
                2018
        );

        Reservation reservation = new Reservation(
                member,
                book,
                LocalDate.now(),
                Clock.systemUTC()
        );

        when(libraryService.findReservationsByStatus(reservation.getStatus()))
                .thenReturn(List.of(reservation));

        mockMvc.perform(get("/api/reservations/status/{status}", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(reservation.getId().toString()))
                .andExpect(jsonPath("$[0].memberId").value(reservation.getMember().getId().toString()))
                .andExpect(jsonPath("$[0].isbn").value(reservation.getBook().getIsbn()))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        verify(libraryService).findReservationsByStatus(ReservationStatus.ACTIVE);
    }

    @Test
    void shouldReturnBadRequestWhenReservationStatusIsInvalid() throws Exception
    {
        mockMvc.perform(get("/api/reservations/status/{status}", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(libraryService);
    }

    @Test
    void shouldReturnEmptyListWhenNoReservationMatchStatus() throws Exception
    {
        when(libraryService.findReservationsByStatus(ReservationStatus.ACTIVE))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/reservations/status/{status}", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(libraryService).findReservationsByStatus(ReservationStatus.ACTIVE);
    }

    @Test
    void shouldReturnNotFoundWhenReservationStatusIsMissing() throws Exception
    {
        mockMvc.perform(get("/api/reservations/status/"))
                .andExpect(status().isNotFound());

        verifyNoInteractions(libraryService);
    }
}
