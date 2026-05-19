package com.example.hrs.dto.response;

import com.example.hrs.enums.RoomType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class RoomResponse {
    private Long roomId;
    private String roomNumber;
    private RoomType roomType;
    private BigDecimal pricePerNight;
    private Boolean isAvailable;
    private Long hotelId;
    private String hotelName;
}
