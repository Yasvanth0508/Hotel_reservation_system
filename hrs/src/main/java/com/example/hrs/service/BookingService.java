package com.example.hrs.service;

import com.example.hrs.dto.request.BookingRequest;
import com.example.hrs.dto.response.BookingResponse;
import com.example.hrs.dto.response.CancellationResponse;
import com.example.hrs.dto.response.OccupancyReportResponse;
import com.example.hrs.entity.Booking;
import com.example.hrs.entity.Customer;
import com.example.hrs.entity.Room;
import com.example.hrs.enums.BookingStatus;

import java.util.NoSuchElementException;
import com.example.hrs.repository.BookingRepository;
import com.example.hrs.repository.CustomerRepository;
import com.example.hrs.repository.HotelRepository;
import com.example.hrs.repository.RoomRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final CustomerRepository customerRepository;
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        validateDates(request.getCheckInDate(), request.getCheckOutDate());

        Customer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new NoSuchElementException("Customer not found with id " + request.getCustomerId()));

        Room room = findRoomForBooking(request);

        BigDecimal nightlyRate = room.getPricePerNight();
        double occupancy = calculateOccupancy(request.getHotelId(), request.getCheckInDate());
        if (occupancy > 0.7) {
            nightlyRate = nightlyRate.multiply(BigDecimal.valueOf(1.20));
        }

        long nights = ChronoUnit.DAYS.between(request.getCheckInDate(), request.getCheckOutDate());
        if (nights <= 0) {
            throw new IllegalArgumentException("Check-out date must be after check-in date");
        }

        BigDecimal totalAmount = nightlyRate.multiply(BigDecimal.valueOf(nights));

        Booking booking = Booking.builder()
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .totalAmount(totalAmount)
                .bookingStatus(BookingStatus.CONFIRMED)
                .createdAt(LocalDateTime.now())
                .customer(customer)
                .room(room)
                .build();

        Booking saved = bookingRepository.save(booking);
        return mapResponse(saved);
    }

    public BookingResponse getBooking(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .map(this::mapResponse)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with id " + bookingId));
    }

    public List<BookingResponse> listBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapResponse)
                .toList();
    }

    public List<BookingResponse> listBookingsByCustomer(Long customerId) {
        return bookingRepository.findByCustomerCustomerId(customerId).stream()
                .map(this::mapResponse)
                .toList();
    }

    public List<BookingResponse> listBookingsByHotel(Long hotelId) {
        return bookingRepository.findByRoomHotelHotelId(hotelId).stream()
                .map(this::mapResponse)
                .toList();
    }

    @Transactional
    public CancellationResponse cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new NoSuchElementException("Booking not found with id " + bookingId));

        if (booking.getBookingStatus() == BookingStatus.CANCELLED) {
            throw new IllegalArgumentException("Booking is already cancelled");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime checkInStart = booking.getCheckInDate().atStartOfDay();
        Duration interval = Duration.between(now, checkInStart);
        double hoursUntilCheckIn = interval.toHours();

        String refundDetails;
        if (hoursUntilCheckIn >= 48) {
            refundDetails = "Full refund";
        } else if (hoursUntilCheckIn >= 24) {
            refundDetails = "Partial refund (50%)";
        } else {
            refundDetails = "No refund";
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);

        return CancellationResponse.builder()
                .bookingId(booking.getBookingId())
                .bookingStatus(booking.getBookingStatus().name())
                .refundDetails(refundDetails)
                .build();
    }

    public OccupancyReportResponse getOccupancyReport(Long hotelId) {
        hotelRepository.findById(hotelId)
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + hotelId));

        long occupiedRooms = bookingRepository.countActiveBookingsByHotelId(hotelId, LocalDate.now());
        long totalRooms = bookingRepository.countRoomsByHotelId(hotelId);
        double rate = totalRooms == 0 ? 0.0 : (occupiedRooms * 100.0) / totalRooms;

        return OccupancyReportResponse.builder()
                .hotelId(hotelId)
                .occupiedRooms((int) occupiedRooms)
                .totalRooms((int) totalRooms)
                .occupancyRate(Math.round(rate * 100.0) / 100.0)
                .build();
    }

    private void validateDates(LocalDate checkInDate, LocalDate checkOutDate) {
        if (checkInDate.isAfter(checkOutDate) || checkInDate.isEqual(checkOutDate)) {
            throw new IllegalArgumentException("Check-in date must be before check-out date");
        }
        if (checkInDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Check-in date cannot be in the past");
        }
    }

    private Room findRoomForBooking(BookingRequest request) {
        if (request.getRoomId() != null) {
            Room room = roomRepository.findById(request.getRoomId())
                    .orElseThrow(() -> new NoSuchElementException("Room not found with id " + request.getRoomId()));

            if (!Boolean.TRUE.equals(room.getIsAvailable())) {
                throw new IllegalStateException("Selected room is not available");
            }

            if (!bookingRepository.findOverlappingBookings(room, request.getCheckInDate(), request.getCheckOutDate()).isEmpty()) {
                throw new IllegalStateException("Selected room is already booked for the requested dates");
            }

            return room;
        }

        if (request.getHotelId() == null || request.getRoomType() == null) {
            throw new IllegalArgumentException("Either roomId or both hotelId and roomType are required");
        }

        hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + request.getHotelId()));

        return roomRepository.findByHotelHotelIdAndRoomTypeAndIsAvailableTrue(
                        request.getHotelId(), request.getRoomType()).stream()
                .filter(candidate -> bookingRepository.findOverlappingBookings(candidate,
                        request.getCheckInDate(), request.getCheckOutDate()).isEmpty())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No available room matches the requested type and dates"));
    }

    private double calculateOccupancy(Long hotelId, LocalDate date) {
        long activeBookings = bookingRepository.countActiveBookingsByHotelId(hotelId, date);
        long totalRooms = bookingRepository.countRoomsByHotelId(hotelId);
        if (totalRooms == 0) {
            return 0.0;
        }
        return (double) activeBookings / totalRooms;
    }

    private BookingResponse mapResponse(Booking booking) {
        return BookingResponse.builder()
                .bookingId(booking.getBookingId())
                .customerId(booking.getCustomer().getCustomerId())
                .roomId(booking.getRoom().getRoomId())
                .roomNumber(booking.getRoom().getRoomNumber())
                .roomType(booking.getRoom().getRoomType())
                .hotelId(booking.getRoom().getHotel().getHotelId())
                .hotelName(booking.getRoom().getHotel().getName())
                .checkInDate(booking.getCheckInDate())
                .checkOutDate(booking.getCheckOutDate())
                .totalAmount(booking.getTotalAmount())
                .bookingStatus(booking.getBookingStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
