// package ec.edu.ucuenca.mspasarelapagos.repository;
//
// import
// ec.edu.ucuenca.mspasarelapagos.model.entity.AutomaticDiscountConfigEntity;
//
// import java.util.List;
//
// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Query;
//
// /**
// * Class repository of type coupon
// *
// * @author mayra.llanos
// * @version 1.0
// */
// public interface AutomaticDiscountConfigRepository extends
// JpaRepository<AutomaticDiscountConfigEntity, Long> {
//
// @Query(value = "select * from automatic_discount_config adc WHERE
// adc.esta_activo = 'S' AND adc.id_config = :configId", nativeQuery = true)
// AutomaticDiscountConfigEntity findByConfigID(Long configId);
//
// @Query(value = "select * from automatic_discount_config adc WHERE
// adc.esta_activo = 'S' AND adc.id_product_virtual_key= :idProductKey",
// nativeQuery = true)
// List<AutomaticDiscountConfigEntity> findByIdProductKey(Long idProductKey);
//
// }
