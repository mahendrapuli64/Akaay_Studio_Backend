package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Occasions;

@Repository
public interface OccasionsRepo extends JpaRepository<Occasions, Long>{

	List<Occasions> findByStatus(String status);

	Occasions findByTitle(String title);

}
