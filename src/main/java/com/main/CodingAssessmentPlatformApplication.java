package com.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class CodingAssessmentPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(CodingAssessmentPlatformApplication.class, args);
	}

}
