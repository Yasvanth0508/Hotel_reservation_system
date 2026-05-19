package com.example.hrs.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OccupancyReportResponse {
    private Long hotelId;
    private Integer totalRooms;
    private Integer occupiedRooms;
    private Double occupancyRate;
}
