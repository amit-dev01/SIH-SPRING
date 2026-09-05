package gov.in.ncpor.polaris;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PolarisApplication {

    public static void main(String[] args) {
        SpringApplication.run(PolarisApplication.class, args);
    }
}
