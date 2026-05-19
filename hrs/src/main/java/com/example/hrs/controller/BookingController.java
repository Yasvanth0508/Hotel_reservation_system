package com.example.hrs.controller;

import com.example.hrs.dto.request.BookingRequest;
import com.example.hrs.dto.response.BookingResponse;
import com.example.hrs.dto.response.CancellationResponse;
import com.example.hrs.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookingService.createBooking(request));
    }

    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.getBooking(bookingId));
    }

    @GetMapping
    public ResponseEntity<List<BookingResponse>> listBookings() {
        return ResponseEntity.ok(bookingService.listBookings());
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<BookingResponse>> listByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(bookingService.listBookingsByCustomer(customerId));
    }

    @GetMapping("/hotel/{hotelId}")
    public ResponseEntity<List<BookingResponse>> listByHotel(@PathVariable Long hotelId) {
        return ResponseEntity.ok(bookingService.listBookingsByHotel(hotelId));
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<CancellationResponse> cancelBooking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(bookingService.cancelBooking(bookingId));
    }
}
