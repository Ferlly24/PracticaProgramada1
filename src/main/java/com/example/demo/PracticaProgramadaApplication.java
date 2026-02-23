package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {"com.example", "com.tienda"})
@EnableJpaRepositories(basePackages = {"com.example.repository"})
@EntityScan(basePackages = {"com.tienda", "com.example"})
public class PracticaProgramadaApplication {

	public static void main(String[] args) {
		SpringApplication.run(PracticaProgramadaApplication.class, args);
	}

}