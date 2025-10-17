package ec.edu.ucuenca.mspasarelapagos.repository;

import ec.edu.ucuenca.mspasarelapagos.model.entity.ConfigurationBannerPaymentOrdersEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConfigurationBannerPaymentOrdersRepository
        extends JpaRepository<ConfigurationBannerPaymentOrdersEntity, Long> {

    List<ConfigurationBannerPaymentOrdersEntity> findByTermCode(String termCode);

    List<ConfigurationBannerPaymentOrdersEntity> findByOrderTypeCode(String orderTypeCode);

    List<ConfigurationBannerPaymentOrdersEntity> findByProgramCode(String programCode);

    @Query("""
            SELECT c
            FROM ConfigurationBannerPaymentOrdersEntity c
            WHERE c.termCode = :termCode
            AND c.maximumDatePayment = (
                SELECT MAX(c2.maximumDatePayment)
                FROM ConfigurationBannerPaymentOrdersEntity c2
                WHERE c2.termCode = :termCode
            )
            """)
    List<ConfigurationBannerPaymentOrdersEntity> findRecordsWithMaxDatePaymentByTermCode(
            @Param("termCode") String termCode);
}
