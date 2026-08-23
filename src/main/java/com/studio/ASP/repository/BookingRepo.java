package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Booking;

@Repository
public interface BookingRepo extends JpaRepository<Booking, Long>{

	List<Booking> findByBookedDate(String bookedDate);

    List<Booking> findByBookedDateAndBookedTimeIdAndBookingStatusIn(
            String bookedDate,
            String bookedTimeId,
            List<String> bookingStatus
    );

	Booking findByBookingId(String bookId);

    List<Booking> findByTheaterIdIn(List<String> theaterId);

    @Query("SELECT b.location FROM Booking b WHERE b.bookingId = :id")
    String findLocationById(@Param("id") String id);
}
