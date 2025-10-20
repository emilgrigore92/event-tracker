package com.example.eventtracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication
@EnableScheduling
public class EventTrackerApplication {

	public static void main(String[] args) {
		System.out.println("Running on Java " + System.getProperty("java.version"));
		SpringApplication.run(EventTrackerApplication.class, args);
	}

}
