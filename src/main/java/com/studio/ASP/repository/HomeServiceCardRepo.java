package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.HomeServiceCard;

@Repository
public interface HomeServiceCardRepo extends JpaRepository<HomeServiceCard, Long>{
	
	List<HomeServiceCard> findByStatus(String status);

}
