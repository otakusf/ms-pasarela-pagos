package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.InvoiceDataMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.InvoiceDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.InvoiceDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.InvoiceDataService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;

@RequiredArgsConstructor
@Service
@Slf4j
@Transactional
public class InvoiceDataServiceImpl implements InvoiceDataService {
    private final InvoiceDataRepository invoiceDataRepository;

    private final InvoiceDataMapper invoiceDataMapper;

    private final PaymentRepository paymentRepository;

    public InvoiceDataDto createInvoiceData(InvoiceDataDto invoiceDataDto) {
        try {
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(invoiceDataDto.getIdPayment());
            if (paymentEntity==null){
                log.error("ERROR CREATING INVOICE DATA WITH THE CLIENT: "+invoiceDataDto.getFullClientName());
                throw new RuntimeException("ERROR CREATING INVOICE DATA WITH THE CLIENT: " + invoiceDataDto.getFullClientName());
            }else {
                DatosSession datosSession=new DatosSession();
                InvoiceDataEntity invoiceDataEntity = null;
                invoiceDataEntity.setFechaCreacion(new Date());
                invoiceDataEntity.setEstaActivo("S");
                invoiceDataEntity.setUsuarioCreacion(datosSession.recuperaUsuario());
                invoiceDataEntity.setFechaCreacion(new Date());
                invoiceDataEntity.setPaymentEntity(paymentEntity);
                try {
                    InvoiceDataDto invoiceDataDtoNew = invoiceDataMapper.entityTo(invoiceDataRepository.save(invoiceDataEntity));
                    return invoiceDataDtoNew;
                } catch (MapperException e) {
                    log.error("ERROR MAPPING ENTITY FOR INVOICE DATA WITH THE CLIENT: "+invoiceDataDto.getFullClientName());
                    throw new MapperException("ERROR MAPPING ENTITY FOR INVOICE DATA: " + invoiceDataDto.getFullClientName(), e);
                }
            }
        }catch (Exception e){
            log.error("ERROR CREATING INVOICE DATA WITH THE CLIENT: "+invoiceDataDto.getFullClientName());
            throw new RuntimeException("ERROR CREATING INVOICE DATA WITH THE CLIENT: " + invoiceDataDto.getFullClientName());
        }
    }
}
