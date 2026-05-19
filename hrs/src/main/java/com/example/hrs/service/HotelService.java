package com.example.hrs.service;

import com.example.hrs.dto.request.HotelRequest;
import com.example.hrs.dto.response.HotelResponse;
import com.example.hrs.entity.Hotel;
import java.util.NoSuchElementException;
import com.example.hrs.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HotelService {

    private final HotelRepository hotelRepository;

    public HotelResponse createHotel(HotelRequest request) {
        Hotel hotel = Hotel.builder()
                .name(request.getName())
                .location(request.getLocation())
                .rating(request.getRating())
                .build();
        Hotel saved = hotelRepository.save(hotel);
        return mapResponse(saved);
    }

    public HotelResponse getHotel(Long hotelId) {
        return hotelRepository.findById(hotelId)
                .map(this::mapResponse)
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + hotelId));
    }

    public List<HotelResponse> listHotels() {
        return hotelRepository.findAll().stream()
                .map(this::mapResponse)
                .collect(Collectors.toList());
    }

    public HotelResponse updateHotel(Long hotelId, HotelRequest request) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + hotelId));
        hotel.setName(request.getName());
        hotel.setLocation(request.getLocation());
        hotel.setRating(request.getRating());
        Hotel updated = hotelRepository.save(hotel);
        return mapResponse(updated);
    }

    public void deleteHotel(Long hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + hotelId));
        hotelRepository.delete(hotel);
    }

    private HotelResponse mapResponse(Hotel hotel) {
        return HotelResponse.builder()
                .hotelId(hotel.getHotelId())
                .name(hotel.getName())
                .location(hotel.getLocation())
                .rating(hotel.getRating())
                .build();
    }
}
