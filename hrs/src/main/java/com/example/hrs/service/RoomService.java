package com.example.hrs.service;

import com.example.hrs.dto.request.RoomRequest;
import com.example.hrs.dto.response.RoomResponse;
import com.example.hrs.entity.Hotel;
import com.example.hrs.entity.Room;
import java.util.NoSuchElementException;
import com.example.hrs.repository.HotelRepository;
import com.example.hrs.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;

    public RoomResponse createRoom(RoomRequest request) {
        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + request.getHotelId()));

        Room room = Room.builder()
                .roomNumber(request.getRoomNumber())
                .roomType(request.getRoomType())
                .pricePerNight(request.getPricePerNight())
                .isAvailable(request.getIsAvailable())
                .hotel(hotel)
                .build();
        Room saved = roomRepository.save(room);
        return mapResponse(saved);
    }

    public RoomResponse getRoom(Long roomId) {
        return roomRepository.findById(roomId)
                .map(this::mapResponse)
                .orElseThrow(() -> new NoSuchElementException("Room not found with id " + roomId));
    }

    public List<RoomResponse> listRooms() {
        return roomRepository.findAll().stream()
                .map(this::mapResponse)
                .collect(Collectors.toList());
    }

    public List<RoomResponse> listRoomsByHotel(Long hotelId) {
        return roomRepository.findByHotelHotelId(hotelId).stream()
                .map(this::mapResponse)
                .collect(Collectors.toList());
    }

    public RoomResponse updateRoom(Long roomId, RoomRequest request) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found with id " + roomId));

        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new NoSuchElementException("Hotel not found with id " + request.getHotelId()));

        room.setRoomNumber(request.getRoomNumber());
        room.setRoomType(request.getRoomType());
        room.setPricePerNight(request.getPricePerNight());
        room.setIsAvailable(request.getIsAvailable());
        room.setHotel(hotel);

        Room updated = roomRepository.save(room);
        return mapResponse(updated);
    }

    public void deleteRoom(Long roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new NoSuchElementException("Room not found with id " + roomId));
        roomRepository.delete(room);
    }

    private RoomResponse mapResponse(Room room) {
        return RoomResponse.builder()
                .roomId(room.getRoomId())
                .roomNumber(room.getRoomNumber())
                .roomType(room.getRoomType())
                .pricePerNight(room.getPricePerNight())
                .isAvailable(room.getIsAvailable())
                .hotelId(room.getHotel().getHotelId())
                .hotelName(room.getHotel().getName())
                .build();
    }
}
