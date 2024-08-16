package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.CouponMapper;
import ec.edu.ucuenca.mspasarelapagos.model.domain.Coupon;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.CouponService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;

import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CouponServiceImpl implements CouponService {

    private final CouponRepository couponRepository;
    private final CouponMapper couponMapper;

    @Override
    public Coupon createCoupon(Coupon coupon) {
        try {
            CouponEntity couponEntity=couponMapper.toEntity(coupon);
            DatosSession datosSession=new DatosSession();
            couponEntity.setCode(generateCodeCoupon());
            couponEntity.setFechaCreacion(new Date());
            couponEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
            couponEntity.setEstaActivo("S");
            Coupon couponNew= couponMapper.entityTo(couponRepository.save(couponEntity));
            log.info("SUCCESS CREATE COUPON WITH ID: "+couponNew.getIdCoupon());
            return couponNew;
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Coupon findCoupon(Long idCoupon) {
        return couponMapper.entityTo(couponRepository.findByIdCoupon(idCoupon));
    }

    @Override
    public Coupon updateCoupon(Coupon coupon) {
        try {
            DatosSession datosSession=new DatosSession();
            CouponEntity couponEntity=couponRepository.findByIdCoupon(Long.valueOf(coupon.getIdCoupon()));
            couponEntity.setCode(coupon.getCode());
            couponEntity.setType(coupon.getType());
            couponEntity.setDiscountPercentage(coupon.getDiscountPercentage());
            couponEntity.setPersonLimit(coupon.getPersonLimit());
            couponEntity.setDescription(coupon.getDescription());
            couponEntity.setValidFrom(coupon.getValidFrom());
            couponEntity.setValidTo(coupon.getValidTo());
            couponEntity.setStatus(coupon.getStatus());
            couponEntity.setFechaCreacion(couponEntity.getFechaCreacion());
            couponEntity.setUsuarioCreacion(couponEntity.getUsuarioCreacion());
            couponEntity.setFechaActualizacion(new Date());
            couponEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            return couponMapper.entityTo(couponRepository.save(couponEntity));
        }catch (UCuencaException e){
            throw new RuntimeException(e);
        }
    }

    @Override
    public Coupon deleteCoupon(Long idCoupon) {
        try {
            DatosSession datosSession = new DatosSession();
            CouponEntity couponEntity = couponRepository.findByIdCoupon(idCoupon);
            couponEntity.setFechaCreacion(couponEntity.getFechaCreacion());
            couponEntity.setUsuarioCreacion(couponEntity.getUsuarioCreacion());
            couponEntity.setFechaActualizacion(new Date());
            couponEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            couponEntity.setEstaActivo("N");
            return couponMapper.entityTo(couponRepository.save(couponEntity));
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
    }

    public String generateCodeCoupon(){
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }
}
