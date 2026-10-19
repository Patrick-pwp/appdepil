package br.com.appdepil;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AppDepilApplication {

	public static void main(String[] args) {
		SpringApplication.run(AppDepilApplication.class, args);
	}
}
