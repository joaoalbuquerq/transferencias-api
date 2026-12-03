package com.quack_tech.transferencias_api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class TransferenciasApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(TransferenciasApiApplication.class, args);
	}

}
