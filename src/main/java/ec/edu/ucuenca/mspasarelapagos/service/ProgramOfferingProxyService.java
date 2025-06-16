package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;

import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.ContinuingEducationCourse;

/**
 * Class service to Type coupon
 * 
 * @author jonnathan.valdez
 * @version 1.0
 */
public interface ProgramOfferingProxyService {
    /**
     * Method to create a type coupon
     * 
     * @param typeCoupon the data transfer object containing the information to
     *                   create a type coupon
     * @return TypeCouponDto the created type coupon
     */
    public List<ContinuingEducationCourse> activeCRN(String term, String crn);

}
