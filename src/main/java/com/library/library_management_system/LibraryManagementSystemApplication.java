package com.library.library_management_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class LibraryManagementSystemApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(LibraryManagementSystemApplication.class);
		app.setWebApplicationType(WebApplicationType.SERVLET);
		app.run(args);
		System.out.println("MAIN STARTED");
	}
	}
