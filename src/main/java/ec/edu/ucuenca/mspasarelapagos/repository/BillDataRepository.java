package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
/**
 * Class repository of BillData
 * @author mayra.llanos
 * @version 1.0
 */
public interface BillDataRepository extends JpaRepository<BillDataEntity,Long> {

    /**
     * method for find bill data by id payment
     * @param idPaymentOrder
     * @return BillDataEntity
     */
    @Query(value = "SELECT * FROM bill_data WHERE id_payment_order= :idPaymentOrder and esta_activo='S'", nativeQuery = true)
    BillDataEntity findByIdPaymentOrder(@Param("idPaymentOrder") Long idPaymentOrder);
}
