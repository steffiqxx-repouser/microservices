package com.example.records;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RecordSpringBootAppWithRedisApplication {

	public static void main(String[] args) {
		SpringApplication.run(RecordSpringBootAppWithRedisApplication.class, args);
	}

}
