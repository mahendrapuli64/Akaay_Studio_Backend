package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Time;

@Repository
public interface TimeRepo extends JpaRepository<Time, Integer>{

	List<Time> findByStatus(String status);

    List<Time> findByStatusAndLocation(String status, String location);
}
