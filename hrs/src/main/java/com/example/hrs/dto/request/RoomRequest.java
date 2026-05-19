package com.example.hrs.dto.request;

import com.example.hrs.enums.RoomType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class RoomRequest {

    @NotBlank(message = "Room number is required")
    private String roomNumber;

    @NotNull(message = "Room type is required")
    private RoomType roomType;

    @NotNull(message = "Price per night is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price per night must be positive")
    private BigDecimal pricePerNight;

    @NotNull(message = "Availability status is required")
    private Boolean isAvailable;

    @NotNull(message = "Hotel ID is required")
    private Long hotelId;
}
