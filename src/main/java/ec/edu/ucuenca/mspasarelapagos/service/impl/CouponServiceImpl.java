package ec.edu.ucuenca.mspasarelapagos.service.impl;

import com.aventrix.jnanoid.jnanoid.NanoIdUtils;
import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.TypeCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;
    private final TypeCouponRepository typeCouponRepository;

    @Override
    public CouponDto createCoupon(CouponDto coupon) {
        try {
            TypeCouponEntity typeCoupon=typeCouponRepository.findByDescription(coupon.getType());
            CouponEntity couponEntity= couponMapper.toEntity(coupon);
            DatosSession datosSession=new DatosSession();
            couponEntity.setCode(generateCodeCoupon());
            couponEntity.setFechaCreacion(new Date());
            couponEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            couponEntity.setEstaActivo("S");
            couponEntity.setTypeCoupon(typeCoupon);
            CouponDto couponNew= couponMapper.entityTo(couponRepository.save(couponEntity));
            log.info("SUCCESS CREATE COUPON WITH ID: "+couponNew.getIdCoupon());
            return couponNew;
        }catch (MapperException ex){
            log.error("ERROR MAPPING ENTITY FOR COUPON: "+coupon.getType()+" "+ex.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + coupon.getType(), ex);
        }catch (Exception e){
            log.error("ERROR, COUPON SERVICE "+e.getMessage());
            throw new PasarelaPagosException("ERROR, COUPON SERVICE ", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    public CouponDto findCoupon(Long idCoupon) {
        try {
            CouponEntity couponEntity=couponRepository.findByIdCoupon(idCoupon);
            if (couponEntity==null){
                log.error("ERROR, COUPON NOT FOUND BECAUSE THE COUPON DOES NOT EXIST ");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND BECAUSE THE COUPON DOES NOT EXIST ",HttpStatus.NOT_FOUND);
            }
            log.info("SUCCESS FIND COUPON WITH ID: "+idCoupon);
            return couponMapper.entityTo(couponEntity);
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR COUPON: "+idCoupon);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + idCoupon, e);
        }
    }

    @Override
    public CouponDto updateCoupon(CouponDto coupon) {
        try {
            DatosSession datosSession=new DatosSession();
            CouponEntity couponEntity=couponRepository.findByIdCoupon(Long.valueOf(coupon.getIdCoupon()));
            TypeCouponEntity typeCoupon=typeCouponRepository.findByDescription(coupon.getType());
            if (couponEntity==null){
                log.error("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST", HttpStatus.NOT_FOUND);
            }
            try {
                couponEntity=setCoupon(couponEntity,coupon,typeCoupon,datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            CouponDto couponNew= couponMapper.entityTo(couponRepository.save(couponEntity));
            log.info("SUCCESS UPDATE COUPON WITH ID: "+couponNew.getIdCoupon());
            return couponNew;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR COUPON: "+coupon.getType());
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + coupon.getType(), e);
        }
    }

    @Override
    public CouponDto deleteCoupon(Long idCoupon) {
        try {
            DatosSession datosSession = new DatosSession();
            CouponEntity couponEntity = couponRepository.findByIdCoupon(idCoupon);
            if (couponEntity==null){
                log.error("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST");
                throw new PasarelaPagosException("ERROR, COUPON NOT FOUND OR THE COUPON DOES NOT EXIST", HttpStatus.NOT_FOUND);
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
            CouponDto couponNew=couponMapper.entityTo(couponRepository.save(couponEntity));
            log.info("SUCCESS DELETE COUPON WITH ID: "+idCoupon);
            return couponNew;
        } catch (MapperException e) {
            log.error("ERROR MAPPING ENTITY FOR COUPON: "+idCoupon);
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON: " + idCoupon, e);
        }
    }

    @Override
    public List<CouponDto> listAllCouponsActive() {
        try {
            List<CouponEntity> couponEntities=couponRepository.findAllActive();
            List<CouponDto> listCoupons=new ArrayList<>();
            if (couponEntities!=null){
                for (CouponEntity couponEntity:couponEntities){
                    listCoupons.add(couponMapper.entityTo(couponEntity));
                }
            }
            log.info("SUCCESS LIST ALL COUPONS");
            return listCoupons;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR COUPON");
            throw new MapperException("ERROR MAPPING ENTITY FOR COUPON", e);
        }
    }

    public String generateCodeCoupon(){
        String code;
        do {
            code=NanoIdUtils.randomNanoId(NanoIdUtils.DEFAULT_NUMBER_GENERATOR, NanoIdUtils.DEFAULT_ALPHABET, 15);
        }while (couponRepository.findByCode(code)!=null);
        return code;
    }

    public CouponEntity setCoupon(CouponEntity couponEntity, CouponDto coupon, TypeCouponEntity typeCoupon, String usuario){
        couponEntity.setCode(coupon.getCode());
        couponEntity.setTypeCoupon(typeCoupon);
        couponEntity.setDiscountPercentage(coupon.getDiscountPercentage());
        couponEntity.setPersonLimit(coupon.getPersonLimit());
        couponEntity.setDescription(coupon.getDescription());
        couponEntity.setValidFrom(coupon.getValidFrom());
        couponEntity.setValidTo(coupon.getValidTo());
        couponEntity.setStatus(coupon.getStatus());
        couponEntity.setFechaCreacion(couponEntity.getFechaCreacion());
        couponEntity.setUsuarioCreacion(couponEntity.getUsuarioCreacion());
        couponEntity.setFechaActualizacion(new Date());
        couponEntity.setUsuarioActualizacion(usuario);
        return couponEntity;
    }
}
