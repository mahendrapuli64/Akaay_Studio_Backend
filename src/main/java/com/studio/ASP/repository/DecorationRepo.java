package com.studio.ASP.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Decoration;

@Repository
public interface DecorationRepo extends JpaRepository<Decoration, Long>{

	List<Decoration> findByStatus(String status);

    List<Decoration> findByStatusAndLocation(String status, String location);

}
