package ro.unibuc.impactxp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ImpactXpApplication {
    public static void main(String[] args) {
        SpringApplication.run(ImpactXpApplication.class, args);
    }
}
