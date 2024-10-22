package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;

public interface BillDataService {
    public BillDataDto createBillData(BillDataCreateDto billDataDto);

    public BillDataDto updateBillData(BillDataCreateDto billDataDto);

    public BillDataDto findByIdBillData(Long idPayment);
}
