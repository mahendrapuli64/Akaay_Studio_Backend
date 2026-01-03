package com.studio.ASP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.AppProperty;

@Repository
public interface AppPropertyRepo extends JpaRepository<AppProperty, Long>{

}
