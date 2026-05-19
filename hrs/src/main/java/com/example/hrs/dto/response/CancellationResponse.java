package com.example.hrs.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CancellationResponse {
    private Long bookingId;
    private String bookingStatus;
    private String refundDetails;
}
