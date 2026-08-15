package com.studio.ASP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Payment;
import java.util.List;


@Repository
public interface PayementRepo extends JpaRepository<Payment,Long>{

	List<Payment> findByBookingId(String bookingId);

}
