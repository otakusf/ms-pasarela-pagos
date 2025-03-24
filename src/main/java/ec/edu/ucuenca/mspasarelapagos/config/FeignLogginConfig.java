package ec.edu.ucuenca.mspasarelapagos.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import feign.Logger;

@Configuration
public class FeignLogginConfig {

    @Bean
    Logger.Level feignLoggerLevel() {
        System.out.println("Setting log level");
        return Logger.Level.FULL;
    }
}
