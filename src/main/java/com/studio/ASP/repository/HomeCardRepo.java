package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.HomeCard;

@Repository
public interface HomeCardRepo extends JpaRepository<HomeCard,Long>{

	List<HomeCard> findByStatus(String status);
}
