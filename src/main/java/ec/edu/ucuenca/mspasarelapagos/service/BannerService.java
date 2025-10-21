package ec.edu.ucuenca.mspasarelapagos.service;

import java.time.LocalDate;
import java.time.LocalDate;
import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentProjection;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.EnrollmentStatusProjection;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ECBannerResDto;
import ec.edu.ucuenca.util.exception.UCuencaException;

/**
 * Class service to BankAccount
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface BannerService {

        public ECBannerResDto continuingEducationEnrollment(Long paymentOrderId, BannerRecordsEntity record)
                        throws UCuencaException;

        public ECBannerResDto retryEducationEnrollment(Long paymentOrderId)
                        throws UCuencaException;

        public void backgroundRetryEducationEnrollment(List<Long> payments);

        public void processSinglePaymentRetry(Long paymentId);

        public List<EnrollmentProjection> fetchEnrollmentSummary(List<String> filterIds, LocalDate initEnrolDate,
                        LocalDate endEnrolDate)
                        throws UCuencaException;

        public List<EnrollmentStatusProjection> fetchEnrollmentStatus(List<Long> filterIds);

        // public String getCurrentCountinuingEducationTerm();

}
