package com.studio.ASP.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Booking;
import com.studio.ASP.entity.Expenses;
import java.util.List;


@Repository
public interface ExpensesRepo extends JpaRepository<Expenses, Long>{

	Expenses findByNameAndBooking_Id(String name, Long bookingId);

	void deleteByBooking_Id(Long id);

	List<Expenses> findByBooking(Booking booking);
	
}
