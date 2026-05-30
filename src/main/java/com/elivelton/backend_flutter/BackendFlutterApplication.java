package com.elivelton.backend_flutter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class BackendFlutterApplication {

	public static void main(String[] args) {
		SpringApplication.run(BackendFlutterApplication.class, args);
	}

}
