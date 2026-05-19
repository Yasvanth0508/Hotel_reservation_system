package com.example.hrs.controller;

import com.example.hrs.dto.response.OccupancyReportResponse;
import com.example.hrs.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportController {

    private final BookingService bookingService;

    @GetMapping("/hotel/{hotelId}/occupancy")
    public ResponseEntity<OccupancyReportResponse> occupancyReport(@PathVariable Long hotelId) {
        return ResponseEntity.ok(bookingService.getOccupancyReport(hotelId));
    }
}
