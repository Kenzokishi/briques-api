package br.com.kenzokishi.briques;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class BriquesApplication {

    public static void main(String[] args) {
        SpringApplication.run(BriquesApplication.class, args);
    }
}
