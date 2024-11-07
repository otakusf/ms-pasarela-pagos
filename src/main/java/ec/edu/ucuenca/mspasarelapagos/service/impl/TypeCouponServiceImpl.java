package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.TypeCouponMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.TypeCouponDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.TypeCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.TypeCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.TypeCouponService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
/**
 * Class service implement for type coupon
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TypeCouponServiceImpl implements TypeCouponService {

    private final TypeCouponRepository typeCouponRepository;
    private final TypeCouponMapper typeCouponMapper;

    /**
     * Method create new type coupon
     * @param typeCoupon
     * @return
     */
    @Override
    public TypeCouponDto createTypeCoupon(TypeCouponDto typeCoupon) {
        try {
            TypeCouponEntity typeCouponEntity=typeCouponMapper.toEntity(typeCoupon);
            DatosSession datosSession=new DatosSession();
            typeCouponEntity.setFechaCreacion(new Date());
            typeCouponEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            typeCouponEntity.setEstaActivo("S");
            TypeCouponDto typeCouponNew=typeCouponMapper.entityTo(typeCouponRepository.save(typeCouponEntity));
            log.info("SUCCESS CREATE TYPE COUPON WITH ID: "+typeCouponNew.getIdTypeCoupon());
            return typeCouponNew;
        }catch (MapperException ex){
            log.error("ERROR MAPPING ENTITY FOR TYPE COUPON: "+typeCoupon.getDescription()+" "+ex.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR TYPE COUPON: " + typeCoupon.getDescription(), ex);
        }catch (Exception e) {
            throw new RuntimeException(e);
        }

    }
}
