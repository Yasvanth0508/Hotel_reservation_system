package com.example.hrs.dto.response;

import com.example.hrs.enums.BookingStatus;
import com.example.hrs.enums.RoomType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Builder
public class BookingResponse {
    private Long bookingId;
    private Long customerId;
    private Long roomId;
    private String roomNumber;
    private RoomType roomType;
    private Long hotelId;
    private String hotelName;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private BigDecimal totalAmount;
    private BookingStatus bookingStatus;
    private LocalDateTime createdAt;
}
