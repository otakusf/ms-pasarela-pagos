package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.BillDataMapper;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.BillDataDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BillDataEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.BillIssuer;
import ec.edu.ucuenca.mspasarelapagos.repository.BannerRecordRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.BillDataRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentOrderRepository;
import ec.edu.ucuenca.mspasarelapagos.service.BillDataService;
import ec.edu.ucuenca.util.exception.UCuencaException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.hibernate.boot.jaxb.Origin;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * Class service implement for bill data
 * 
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
    private final PaymentOrderRepository paymentOrderRepository;

    /**
     * Method that creates new Bill Data by payment
     * 
     * @param billDataDto
     * @return bill data
     */
    @Override
    public BillDataDto createBillData(BillDataCreateDto billDataDto) {
        Optional<PaymentOrderEntity> paymentOrderEntity = paymentOrderRepository
                .findById(billDataDto.getPaymentOrderId());
        if (paymentOrderEntity.isEmpty()) {
            log.error("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: " + billDataDto.getPaymentOrderId());
            throw new PasarelaPagosException(
                    "ERROR, PAYMENT DON'T EXIST WITH THIS PAYMENT: " + billDataDto.getPaymentOrderId(),
                    HttpStatus.NOT_FOUND);
        } else {
            try {
                return billDataMapper
                        .entityTo(billDataRepository.save(setNewBillData(billDataDto, paymentOrderEntity.get())));
            } catch (MapperException e) {
                log.error("ERROR MAPPING ENTITY FOR BILL DATA WITH THIS PAYMENT: {}", billDataDto.getPaymentOrderId());
                throw new MapperException(
                        "ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT:" + billDataDto.getPaymentOrderId(), e);
            }
        }
    }

    /**
     * Method that update Bill Data by payment
     * 
     * @param billDataDtoUpdate
     * @return bill data
     */
    @Override
    public BillDataDto updateBillData(BillDataCreateDto billDataDtoUpdate) {
        Optional<PaymentOrderEntity> paymentOrderEntity = paymentOrderRepository
                .findById(billDataDtoUpdate.getPaymentOrderId());
        BillDataEntity billDataEntity = billDataRepository.findByIdPaymentOrder(billDataDtoUpdate.getPaymentOrderId());
        if (paymentOrderEntity.isEmpty()) {
            log.error("ERROR CREATING BILL DATA  WITH THIS PAYMENT: {}", billDataDtoUpdate.getPaymentOrderId());
            throw new PasarelaPagosException(
                    "ERROR CREATING BILL DATA  WITH THIS PAYMENT: " + billDataDtoUpdate.getPaymentOrderId(),
                    HttpStatus.NOT_FOUND);
        } else {
            setBillUpdate(billDataEntity, paymentOrderEntity.get(), billDataDtoUpdate);
            try {
                return billDataMapper.entityTo(billDataRepository.save(billDataEntity));
            } catch (MapperException e) {
                log.error("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT: "
                        + billDataDtoUpdate.getPaymentOrderId());
                throw new MapperException("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT:"
                        + billDataDtoUpdate.getPaymentOrderId(), e);
            }
        }
    }

    /**
     * Method that find Bill Data by id payment
     * 
     * @param idPaymentOrder
     * @return billDataEntity
     */
    @Override
    public BillDataDto findByIdPaymentOrder(Long idPaymentOrder) {
        Optional<PaymentOrderEntity> paymentEntity = paymentOrderRepository.findById(idPaymentOrder);
        if (paymentEntity.isEmpty()) {
            log.error("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: " + idPaymentOrder);
            throw new PasarelaPagosException("ERROR PAYMENT DON'T EXIST WITH THIS PAYMENT: " + idPaymentOrder,
                    HttpStatus.NOT_FOUND);
        } else {
            BillDataEntity billDataEntity = billDataRepository.findByIdPaymentOrder(idPaymentOrder);
            if (billDataEntity == null) {
                log.error("ERROR, BILL DATA DOESN'T EXIST WITH THIS PAYMENT: " + idPaymentOrder);
                throw new PasarelaPagosException("ERROR, BILL DATA DOESN'T EXIST WITH THIS PAYMENT: " + idPaymentOrder,
                        HttpStatus.NOT_FOUND);
            } else {
                try {
                    return billDataMapper.entityTo(billDataEntity);
                } catch (MapperException e) {
                    log.error("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT: " + idPaymentOrder);
                    throw new MapperException("ERROR MAPPING ENTITY FOR BILL DATA  WITH THIS PAYMENT:" + idPaymentOrder,
                            e);
                }
            }
        }
    }

    /**
     * Method that set new Bill Data
     * 
     * @param billDataDto
     * @param paymentOrderEntity
     * @return bill data entity
     */
    public BillDataEntity setNewBillData(BillDataCreateDto billDataDto, PaymentOrderEntity paymentOrderEntity) {
        DatosSession datosSession = new DatosSession();
        BillDataEntity billDataEntityNew = billDataMapper.toEntity(billDataDto);
        billDataEntityNew.setIssuer(BillIssuer.PAYMENT_GATEWAY);
        List<PaymentEntity> payments = paymentOrderEntity.getPayments();
        // Origin ID = 1 means continuing education.... I expect it to not change
        if (payments.size() == 1 && payments.get(0).getOrigin().getIdOrigin() == 1)
            // For when continuing education banner handles billing
            billDataEntityNew.setIssuer(BillIssuer.BANNER);

        billDataEntityNew.setFechaCreacion(new Date());
        billDataEntityNew.setEstaActivo("S");
        try {
            billDataEntityNew.setUsuarioCreacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
        billDataEntityNew.setFechaCreacion(new Date());
        billDataEntityNew.setPaymentOrder(paymentOrderEntity);
        return billDataEntityNew;
    }

    /**
     * Method that set Bill Data for update by payment
     *
     * @param billDataEntity
     * @param paymentOrderEntity
     * @param billDataDtoUpdate
     */
    public void setBillUpdate(BillDataEntity billDataEntity, PaymentOrderEntity paymentOrderEntity,
            BillDataCreateDto billDataDtoUpdate) {
        DatosSession datosSession = new DatosSession();
        billDataEntity.setIdentificationTypeId(billDataDtoUpdate.getIdentificationTypeId());
        billDataEntity.setIdentifierDocument(billDataDtoUpdate.getIdentifierDocument());
        billDataEntity.setFirstName(billDataDtoUpdate.getFirstName());
        billDataEntity.setSecondName(billDataDtoUpdate.getSecondName());
        billDataEntity.setLastName(billDataDtoUpdate.getLastName());
        billDataEntity.setAddress(billDataDtoUpdate.getAddress());
        billDataEntity.setPhoneNumber(billDataDtoUpdate.getPhoneNumber());
        billDataEntity.setEmail(billDataDtoUpdate.getEmail());
        billDataEntity.setPaymentOrder(paymentOrderEntity);
        billDataEntity.setFechaActualizacion(new Date());
        try {
            billDataEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
        } catch (UCuencaException e) {
            throw new RuntimeException(e);
        }
    }
}
