package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.AbstractQueuedLongSynchronizer.ConditionObject;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigCreateDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.CreateVirtualKeyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.AutomaticDiscountConfigEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.ProductVirtualKeyTypeEnum;
import ec.edu.ucuenca.mspasarelapagos.repository.AutomaticDiscountConfigRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.AutomaticDiscountConfigService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import javassist.compiler.ast.CondExpr;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AutomaticDiscountConfigServiceImpl implements AutomaticDiscountConfigService {

    private final CouponRepository couponRepository;
    private final CouponCourseRepository couponCourseRepository;

    private final ProductVirtualKeyService virtualKeyService;
    private final AutomaticDiscountConfigRepository automaticDiscountRepository;

    @Override
    public AutomaticDiscountConfigEntity createConfig(Long couponId, Long originId,
            AutoDiscountConfigCreateDTO config) {

        CouponEntity coupon = couponRepository.findByIdCoupon(couponId);

        if (coupon == null) {
            log.error("ERROR: Coupon not found");
            throw new PasarelaPagosException("ERROR: Coupon not found", HttpStatus.BAD_REQUEST);
        }

        Map<String, Object> keyBody = config.getProductBody();

        ProductVirtualKeyEntity virtualKey = virtualKeyService.getVirtualKey(originId, keyBody);

        System.out.println("Maybe virtual");
        System.out.println(virtualKey);

        if (virtualKey == null) {
            System.out.println("Creating virtual key");
            // I may regret this but im in a hurry, lets keep just the "NOVA_COURSE" hard
            // coded for now
            CreateVirtualKeyDTO createDTO = CreateVirtualKeyDTO.builder().keyBody(keyBody)
                    .originId(originId).keyType(ProductVirtualKeyTypeEnum.NOVA_COURSE.toString()).build();

            virtualKey = virtualKeyService.createVirtualKey(createDTO);
        }

        AutomaticDiscountConfigEntity configEntity = AutomaticDiscountConfigEntity.builder()
                .productVirtualKey(virtualKey).coupon(coupon).build();

        DatosSession session = new DatosSession();

        configEntity.setEstaActivo("S");
        configEntity.setFechaCreacion(new Date());
        try {
            configEntity.setUsuarioCreacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            configEntity.setUsuarioCreacion("usuarioSinAuditoria");
        }

        return automaticDiscountRepository.save(configEntity);
    }

    @Override
    public AutomaticDiscountConfigEntity deleteConfig(Long configId) {

        AutomaticDiscountConfigEntity configEntity = automaticDiscountRepository.findByConfigID(configId);

        if (configEntity == null) {
            log.error("ERROR: Config not found ID: " + configId);
            throw new PasarelaPagosException("ERROR: Coupon not found", HttpStatus.BAD_REQUEST);
        }

        configEntity.setEstaActivo("N");
        configEntity.setFechaActualizacion(new Date());
        try {
            DatosSession session = new DatosSession();
            configEntity.setUsuarioCreacion(session.recuperaUsuario());
        } catch (UCuencaException e) {
            configEntity.setUsuarioCreacion("usuarioSinAuditoria");
        }

        return automaticDiscountRepository.save(configEntity);
    }

    @Override
    public List<AutoDiscountConfigDTO> getAutoConfigCoupons(Long originId, Map<String, Object> keyBody) {

        ProductVirtualKeyEntity virtualKey = virtualKeyService.getVirtualKey(originId, keyBody);

        if (virtualKey == null)
            return List.of();

        // List<AutomaticDiscountConfigEntity> configEntities =
        // automaticDiscountRepository
        // .findByIdProductKey(virtualKey.getIdProductKey());
        List<CouponCourseEntity> configEntities = couponCourseRepository
                .listAutoCouponCourseByProductIdAndCouponId(virtualKey.getIdProductKey());

        return configEntities.stream().map(this::toCouponCode).toList();
    }

    private AutoDiscountConfigDTO toCouponCode(CouponCourseEntity configEntity) {

        return AutoDiscountConfigDTO.builder()
                .couponCode(configEntity.getCoupon().getCode()).build();

    }

}
