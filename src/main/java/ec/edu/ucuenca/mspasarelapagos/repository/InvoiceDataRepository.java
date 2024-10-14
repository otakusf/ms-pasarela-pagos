package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.InvoiceDataEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceDataRepository extends JpaRepository<InvoiceDataEntity,Long> {
    InvoiceDataEntity findByIdInvoiceData(Long idInvoiceData);
}
