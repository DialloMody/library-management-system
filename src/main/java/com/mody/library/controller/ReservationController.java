package com.mody.library.controller;

import com.mody.library.controller.dto.ReservationResponse;
import com.mody.library.controller.dto.ReserveBookRequest;
import com.mody.library.enums.ReservationStatus;
import com.mody.library.exception.ReservationNotFoundException;
import com.mody.library.model.Reservation;
import com.mody.library.service.LibraryService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Validated
@RestController
@RequestMapping("/api/reservations")
public class ReservationController
{
    private final LibraryService libraryService;

    public ReservationController(LibraryService libraryService)
    {
        this.libraryService = libraryService;
    }

    @GetMapping("/{reservationId}")
    public ResponseEntity<ReservationResponse> findByReservationId(@PathVariable UUID reservationId)
    {
        Reservation reservation = libraryService.findReservationById(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException("Reservation not found."));

        return ResponseEntity.ok(toResponse(reservation));
    }

    @GetMapping
    public List<ReservationResponse> findAllReservations()
    {
        return libraryService.findAllReservations()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/member/{memberId}")
    public List<ReservationResponse> findReservationsByMemberId(
            @PathVariable UUID memberId)
    {
        return libraryService.findReservationsByMemberId(memberId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/book/{isbn}")
    public List<ReservationResponse> findReservationsByBookIsbn(
            @PathVariable @NotBlank String isbn)
    {
        return libraryService.findReservationsByBookIsbn(isbn)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @GetMapping("/status/{status}")
    public List<ReservationResponse> findReservationsByStatus(
            @PathVariable ReservationStatus status)
    {
        return libraryService.findReservationsByStatus(status)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    public ResponseEntity<ReservationResponse> reserveBook(@Valid @RequestBody ReserveBookRequest request)
    {
        Reservation reservation = libraryService.reserveBook(
                request.memberId(),
                request.isbn()
        );

        ReservationResponse response = toResponse(reservation);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{reservationId}/cancel")
    public ResponseEntity<Void> cancelReservation(@PathVariable("reservationId") UUID reservationId)
    {
        libraryService.cancelReservation(reservationId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{reservationId}/fulfill")
    public ResponseEntity<Void> fulfillReservation(@PathVariable UUID reservationId)
    {
        libraryService.fulfillReservation(reservationId);

        return ResponseEntity.noContent().build();
    }

    private ReservationResponse toResponse(Reservation reservation)
    {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getMember().getId(),
                reservation.getBook().getIsbn(),
                reservation.getReservedAt(),
                reservation.getStatus(),
                reservation.getCancelledAt()
        );
    }
}
