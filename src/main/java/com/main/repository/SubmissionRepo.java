package com.main.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.main.entity.Submission;

@Repository
public interface SubmissionRepo extends JpaRepository<Submission, Long>{
	
	
}
