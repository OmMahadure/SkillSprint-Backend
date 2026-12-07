package com.main.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.main.entity.User;
import com.main.entity.Role;
import java.util.List;


public interface UserRepo extends JpaRepository<User, Long>{
	
	Optional<User> findByEmail(String email);
	
	boolean existsByEmail(String email);

	List<User> findAllByRoleOrderByNameAsc(Role role);

	Optional<User> findByIdAndRole(Long id, Role role);
}
