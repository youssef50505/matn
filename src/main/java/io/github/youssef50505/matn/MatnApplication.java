package io.github.youssef50505.matn;

import io.github.youssef50505.matn.config.MatnProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(MatnProperties.class)
public class MatnApplication {

	public static void main(String[] args) {
		SpringApplication.run(MatnApplication.class, args);
	}

}
