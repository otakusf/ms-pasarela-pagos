package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.BillDataMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.BillDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BillDataService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * Class service implement for bill data
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BillDataServiceImpl implements BillDataService {
    private final BillDataRepository billDataRepository;
    private final BillDataMapper billDataMapper;
    private final PaymentRepository paymentRepository;

    /**
     * Method that creates new Bill Data by payment
     * @param billDataDto
     * @return bill data
     */
    @Override
    public BillDataDto createBillData(BillDataCreateDto billDataDto) {
        PaymentEntity paymentEntity=paymentRepository.findByIdPayment(billDataDto.getPaymentId());
        if (paymentEntity==null){
            log.error("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: "+billDataDto.getPaymentId());
            throw new PasarelaPagosException("ERROR, PAYMENT DON'T EXIST WITH THIS PAYMENT: "+billDataDto.getPaymentId(), HttpStatus.NOT_FOUND);
        }else {
                try {
                    BillDataDto billDataDtoNew = billDataMapper.entityTo(billDataRepository.save(setNewBillData(billDataDto, paymentEntity)));
                    return billDataDtoNew;
                } catch (MapperException e) {
                    log.error("ERROR MAPPING ENTITY FOR BILL DATA WITH THIS PAYMENT: "+billDataDto.getPaymentId());
                    throw new MapperException("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT:"+billDataDto.getPaymentId() , e);
                }
        }
    }

    /**
     * Method that update Bill Data by payment
     * @param billDataDtoUpdate
     * @return bill data
     */
    @Override
    public BillDataDto updateBillData(BillDataCreateDto billDataDtoUpdate){
        PaymentEntity paymentEntity=paymentRepository.findByIdPayment(billDataDtoUpdate.getPaymentId());
        BillDataEntity billDataEntity=billDataRepository.findByIdPayment(billDataDtoUpdate.getPaymentId());
        if (paymentEntity==null){
            log.error("ERROR CREATING BILL DATA  WITH THIS PAYMENT: "+billDataDtoUpdate.getPaymentId());
            throw new PasarelaPagosException("ERROR CREATING BILL DATA  WITH THIS PAYMENT: "+billDataDtoUpdate.getPaymentId(),HttpStatus.NOT_FOUND);
        }else {
            setBillUpdate(billDataEntity, paymentEntity, billDataDtoUpdate);
            try {
                BillDataDto billDataDtoNew = billDataMapper.entityTo(billDataRepository.save(billDataEntity));
                return billDataDtoNew;
            } catch (MapperException e) {
                log.error("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT: "+billDataDtoUpdate.getPaymentId());
                throw new MapperException("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT:"+billDataDtoUpdate.getPaymentId(), e);
            }
        }
    }

    /**
     * Method that find Bill Data by id payment
     * @param idPayment
     * @return
     */
    @Override
    public BillDataDto findByIdBillData(Long idPayment){
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            if (paymentEntity==null){
                log.error("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: "+idPayment);
                throw new PasarelaPagosException("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: "+idPayment,HttpStatus.NOT_FOUND);
            }else {
                BillDataEntity billDataEntity=billDataRepository.findByIdPayment(idPayment);
                if (billDataEntity==null){
                    log.error("ERROR, BILL DATA DOESN'T EXIST WITH THIS PAYMENT: " + idPayment);
                    throw new PasarelaPagosException("ERROR, BILL DATA DOESN'T EXIST WITH THIS PAYMENT: "+idPayment,HttpStatus.NOT_FOUND);
                }else {
                    try {
                        BillDataDto billDataDto = billDataMapper.entityTo(billDataEntity);
                        return billDataDto;
                    } catch (MapperException e) {
                        log.error("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT: "+idPayment);
                        throw new MapperException("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT:"+idPayment, e);
                    }
                }
            }
    }

    /**
     * Method that set new Bill Data
     * @param billDataDto
     * @param paymentEntity
     * @return bill data entity
     */
    public BillDataEntity setNewBillData(BillDataCreateDto billDataDto, PaymentEntity paymentEntity) {
        DatosSession datosSession=new DatosSession();
        BillDataEntity billDataEntityNew = billDataMapper.toEntity(billDataDto);
        billDataEntityNew.setFechaCreacion(new Date());
        billDataEntityNew.setEstaActivo("S");
        try {
            billDataEntityNew.setUsuarioCreacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        billDataEntityNew.setFechaCreacion(new Date());
        billDataEntityNew.setPaymentEntity(paymentEntity);
        return billDataEntityNew;
    }

    /**
     * Method that set Bill Data for update by payment
     * @param billDataEntity
     * @param paymentEntity
     * @param billDataDtoUpdate
     * @return bill data entity
     */
    public BillDataEntity setBillUpdate(BillDataEntity billDataEntity, PaymentEntity paymentEntity, BillDataCreateDto billDataDtoUpdate){
        DatosSession datosSession=new DatosSession();
        billDataEntity.setIdentificationTypeId(billDataDtoUpdate.getIdentificationTypeId());
        billDataEntity.setIdentifierDocument(billDataDtoUpdate.getIdentifierDocument());
        billDataEntity.setFirstName(billDataDtoUpdate.getFirstName());
        billDataEntity.setSecondName(billDataDtoUpdate.getSecondName());
        billDataEntity.setLastName(billDataDtoUpdate.getLastName());
        billDataEntity.setAddress(billDataDtoUpdate.getAddress());
        billDataEntity.setPhoneNumber(billDataDtoUpdate.getPhoneNumber());
        billDataEntity.setEmail(billDataDtoUpdate.getEmail());
        billDataEntity.setPaymentEntity(paymentEntity);
        billDataEntity.setFechaActualizacion(new Date());
        try {
            billDataEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        return billDataEntity;
    }
}
