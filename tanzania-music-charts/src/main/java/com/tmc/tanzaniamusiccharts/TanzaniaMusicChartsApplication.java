package com.tmc.tanzaniamusiccharts;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication 
@EnableScheduling
public class TanzaniaMusicChartsApplication {

	public static void main(String[] args) {
		SpringApplication.run(TanzaniaMusicChartsApplication.class, args);
	}

}
