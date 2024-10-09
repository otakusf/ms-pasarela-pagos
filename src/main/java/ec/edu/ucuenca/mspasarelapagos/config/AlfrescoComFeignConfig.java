package ec.edu.ucuenca.mspasarelapagos.config;

import ec.edu.ucuenca.mspasarelapagos.model.exception.CustomErrorDecoder;
import feign.codec.ErrorDecoder;
import org.springframework.context.annotation.Bean;

public class AlfrescoComFeignConfig {

    @Bean
    public ErrorDecoder errorDecoder() {
        return new CustomErrorDecoder();
    }
}
