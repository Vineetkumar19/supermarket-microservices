package com.supermarket.stock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients         // scan for @FeignClient interfaces
public class StockServiceApplication {

	public static void main(String[] args) {

		SpringApplication.run(StockServiceApplication.class, args);
	}

}
