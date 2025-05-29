package ec.edu.ucuenca.mspasarelapagos.config;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

import feign.Request;
import feign.auth.BasicAuthRequestInterceptor;

public class NovaRegistrationAuthFeignConfig {

    @Value("${nova.registrationUser}")
    private String username;

    @Value("${nova.resgistrationPasswd}")
    private String password;

    @Bean
    BasicAuthRequestInterceptor basicAuthRequestInterceptor() {
        return new BasicAuthRequestInterceptor(username, password);
    }

    @Bean
    Request.Options feignOptions() {
        return new Request.Options(
                5,
                TimeUnit.MINUTES,
                5,
                TimeUnit.MINUTES,
                true);
    }

}
