
package com.civicpulse.welfare;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EntityScan(basePackages = "com.civicpulse.welfare.domain")
@EnableJpaRepositories(basePackages = "com.civicpulse.welfare.repository")
public class WelfareServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(WelfareServiceApplication.class, args);
    }
}
