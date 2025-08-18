package com.flightservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@EnableCaching
@EnableKafka
@EnableAsync
@EnableScheduling
@EnableTransactionManagement
@ComponentScan
public class FlightServiceApplication {

    /**
     * Main method to start the Flight Service application
     *
     * @param args command line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(FlightServiceApplication.class, args);
        System.out.println("""

            ✈️  Flight Management System - Flight Service Started Successfully!
            
            🚀 Server running on: http://localhost:8082/api/v1
            📚 Swagger UI: http://localhost:8082/api/v1/swagger-ui.html
            📊 Health Check: http://localhost:8082/api/v1/actuator/health
            
            🎯 Ready to handle flight operations!
            """);
    }
}