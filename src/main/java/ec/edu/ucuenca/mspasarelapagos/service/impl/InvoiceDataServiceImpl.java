package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.InvoiceDataMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.InvoiceDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.InvoiceDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.InvoiceDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.InvoiceDataService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InvoiceDataServiceImpl implements InvoiceDataService {
    private final InvoiceDataRepository invoiceDataRepository;
    private final InvoiceDataMapper invoiceDataMapper;
    private final PaymentRepository paymentRepository;

    @Override
    public InvoiceDataDto createInvoiceData(InvoiceDataCreateDto invoiceDataDto) {
        PaymentEntity paymentEntity=paymentRepository.findByIdPayment(invoiceDataDto.getPaymentId());
        if (paymentEntity==null){
            log.error("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: "+invoiceDataDto.getPaymentId());
            throw new PasarelaPagosException("ERROR, PAYMENT DON'T EXIST WITH THIS PAYMENT: "+invoiceDataDto.getPaymentId(), HttpStatus.NOT_FOUND);
        }else {
                try {
                    InvoiceDataDto invoiceDataDtoNew = invoiceDataMapper.entityTo(invoiceDataRepository.save(setNewInvoiceData(invoiceDataDto, paymentEntity)));
                    return invoiceDataDtoNew;
                } catch (MapperException e) {
                    log.error("ERROR MAPPING ENTITY FOR INVOICE DATA WITH THIS PAYMENT: "+invoiceDataDto.getPaymentId());
                    throw new MapperException("ERROR MAPPING ENTITY FOR INVOICE DATA  WITH THIS PAYMENT:"+invoiceDataDto.getPaymentId() , e);
                }
        }
    }

    @Override
    public InvoiceDataDto updateInvoiceData(InvoiceDataCreateDto invoiceDataDtoUpdate){
        PaymentEntity paymentEntity=paymentRepository.findByIdPayment(invoiceDataDtoUpdate.getPaymentId());
        InvoiceDataEntity invoiceDataEntity=invoiceDataRepository.findByIdPayment(invoiceDataDtoUpdate.getPaymentId());
        if (paymentEntity==null){
            log.error("ERROR CREATING INVOICE DATA  WITH THIS PAYMENT: "+invoiceDataDtoUpdate.getPaymentId());
            throw new PasarelaPagosException("ERROR CREATING INVOICE DATA  WITH THIS PAYMENT: "+invoiceDataDtoUpdate.getPaymentId(),HttpStatus.NOT_FOUND);
        }else {
            setInvoiceUpdate(invoiceDataEntity, paymentEntity, invoiceDataDtoUpdate);
            try {
                InvoiceDataDto invoiceDataDtoNew = invoiceDataMapper.entityTo(invoiceDataRepository.save(invoiceDataEntity));
                return invoiceDataDtoNew;
            } catch (MapperException e) {
                log.error("ERROR MAPPING ENTITY FOR INVOICE DATA  WITH THIS PAYMENT: "+invoiceDataDtoUpdate.getPaymentId());
                throw new MapperException("ERROR MAPPING ENTITY FOR INVOICE DATA  WITH THIS PAYMENT:"+invoiceDataDtoUpdate.getPaymentId(), e);
            }
        }
    }

    @Override
    public InvoiceDataDto findByIdInvoiceData(Long idPayment){
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            if (paymentEntity==null){
                log.error("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: "+idPayment);
                throw new PasarelaPagosException("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: "+idPayment,HttpStatus.NOT_FOUND);
            }else {
                InvoiceDataEntity invoiceDataEntity=invoiceDataRepository.findByIdPayment(idPayment);
                if (invoiceDataEntity==null){
                    log.error("ERROR, INVOICE DATA DOESN'T EXIST WITH THIS PAYMENT: " + idPayment);
                    throw new PasarelaPagosException("ERROR, INVOICE DATA DOESN'T EXIST WITH THIS PAYMENT: "+idPayment,HttpStatus.NOT_FOUND);
                }else {
                    try {
                        InvoiceDataDto invoiceDataDto = invoiceDataMapper.entityTo(invoiceDataEntity);
                        return invoiceDataDto;
                    } catch (MapperException e) {
                        log.error("ERROR MAPPING ENTITY FOR INVOICE DATA  WITH THIS PAYMENT: "+idPayment);
                        throw new MapperException("ERROR MAPPING ENTITY FOR INVOICE DATA  WITH THIS PAYMENT:"+idPayment, e);
                    }
                }
            }
    }


    public InvoiceDataEntity setNewInvoiceData(InvoiceDataCreateDto invoiceDataDto, PaymentEntity paymentEntity) {
        DatosSession datosSession=new DatosSession();
        InvoiceDataEntity invoiceDataEntityNew = invoiceDataMapper.toEntity(invoiceDataDto);
        invoiceDataEntityNew.setFechaCreacion(new Date());
        invoiceDataEntityNew.setEstaActivo("S");
        try {
            invoiceDataEntityNew.setUsuarioCreacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        invoiceDataEntityNew.setFechaCreacion(new Date());
        invoiceDataEntityNew.setPaymentEntity(paymentEntity);
        return invoiceDataEntityNew;
    }


    public InvoiceDataEntity setInvoiceUpdate(InvoiceDataEntity invoiceDataEntity, PaymentEntity paymentEntity, InvoiceDataCreateDto invoiceDataDtoUpdate){
        DatosSession datosSession=new DatosSession();
        invoiceDataEntity.setIdentificationTypeId(invoiceDataDtoUpdate.getIdentificationTypeId());
        invoiceDataEntity.setIdentifierDocument(invoiceDataDtoUpdate.getIdentifierDocument());
        invoiceDataEntity.setFirstName(invoiceDataDtoUpdate.getFirstName());
        invoiceDataEntity.setSecondName(invoiceDataDtoUpdate.getSecondName());
        invoiceDataEntity.setLastName(invoiceDataDtoUpdate.getLastName());
        invoiceDataEntity.setAddress(invoiceDataDtoUpdate.getAddress());
        invoiceDataEntity.setPhoneNumber(invoiceDataDtoUpdate.getPhoneNumber());
        invoiceDataEntity.setEmail(invoiceDataDtoUpdate.getEmail());
        invoiceDataEntity.setPaymentEntity(paymentEntity);
        invoiceDataEntity.setFechaActualizacion(new Date());
        try {
            invoiceDataEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        return invoiceDataEntity;
    }
}
