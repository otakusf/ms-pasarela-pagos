package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataDto;

public interface InvoiceDataService {
    public InvoiceDataDto createInvoiceData(InvoiceDataCreateDto invoiceDataDto);

    public InvoiceDataDto updateInvoiceData(InvoiceDataCreateDto invoiceDataDto);

    public InvoiceDataDto findByIdInvoiceData(Long idPayment);
}
