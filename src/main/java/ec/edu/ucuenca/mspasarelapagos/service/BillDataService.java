package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;

/**
 * Class service to BillData
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface BillDataService {
    /**
     * Method to create BillData
     * 
     * @param billDataDto the data transfer object containing the information to
     *                    create BillData
     * @return BillDataDto the created BillData
     */
    public BillDataDto createBillData(BillDataCreateDto billDataDto);

    /**
     * Method to update BillData
     * 
     * @param billDataDto the data transfer object containing the updated
     *                    information for BillData
     * @return BillDataDto the updated BillData
     */
    public BillDataDto updateBillData(BillDataCreateDto billDataDto);

    /**
     * Method to find BillData by ID
     * 
     * @param idPaymentOrder the ID of the BillData to find
     * @return BillDataDto the found BillData
     */
    public BillDataDto findByIdPaymentOrder(Long idPaymentOrder);
}
