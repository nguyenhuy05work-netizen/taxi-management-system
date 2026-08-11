package com.example.qltaxi;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class QltaxiApplication {

	public static void main(String[] args) {
		SpringApplication.run(QltaxiApplication.class, args);
	}
	
}
