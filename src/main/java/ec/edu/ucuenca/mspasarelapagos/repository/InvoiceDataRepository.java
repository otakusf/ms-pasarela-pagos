package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.InvoiceDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InvoiceDataRepository extends JpaRepository<InvoiceDataEntity,Long> {
    InvoiceDataEntity findByIdInvoiceData(Long idInvoiceData);

    @Query(value = "SELECT * FROM invoice_data WHERE payment_id= :idPayment", nativeQuery = true)
    InvoiceDataEntity findByIdPayment(@Param("idPayment") Long idPayment);
}
