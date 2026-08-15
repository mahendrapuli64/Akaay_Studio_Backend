package com.studio.ASP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.OrderPayment;

@Repository
public interface OrderGatewayRepo extends JpaRepository<OrderPayment, Long>{

	OrderPayment findTopByBookingIdOrderByIdDesc(String bookingId);

}
