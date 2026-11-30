package com.javaquest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal de inicialização da aplicação backend Java Quest (Spring Boot).
 */
@SpringBootApplication
public class JavaQuestApplication {

	/**
	 * Construtor padrão da aplicação Spring Boot.
	 */
	public JavaQuestApplication() {
	}

	/**
	 * Ponto de entrada da aplicação Java Quest.
	 *
	 * @param args argumentos de linha de comando repassados ao Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(JavaQuestApplication.class, args);
	}

}
