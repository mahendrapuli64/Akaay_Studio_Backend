package com.studio.ASP.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.studio.ASP.entity.Admin;
import java.util.List;


@Repository
public interface AdminRepo extends JpaRepository<Admin, Long>{

	List<Admin> findByEmailId(String emailId);

    List<Admin> findByHashCode(String hashCode);

}
