package ec.edu.ucuenca.mspasarelapagos.config;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.OriginMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentStatusMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PlataformPayMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.PaymentStatus;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PlataformPayService;
import ec.edu.ucuenca.mspasarelapagos.service.impl.OriginServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PaymentServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PaymentStatusServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PlataformPayServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfiguration {

    @Bean
    public OriginServiceImpl originService(
        final OriginRepository originRepository,
                final OriginMapper originMapper) {
        return new OriginServiceImpl(originRepository, originMapper);
    }

    @Bean
    public PaymentServiceImpl paymentService(
            final PaymentRepository paymentRepository,
            final PaymentMapper paymentMapper){
        return new PaymentServiceImpl(paymentRepository, paymentMapper);
    }

    @Bean
    public PaymentStatusServiceImpl paymentStatusServiceImpl(
            final PaymentStatusRepository paymentStatusRepository,
            final PaymentStatusMapper paymentStatusMapper){
        return new PaymentStatusServiceImpl(paymentStatusRepository, paymentStatusMapper);
    }

    @Bean
    public PlataformPayServiceImpl plataformPayServiceImpl(
            final PlataformPayRepository plataformPayRepository,
            final PlataformPayMapper plataformPayMapper){
        return new PlataformPayServiceImpl(plataformPayRepository,plataformPayMapper);
    }
}
