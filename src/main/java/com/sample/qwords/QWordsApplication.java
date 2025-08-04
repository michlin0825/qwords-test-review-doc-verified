package com.sample.qwords;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main Spring Boot application class for the Q-Words word guessing game.
 * This application provides a web-based word guessing game similar to Wordle.
 */
@SpringBootApplication
public class QWordsApplication {
	
	/**
	 * Main method to start the Spring Boot application.
	 * 
	 * @param args command line arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(QWordsApplication.class, args);
	}
}
