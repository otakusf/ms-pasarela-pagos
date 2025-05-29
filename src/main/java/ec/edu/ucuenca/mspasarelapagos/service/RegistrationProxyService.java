package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.StudentRegistrationDTO;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface RegistrationProxyService {
    /**
     * Method to create a type coupon
     * 
     * @param typeCoupon the data transfer object containing the information to
     *                   create a type coupon
     * @return TypeCouponDto the created type coupon
     */
    public StudentRegistrationDTO getStudentRegistration(String identification);

    public Boolean refreshRecordsCache();

}
