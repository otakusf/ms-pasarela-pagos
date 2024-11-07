package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PlataformPayDto;
/**
 * Class service to PLataformPay
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface PlataformPayService {
    /**
     * Method to create a new PlataformPay
     * @param plataformPay the data transfer object containing the information to create a PlataformPay
     * @return PlataformPayDto the created PlataformPay
     */
    public PlataformPayDto createPlataformPay(PlataformPayDto plataformPay);
}
