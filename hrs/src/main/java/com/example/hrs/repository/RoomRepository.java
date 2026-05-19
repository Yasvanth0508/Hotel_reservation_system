package com.example.hrs.repository;

import com.example.hrs.entity.Room;
import com.example.hrs.enums.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    List<Room> findByHotelHotelIdAndRoomTypeAndIsAvailableTrue(Long hotelId, RoomType roomType);
    List<Room> findByHotelHotelId(Long hotelId);
    boolean existsByRoomNumberAndHotelHotelId(String roomNumber, Long hotelId);
}
