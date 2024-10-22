package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BillDataRepository extends JpaRepository<BillDataEntity,Long> {

    @Query(value = "SELECT * FROM bill_data WHERE payment_id= :idPayment", nativeQuery = true)
    BillDataEntity findByIdPayment(@Param("idPayment") Long idPayment);
}
