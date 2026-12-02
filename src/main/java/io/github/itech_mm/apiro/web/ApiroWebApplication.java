package io.github.itech_mm.apiro.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ApiroWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiroWebApplication.class, args);
    }
}
