package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Theater;

@Repository
public interface TheaterRepo extends JpaRepository<Theater, Integer>{
	
	List<Theater> findByStatusAndLocation(String status,String location);

    List<Theater> findByStatus(String status);
	Theater findByName(String name);
}
