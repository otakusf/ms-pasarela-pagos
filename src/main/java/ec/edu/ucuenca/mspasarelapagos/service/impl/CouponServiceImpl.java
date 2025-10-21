package ec.edu.ucuenca.mspasarelapagos.service.impl;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponMapper;
import ec.edu.ucuenca.mspasarelapagos.components.couponValidator.CouponValidator;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponUpdateDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentConfigurationEnum;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.entity.StudentRegistrationEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.StudentRegistrationRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.TypeCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import ec.edu.ucuenca.mspasarelapagos.service.OriginService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.NewPersonCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.alumni.model.Alumni;
import ec.edu.ucuenca.util.exception.UCuencaException;
import feign.FeignException;
import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.hibernate.exception.spi.ViolatedConstraintNameExtractor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.Console;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Class service implement for coupon
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;
    private final TypeCouponRepository typeCouponRepository;
    private final StudentRegistrationRepository studentRegistrationRepository;
    private final PaymentRepository paymentRepository;
    private final OriginRepository originRepository;
    private final CouponCourseRepository couponCourseRepository;
    private final ProductVirtualKeyService productVirtualKeyService;
    private final NewPersonCom newPersonCom;

    private final List<CouponValidator> validators;
    private Map<Long, CouponValidator> validatorMap;

    @Value("${intercomToken}")
    private String token;

    @PostConstruct
    public void initValidatorMap() {
        this.validatorMap = validators.stream()
                .collect(Collectors.toMap(CouponValidator::getTypeId, Function.identity()));
    }

    /**
     * Method to create a new coupon
     * 
     * @param coupon
     * @return couponDto
     */
    @Override
    public CouponDto createCoupon(CouponCreateDto coupon) {
        try {
            TypeCouponEntity typeCoupon = typeCouponRepository.findByIdTypeCoupon(coupon.getTypeCoupon());

            OriginEntity origin = originRepository.findByIdOrigin(coupon.getIdOrigin());

            if (origin == null) {
                log.error("ERROR ORIGIN NOT FOIND");
                throw new PasarelaPagosException("ERROR ORIGIN NOT FOIND", HttpStatus.BAD_REQUEST);
            }

            if ((typeCoupon.getIdTypeCoupon() == 4 && coupon.getIdFaculty() == null)
                    || (typeCoupon.getIdTypeCoupon() != 4 && coupon.getIdFaculty() != null)) {
                log.error("ERROR, FACULTY ID FOR THIS TYPE OF COUPON: " + coupon.getTypeCoupon());
                throw new PasarelaPagosException("ERROR, FACULTY ID FOR THIS TYPE OF COUPON", HttpStatus.BAD_REQUEST);
            }

            CouponEntity couponEntityNew = setCouponNew(coupon, typeCoupon, origin);
            CouponDto couponNew = couponMapper.entityTo(couponRepository.save(couponEntityNew));
            log.info("SUCCESS CREATE COUPON WITH ID: " + couponNew.getIdCoupon());
            return couponNew;

        } catch (MapperException ex) {
            log.error("ERROR MAPPING ENTITY FOR COUPON: " + coupon.getTypeCoupon() + " " + ex.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + coupon.getTypeCoupon(), ex);
        }
    }

    /**
     * Method to find a coupon by id
     * 
     * @param idCoupon
     * @return couponDto
     */
    @Override
    public CouponDto findCouponIdCoupon(Long idCoupon) {
        try {
            CouponEntity couponEntity = couponRepository.findByIdCouponWithoutVigent(idCoupon);
            if (couponEntity == null) {
                log.error("ERROR, COUPON NOT FOUND BECAUSE THE COUPON DOES NOT EXIST ");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND BECAUSE THE COUPON DOES NOT EXIST ",
                        HttpStatus.NOT_FOUND);
            }
            log.info("SUCCESS FIND COUPON WITH ID: " + idCoupon);
            return couponMapper.entityTo(couponEntity);
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON: " + idCoupon);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + idCoupon, e);
        }
    }

    /**
     * Method to find a coupon by code coupon
     * 
     * @param codeCoupon
     * @return CouponDto
     */
    @Override
    public CouponDto findCouponCodeCoupon(String codeCoupon) {
        try {
            CouponEntity couponEntity = couponRepository.findByCode(codeCoupon);
            if (couponEntity == null) {
                log.error("ERROR, COUPON NOT FOUND BECAUSE THE COUPON DOES NOT EXIST ");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND BECAUSE THE COUPON DOES NOT EXIST ",
                        HttpStatus.NOT_FOUND);
            }
            log.info("SUCCESS FIND COUPON WITH CODE: " + codeCoupon);
            return couponMapper.entityTo(couponEntity);
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON: " + codeCoupon);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + codeCoupon, e);
        }
    }

    /**
     * Method to update a coupon
     * 
     * @param coupon
     * @return couponDto
     */
    @Override
    public CouponDto updateCoupon(CouponUpdateDto coupon) {
        try {
            CouponEntity couponEntity = couponRepository.findByIdCouponAdmin(Long.valueOf(coupon.getIdCoupon()));
            if (couponEntity == null) {
                log.error("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST",
                        HttpStatus.NOT_FOUND);
            }
            couponEntity = setCoupon(couponEntity, coupon);
            CouponDto couponNew = couponMapper.entityTo(couponRepository.save(couponEntity));
            log.info("SUCCESS UPDATE COUPON WITH ID: " + couponNew.getIdCoupon());
            return couponNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON: " + coupon.getTypeCoupon());
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + coupon.getTypeCoupon(), e);
        }
    }

    /**
     * Method to logical remove a coupon
     * 
     * @param idCoupon
     * @return couponDto
     */
    @Override
    public CouponDto deleteCoupon(Long idCoupon) {
        try {
            DatosSession datosSession = new DatosSession();
            CouponEntity couponEntity = couponRepository.findByIdCouponWithoutVigent(idCoupon);
            if (couponEntity == null) {
                log.error("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST",
                        HttpStatus.NOT_FOUND);
            }
            couponEntity.setFechaCreacion(couponEntity.getFechaCreacion());
            couponEntity.setUsuarioCreacion(couponEntity.getUsuarioCreacion());
            couponEntity.setFechaActualizacion(new Date());
            try {
                couponEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            couponEntity.setEstaActivo("N");
            CouponDto couponNew = couponMapper.entityTo(couponRepository.save(couponEntity));
            log.info("SUCCESS DELETE COUPON WITH ID: " + idCoupon);
            return couponNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON: " + idCoupon);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + idCoupon, e);
        }
    }

    /**
     * Method that validate the vigent of coupon
     * 
     * @param idPayment
     * @param codeCoupon
     * @return boolean when valid is true or false
     */
    @Override
    public boolean validCoupon(Long idPayment, String codeCoupon) {
        PaymentEntity paymentEntity = paymentRepository.findByIdPayment(idPayment);
        CouponEntity couponEntity = couponRepository.findByCodeAndCouponValid(codeCoupon);
        if (couponEntity == null) {
            log.error("ERROR, COUPON NOT FOUND OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, COUPON NOT FOUND OR NOT VIGENT", HttpStatus.NOT_FOUND);
        } else {

            // NovaCourseConfiguration config = (NovaCourseConfiguration)
            // paymentEntity.getConfigs().get(0).getConfig();
            NovaCourseConfiguration config = (NovaCourseConfiguration) paymentEntity.getConfigs().iterator().next()
                    .getConfig();

            Map<String, Object> keyBody = new HashMap<>();
            keyBody.put("configType", PaymentConfigurationEnum.NOVA_COURSE.toString());
            keyBody.put("crn", paymentEntity.getProductId());
            keyBody.put("lvlCode", config.getLvlCode());
            keyBody.put("termCode", config.getTermCode());
            keyBody.put("programCode", config.getProgramCode());

            ProductVirtualKeyEntity virtualKeyEntity = productVirtualKeyService
                    .getVirtualKey(paymentEntity.getOrigin().getIdOrigin(), keyBody);

            if (virtualKeyEntity == null) {
                log.error("ERROR, COUPON NOT MATCH WITH COURSE ");
                throw new PasarelaPagosException("ERROR, COUPON NOT MATCH WITH COURSE ", HttpStatus.FORBIDDEN);
            }

            CouponCourseEntity couponCourseEntity = couponCourseRepository
                    .findByCourseIdAndCoupon(virtualKeyEntity, couponEntity);
            if (couponCourseEntity == null) {
                log.error("ERROR, COUPON NOT MATCH WITH COURSE ");
                throw new PasarelaPagosException("ERROR, COUPON NOT MATCH WITH COURSE ", HttpStatus.FORBIDDEN);
            }

            CouponValidator validator = validatorMap.get(couponEntity.getTypeCoupon().getIdTypeCoupon());

            // boolean validate = validateFirstType(couponDto, paymentEntity);
            // boolean validateSecond = validateSecondType(couponDto, paymentEntity);
            // if (validate || validateSecond) {
            // return true;
            // }

            return validator.validate(couponEntity, paymentEntity);
        }
    }

    /**
     * Method that list all coupons active
     * 
     * @return list of couponDto
     */
    @Override
    public List<CouponDto> listAllCouponsActive() {
        try {
            List<CouponEntity> couponEntities = couponRepository.findAllActive();
            List<CouponDto> listCoupons = new ArrayList<>();
            if (couponEntities != null) {
                for (CouponEntity couponEntity : couponEntities) {
                    listCoupons.add(couponMapper.entityTo(couponEntity));
                }
            }
            log.info("SUCCESS LIST ALL COUPONS");
            return listCoupons;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON");
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON", e);
        }
    }

    @Override
    public List<CouponDto> listAllCoupons() {
        try {
            List<CouponEntity> couponEntities = couponRepository.findAll();
            List<CouponDto> listCoupons = new ArrayList<>();
            if (couponEntities != null) {
                for (CouponEntity couponEntity : couponEntities) {
                    listCoupons.add(couponMapper.entityTo(couponEntity));
                }
            }
            log.info("SUCCESS LIST ALL COUPONS");
            return listCoupons;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON");
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON", e);
        }
    }

    @Override
    public List<CouponDto> listAllCouponsByOrigin(Long originId) {
        try {

            List<CouponEntity> couponEntities = couponRepository.findAllByOrigin(originId);
            List<CouponDto> listCoupons = new ArrayList<>();
            if (couponEntities != null) {
                for (CouponEntity couponEntity : couponEntities) {
                    listCoupons.add(couponMapper.entityTo(couponEntity));
                }
            }
            log.info("SUCCESS LIST ALL COUPONS");
            return listCoupons;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON");
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON", e);
        }
    }

    @Override
    public CouponDto findCouponByProductIdAndTypeId(Long idProduct, Long typeId) {
        List<CouponEntity> couponEntities = couponRepository.findAll();

        if (couponEntities.size() == 0) {
            log.error("ERROR: No available coupons were found for product: " + idProduct + " and type: " + typeId);
            throw new PasarelaPagosException("ERROR: NO COUPON AVAILABLE", HttpStatus.NOT_FOUND);
        }

        if (couponEntities.size() == 1) {
            return couponMapper.entityTo(couponEntities.get(0));
        }

        couponEntities.sort(Comparator.comparing(CouponEntity::getDiscountPercentage).reversed());
        CouponEntity bestCoupon = couponEntities.get(0);

        return couponMapper.entityTo(bestCoupon);
    }

    public String generateCodeCoupon() {
        String code;
        do {
            code = NanoIdUtils.randomNanoId(NanoIdUtils.DEFAULT_NUMBER_GENERATOR, NanoIdUtils.DEFAULT_ALPHABET, 15);
        } while (couponRepository.findByCode(code) != null);
        return code;
    }

    /**
     * Method to set a coupon for update
     * 
     * @param couponEntity
     * @param couponUpdate
     * @return couponEntity
     */
    public CouponEntity setCoupon(CouponEntity couponEntity, CouponUpdateDto couponUpdate) {
        TypeCouponEntity typeCoupon = typeCouponRepository.findByIdTypeCoupon(couponUpdate.getTypeCoupon());
        if ((typeCoupon.getIdTypeCoupon() == 4 && couponUpdate.getIdFaculty() == null)
                || (typeCoupon.getIdTypeCoupon() != 4 && couponUpdate.getIdFaculty() != null)) {
            log.error("ERROR, ID FACULTY FOR THIS TYPE OF COUPON: " + couponUpdate.getTypeCoupon());
            throw new PasarelaPagosException("ERROR, ID FACULTY FOR THIS TYPE OF COUPON", HttpStatus.BAD_REQUEST);
        } else {
            updateIfNotNull(() -> typeCoupon, couponEntity::setTypeCoupon);
            updateIfNotNull(() -> couponUpdate.getCode(), couponEntity::setCode);
            updateIfNotNull(() -> couponUpdate.getDiscountPercentage(), couponEntity::setDiscountPercentage);
            updateIfNotNull(() -> couponUpdate.getDescription(), couponEntity::setDescription);

            // Yes, 5 hours to avoid any issues with timezones
            updateIfNotNull(() -> couponUpdate.getValidFrom().withHour(5).withMinute(0).withSecond(0).withNano(0),
                    couponEntity::setValidFrom);
            updateIfNotNull(() -> couponUpdate.getValidTo().withHour(5).withMinute(0).withSecond(0).withNano(0),
                    couponEntity::setValidTo);
            updateIfNotNull(() -> couponUpdate.getStatus(), couponEntity::setStatus);
            couponEntity.setIdFaculty(couponUpdate.getIdFaculty());
            couponEntity.setFechaActualizacion(new Date());
            DatosSession datosSession = new DatosSession();
            try {
                couponEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            } catch (UCuencaException e) {
                throw new RuntimeException(e);
            }
            return couponEntity;
        }
    }

    /**
     * Method to set a new coupon for create
     * 
     * @param coupon
     * @param typeCouponEntityNew
     * @return couponEntity
     */
    public CouponEntity setCouponNew(CouponCreateDto coupon, TypeCouponEntity typeCouponEntityNew,
            OriginEntity origin) {
        try {
            CouponEntity couponEntity = new CouponEntity();
            DatosSession datosSession = new DatosSession();

            couponEntity.setCode(generateCodeCoupon());
            couponEntity.setTypeCoupon(typeCouponEntityNew);
            couponEntity.setOrigin(origin);
            couponEntity.setDiscountPercentage(coupon.getDiscountPercentage());
            couponEntity.setDescription(coupon.getDescription());

            // Yes, 5 hours to avoid any issues with timezones
            // couponEntity.setValidFrom(coupon.getValidFrom().withHour(5).withMinute(0).withSecond(0).withNano(0));
            // couponEntity.setValidTo(coupon.getValidTo().withHour(5).withMinute(0).withSecond(0).withNano(0));
            couponEntity.setValidFrom(coupon.getValidFrom().with(LocalTime.MIN)); // 00:00
            couponEntity.setValidTo(coupon.getValidTo().with(LocalTime.MAX));
            couponEntity.setStatus(coupon.getStatus());
            couponEntity.setIdFaculty(coupon.getIdFaculty());
            couponEntity.setFechaCreacion(new Date());
            couponEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            couponEntity.setEstaActivo("S");
            return couponEntity;
        } catch (Exception e) {
            log.error("ERROR, COUPON SERVICE " + e.getMessage());
            throw new PasarelaPagosException("ERROR, COUPON SERVICE ", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * Method to validate the first type of alumni coupon
     * 
     * @param coupon
     * @param paymentEntity
     * @return boolean when valid is true or false
     */
    private boolean validateFirstType(CouponDto coupon, PaymentEntity paymentEntity) {
        if (coupon.getTypeCoupon().getIdTypeCoupon() == 1) {
            return true;
        }
        if (coupon.getTypeCoupon().getIdTypeCoupon() == 2) {
            // validar Alumni
            // Long idDatosAlumni = alumniMap
            // .entityTo(alumniCom.getDataAlumni(paymentEntity.getIdentification(), token));

            try {
                Alumni alumni = newPersonCom.getAlumni(paymentEntity.getIdentification());
                if (alumni.getAlumniId() == null)
                    return false;
                return true;
            } catch (FeignException e) {
                switch (e.status()) {
                    case 404:
                        throw new PasarelaPagosException("ERROR, ALUMNI NOT FOUND ", HttpStatus.NOT_FOUND);
                    default:
                        System.out.println("Unhandled error: " + e.status());
                        return false;
                }
            }
        }
        return false;
    }

    private boolean validateSecondType(CouponDto coupon, PaymentEntity paymentEntity) {

        try {

            // List<StudentDTO> res =
            // personCom.searchStudentByIdentification(paymentEntity.getIdentification(),
            // token);
            //
            // if (res.size() == 0) {
            // return false;
            // }
            //
            // StudentDTO student = res.get(0);

            // Since we are using the new Person API the idPerson is not the same as the SGA
            // ids needed. Carefull with that
            // Long idFaculty = enrollmentMap
            // .entityTo(enrollmentCom.getDataStudent(student.getPersonSgaId(), "noToken"));

            // if (coupon.getTypeCoupon().getIdTypeCoupon() == 4) {
            // // validar Estudiante por facultad
            // if (idFaculty == null || idFaculty != coupon.getIdFaculty()) {
            // log.error("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT OR NOT MATCH FACULTY");
            // throw new PasarelaPagosException("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT
            // OR NOT MATCH FACULTY",
            // HttpStatus.NOT_FOUND);
            // } else {
            // return true;
            // }
            // }
            if (coupon.getTypeCoupon().getIdTypeCoupon() == 3) {
                // validar Estudiante general
                //
                StudentRegistrationEntity registration = studentRegistrationRepository
                        .findByCardnumber(paymentEntity.getIdentification()).orElse(null);

                System.out.println("********************* registration");
                System.out.println(registration);
                if (registration == null) {
                    log.error("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT");
                    throw new PasarelaPagosException("ERROR, ENROLLMENT NOT FOUND, NOT A STUDENT",
                            HttpStatus.FORBIDDEN);
                }
                return true;

            }

            return false;

        } catch (FeignException.NotFound e) {
            // This might happen the personCom resolves on a 404
            return false;
        }
    }

    /**
     * Method that update a value if is not null
     * 
     * @param getter
     * @param setter
     * @param <T>
     */
    private <T> void updateIfNotNull(Supplier<T> getter, Consumer<T> setter) {
        T value = getter.get();
        if (value != null) {
            setter.accept(value);
        }
    }

}
