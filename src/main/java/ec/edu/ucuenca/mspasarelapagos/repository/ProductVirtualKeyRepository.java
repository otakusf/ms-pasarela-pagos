package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ProductVirtualKeyEntity;

import java.util.Map;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Class repository of type coupon
 * 
 * @author david.penafiel
 * @version 1.0
 */
public interface ProductVirtualKeyRepository extends JpaRepository<ProductVirtualKeyEntity, Long> {

    @Query("FROM ProductVirtualKeyEntity pvk WHERE pvk.estaActivo = 'S' AND pvk.idProductKey= :idProductKey")
    Optional<ProductVirtualKeyEntity> findByIdProductKey(Long idProductKey);

    @Query(nativeQuery = true, value = "select * from product_virtual_key pvk where pvk.esta_activo = 'S' and pvk.id_origin = :originId and pvk.key_body = cast(:keyBody as jsonb)")
    ProductVirtualKeyEntity findByFootPrint(Long originId, String keyBody);

    @Query(nativeQuery = true, value = "select * from product_virtual_key pvk where pvk.esta_activo = 'S' and pvk.key_body = cast(:keyBody as jsonb)")
    ProductVirtualKeyEntity findByFootPrint(String keyBody);

}
