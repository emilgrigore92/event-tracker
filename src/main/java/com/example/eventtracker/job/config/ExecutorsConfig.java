package com.example.eventtracker.job.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class ExecutorsConfig {

	@Bean(destroyMethod = "shutdown")
	public ExecutorService eventExecutor() {
		return Executors.newVirtualThreadPerTaskExecutor();
	}
}
