package ec.edu.ucuenca.mspasarelapagos.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import feign.auth.BasicAuthRequestInterceptor;
import org.springframework.context.annotation.Configuration;

@Configuration
public class NovaAuthFeignConfig {

    @Value("${nova.activeCRNUser}")
    private String username;

    @Value("${nova.activeCRNPasswd}")
    private String password;

    @Bean
    public BasicAuthRequestInterceptor basicAuthRequestInterceptor() {
        System.out.println("bruh auth");
        System.out.println(username);
        System.out.println(password);
        return new BasicAuthRequestInterceptor(username, password);
    }
}
