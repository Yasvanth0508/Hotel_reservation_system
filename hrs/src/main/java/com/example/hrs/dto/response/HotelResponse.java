package com.example.hrs.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class HotelResponse {
    private Long hotelId;
    private String name;
    private String location;
    private Integer rating;
}
