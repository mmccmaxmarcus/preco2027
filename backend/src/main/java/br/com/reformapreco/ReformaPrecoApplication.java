package br.com.reformapreco;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ReformaPrecoApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReformaPrecoApplication.class, args);
    }
}
