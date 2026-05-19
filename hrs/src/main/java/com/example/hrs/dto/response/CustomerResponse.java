package com.example.hrs.dto.response;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CustomerResponse {
    private Long customerId;
    private String name;
    private String email;
    private String phoneNumber;
}
