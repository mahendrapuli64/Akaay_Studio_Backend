package com.studio.ASP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Images;

@Repository
public interface ImagesRepo extends JpaRepository<Images, Long>{

	
}
