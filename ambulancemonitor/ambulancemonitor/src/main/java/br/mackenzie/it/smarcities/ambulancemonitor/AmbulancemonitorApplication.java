package br.mackenzie.it.smarcities.ambulancemonitor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication
@EnableMongoRepositories
public class AmbulancemonitorApplication {

	public static void main(String[] args) {
		SpringApplication.run(AmbulancemonitorApplication.class, args);
	}

}
