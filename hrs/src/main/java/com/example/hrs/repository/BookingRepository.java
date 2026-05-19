package com.example.hrs.repository;

import com.example.hrs.entity.Booking;
import com.example.hrs.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByCustomerCustomerId(Long customerId);
    List<Booking> findByRoomHotelHotelId(Long hotelId);

    @Query("select b from Booking b where b.room = :room and b.bookingStatus <> com.example.hrs.enums.BookingStatus.CANCELLED " +
            "and b.checkInDate < :requestedCheckOut and b.checkOutDate > :requestedCheckIn")
    List<Booking> findOverlappingBookings(@Param("room") Room room,
                                          @Param("requestedCheckIn") LocalDate requestedCheckIn,
                                          @Param("requestedCheckOut") LocalDate requestedCheckOut);

    @Query("select count(b) from Booking b where b.room.hotel.hotelId = :hotelId and b.bookingStatus = com.example.hrs.enums.BookingStatus.CONFIRMED " +
            "and :currentDate >= b.checkInDate and :currentDate < b.checkOutDate")
    long countActiveBookingsByHotelId(@Param("hotelId") Long hotelId,
                                      @Param("currentDate") LocalDate currentDate);

    @Query("select count(r) from Room r where r.hotel.hotelId = :hotelId")
    long countRoomsByHotelId(@Param("hotelId") Long hotelId);

    @Query("select b from Booking b where b.bookingStatus <> com.example.hrs.enums.BookingStatus.CANCELLED and b.checkOutDate > :currentDate")
    List<Booking> findActiveBookings(@Param("currentDate") LocalDate currentDate);
}
