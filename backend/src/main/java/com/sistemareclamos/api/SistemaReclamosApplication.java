package com.sistemareclamos.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class SistemaReclamosApplication {

	public static void main(String[] args) {
		SpringApplication.run(SistemaReclamosApplication.class, args);
	}

}
