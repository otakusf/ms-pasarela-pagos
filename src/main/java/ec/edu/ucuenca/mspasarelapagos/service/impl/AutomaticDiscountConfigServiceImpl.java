package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.ProductVirtualKeyMapper;
import ec.edu.ucuenca.mspasarelapagos.model.dto.AutoDiscountConfigDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponRepository;
import ec.edu.ucuenca.mspasarelapagos.service.AutomaticDiscountConfigService;
import ec.edu.ucuenca.mspasarelapagos.service.ProductVirtualKeyService;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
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

    private final CouponCourseRepository couponCourseRepository;

    private final ProductVirtualKeyService virtualKeyService;
    private final ProductVirtualKeyMapper virtualKeyMapper;

    @Override
    public List<AutoDiscountConfigDTO> getAutoConfigCoupons(Long originId, ProductVirtualKeyBodyDTO keyBodyDTO) {

        ProductVirtualKeyBody keyBody = virtualKeyMapper.toKeyBody(keyBodyDTO);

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
