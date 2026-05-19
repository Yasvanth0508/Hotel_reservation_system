package com.example.hrs.dto.request;

import com.example.hrs.enums.RoomType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class BookingRequest {

    private Long hotelId;

    @NotNull(message = "Customer ID is required")
    private Long customerId;

    private RoomType roomType;

    private Long roomId;

    @NotNull(message = "Check-in date is required")
    @FutureOrPresent(message = "Check-in date must be today or in the future")
    private LocalDate checkInDate;

    @NotNull(message = "Check-out date is required")
    private LocalDate checkOutDate;

    @AssertTrue(message = "Either roomId or both hotelId and roomType are required")
    public boolean isRoomSelectionValid() {
        return roomId != null || (hotelId != null && roomType != null);
    }
}
