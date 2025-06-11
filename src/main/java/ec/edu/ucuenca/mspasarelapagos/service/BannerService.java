package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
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

    // public String getCurrentCountinuingEducationTerm();

}
