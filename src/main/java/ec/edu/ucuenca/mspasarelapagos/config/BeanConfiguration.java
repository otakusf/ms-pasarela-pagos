package ec.edu.ucuenca.mspasarelapagos.config;

import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponCourseMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.OriginMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentCouponMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentStatusMapper;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PlataformPayMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.AlfrescoCom;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ResponseAlfrescoDto;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.impl.CouponCourseServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.CouponServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.OriginServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PaymentCouponServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PaymentServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PaymentStatusServiceImpl;
import ec.edu.ucuenca.mspasarelapagos.service.impl.PlataformPayServiceImpl;
import ec.edu.ucuenca.ucperson.models.Person;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.multipart.MultipartFile;

@Configuration
public class BeanConfiguration {

    @Bean
    public PersonCom personCom(){
        return new PersonCom() {
            @Override
            public Person searchIdentificationByPriority(String identification, String token) {
                return null;
            }
        };
    }

    @Bean
    public AlfrescoCom alfrescoCom(){
        return new AlfrescoCom() {
            @Override
            public ResponseAlfrescoDto uploadImage(@RequestBody MultipartFile multipartFile) {
                return null;
            }
        };
    }

    @Bean
    public OriginServiceImpl originService(
        final OriginRepository originRepository,
                final OriginMapper originMapper) {
        return new OriginServiceImpl(originRepository, originMapper);
    }

    @Bean
    public PaymentServiceImpl paymentService(
            final PaymentRepository paymentRepository,
            final PaymentStatusRepository paymentStatusRepository,
            final PlataformPayRepository plataformPayRepository,
            final OriginRepository originRepository,
            final PaymentCouponRepository paymentCouponRepository,
            final PaymentMapper paymentMapper,
            final CouponCourseRepository couponCourseRepository,
            final AlfrescoCom alfrescoCom,
            final PersonCom personCom){
        return new PaymentServiceImpl(paymentRepository, paymentStatusRepository,plataformPayRepository,originRepository,paymentCouponRepository,paymentMapper, couponCourseRepository,alfrescoCom, personCom);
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

    @Bean
    public CouponServiceImpl couponServiceImpl(
            final CouponRepository couponRepository,
            final CouponMapper couponMapper){
        return new CouponServiceImpl(couponRepository,couponMapper);
    }

    @Bean
    public CouponCourseServiceImpl couponCourseServiceImpl(
            final CouponCourseRepository couponCourseRepository,
            final CouponRepository couponRepository,
            final CouponCourseMapper couponCourseMapper){
        return new CouponCourseServiceImpl(couponCourseRepository,couponRepository,couponCourseMapper);
    }

    @Bean
    public PaymentCouponServiceImpl paymentCouponService(
            final PaymentCouponRepository paymentCouponRepository,
            final PaymentRepository paymentRepository,
            final PaymentStatusRepository paymentStatusRepository,
            final CouponRepository couponRepository,
            final CouponCourseRepository couponCourseRepository,
            final PaymentCouponMapper paymentCouponMapper){
        return new PaymentCouponServiceImpl(paymentCouponRepository,paymentRepository,paymentStatusRepository,couponRepository,couponCourseRepository,paymentCouponMapper);
    }
}
