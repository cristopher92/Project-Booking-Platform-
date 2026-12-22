package com.deidda.booking_platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@ConfigurationPropertiesScan
@SpringBootApplication
public class BookingPlatformApplication {

	public static void main(String[] args) {
		SpringApplication.run(BookingPlatformApplication.class, args);
	}

}
