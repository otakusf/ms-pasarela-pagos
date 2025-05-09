package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BannerResDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.util.exception.UCuencaException;

/**
 * Class service to BankAccount
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface BannerService {

    public BannerResDto continuingEducationEnrollment(Long paymentOrderId, BannerRecordsEntity record)
            throws UCuencaException;

    public BannerResDto retryEducationEnrollment(Long paymentOrderId)
            throws UCuencaException;

    // public String getCurrentCountinuingEducationTerm();

}
