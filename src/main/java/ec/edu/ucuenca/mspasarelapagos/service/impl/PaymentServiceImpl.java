package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.ucperson.models.Person;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jvnet.hk2.annotations.Service;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;


@RequiredArgsConstructor
@Slf4j
@Service
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final PlataformPayRepository plataformPayRepository;
    private final OriginRepository originRepository;
    private final PaymentCouponRepository paymentCouponRepository;
    private final PaymentMapper paymentMapper;
    private final PersonCom personCom;
/*
    @Override
    public Payment createPendingPayment(String paymentJson) {
        try {
            DatosSession datosSession=new DatosSession();
            ObjectMapper objectMapper = new ObjectMapper();
            Map<String,Object> paymentMap = objectMapper.readValue(paymentJson, Map.class);
            PaymentStatusEntity paymentStatusEntity = paymentStatusRepository.findByStatusName("PENDIENTE");
            //validar si se va a buscar con el nombre de la plataforma o con el id
            PlataformPayEntity plataformPayEntity=plataformPayRepository.findByIdPlataformPay(Long.parseLong(paymentMap.get("plataform").toString()));
            //validar si se va a llamar con el nombre del origen o con el id directamente
            OriginEntity originEntity=originRepository.findByIdOrigin(Long.parseLong(paymentMap.get("origin").toString()));
            BigDecimal originalAmount=BigDecimal.valueOf((Double) paymentMap.get("originalAmount"));
            BigDecimal zero=BigDecimal.valueOf(0);
            LocalDateTime now = LocalDateTime.now();
            Payment paymentNew= null;
            String identification=paymentMap.get("personId").toString();
            NaturalPerson apiRes = personCom.searchIdentificationByPriority(identification, "noToken");
            identification = apiRes.getPerson().getPersonId().toString();
            int hourVigent= (int) paymentMap.get("hoursVigent");
            if (hourVigent>=0){
                try {
                    paymentNew = paymentMapper.entityTo(paymentRepository.save(setPaymentNew(identification, paymentStatusEntity, plataformPayEntity, originEntity, originalAmount, zero, originalAmount,now.plusHours(hourVigent), datosSession.recuperaUsuario() )));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                log.info("SUCCESS CREATE PAYMENT WITH ID : "+paymentNew.getIdPayment());
                return paymentNew;
            }else{
                //throw new PasarelaPagosException("PERSON DON'T FOUND",HttpStatus.INTERNAL_SERVER_ERROR);
                throw new PasarelaPagosException("HOUR VIGENT TO BE CREATED IS <=0 ",HttpStatus.BAD_REQUEST);
            }
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }catch (JsonMappingException e) {
            throw new RuntimeException(e);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }catch (PersonNotFound e) {
            throw new PasarelaPagosException("La persona con la identificación proporcionada no está registrada.", HttpStatus.NOT_FOUND);
        }
    }*/

    @Override
    public PaymentDto createPendingPayment(PaymentCreateDto paymentCreate) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentStatusEntity paymentStatusEntity = paymentStatusRepository.findByStatusName("PENDIENTE");
            //validar si se va a buscar con el nombre de la plataforma o con el id
            PlataformPayEntity plataformPayEntity=plataformPayRepository.findByIdPlataformPay(paymentCreate.getPlataformPayId());
            //validar si se va a llamar con el nombre del origen o con el id directamente
            OriginEntity originEntity=originRepository.findByIdOrigin(paymentCreate.getOriginId());
            BigDecimal originalAmount=paymentCreate.getOriginalAmount();
            BigDecimal zero=BigDecimal.valueOf(0);
            LocalDateTime now = LocalDateTime.now();
            PaymentDto paymentNew= null;
            String identification=paymentCreate.getIdentification();
            Person person=personCom.searchIdentificationByPriority(identification,"noToken");
            int hourVigent= paymentCreate.getHourVigent();
            if (hourVigent>=0){
                try {
                    //paymentNew = paymentMapper.entityTo(paymentRepository.save(setPaymentNew(identification, apiRes.getPerson().getPersonId(),paymentStatusEntity, plataformPayEntity, originEntity, originalAmount, zero, originalAmount,now.plusHours(hourVigent), datosSession.recuperaUsuario() )));
                    Long personId= person.getPersonId();
                    paymentNew = paymentMapper.entityTo(paymentRepository.save(setPaymentNew(identification, personId,paymentStatusEntity, plataformPayEntity, originEntity, originalAmount, zero, originalAmount,now.plusHours(hourVigent), datosSession.recuperaUsuario() )));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                log.info("SUCCESS CREATE PAYMENT WITH ID : "+paymentNew.getIdPayment());
                return paymentNew;
            }else{
                //throw new PasarelaPagosException("PERSON DON'T FOUND",HttpStatus.INTERNAL_SERVER_ERROR);
                throw new PasarelaPagosException("HOUR VIGENT TO BE CREATED IS <=0 ",HttpStatus.BAD_REQUEST);
            }
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }


    @Override
    public PaymentDto completePayment(Long idPayment) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            if (paymentEntity==null){
                log.error("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST ");
                throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST ", HttpStatus.NOT_FOUND);
            }
            List<PaymentCouponEntity> listPaymentCouponEntity=paymentCouponRepository.listAllPaymentsCouponsByPaymentId(Long.valueOf(paymentEntity.getIdPayment()));
            BigDecimal additonTotalDiscount=new BigDecimal("0");
            for (PaymentCouponEntity paymentCouponEntity:listPaymentCouponEntity){
                additonTotalDiscount=paymentCouponEntity.getDiscountAmount().add(additonTotalDiscount);
            }
            additonTotalDiscount=additonTotalDiscount.subtract(paymentEntity.getTotalDiscountAmount());
            try {
                return paymentMapper.entityTo(paymentRepository.save(updateCanceledPay(additonTotalDiscount,paymentEntity,datosSession.recuperaUsuario())));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    @Override
    public List<PaymentDto> ListAllPaymentsLastOneDay(String idPerson, String nameStatusPayment) {
        try{
            PaymentStatusEntity paymentStatusEntity=paymentStatusRepository.findByStatusName(nameStatusPayment);
            List<PaymentEntity> listPaymentEntity=paymentRepository.ListAllPaymentOneDay(idPerson, Long.valueOf(paymentStatusEntity.getIdPaymentStatus()));
            List<PaymentDto> listPayment= new ArrayList<>();
            for (PaymentEntity paymentEntity : listPaymentEntity) {
                listPayment.add(paymentMapper.entityTo(paymentEntity));
            }
            return listPayment;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    @Override
    public PaymentDto deletePayment(Long idPayment) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(idPayment);
            paymentEntity.setEstaActivo("N");
            paymentEntity.setFechaActualizacion(new Date());
            try {
                paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            PaymentDto paymentNew=paymentMapper.entityTo(paymentRepository.save(paymentEntity));
            log.info("SUCCESS DELETE PAYMENT WITH ID : "+paymentNew.getIdPayment());
            return paymentNew;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }


    //Complementary methods to be able to reduce the number of linear in all methods

    public PaymentEntity setPaymentNew(String identification, Long personId,PaymentStatusEntity paymentStatusEntity,PlataformPayEntity plataformPayEntity,OriginEntity originEntity,BigDecimal amount,BigDecimal discountAmount,BigDecimal totalAmount,LocalDateTime vigent,String usuario){
        PaymentEntity paymentEntity = new PaymentEntity();
        paymentEntity.setIdPerson(personId);
        paymentEntity.setIdentification(identification);
        paymentEntity.setPaymentStatus(paymentStatusEntity);
        paymentEntity.setPlataformPay(plataformPayEntity);
        paymentEntity.setOrigin(originEntity);
        paymentEntity.setOriginalAmount(amount);
        paymentEntity.setTotalDiscountAmount(discountAmount);
        paymentEntity.setTotalAmount(totalAmount);
        paymentEntity.setVigent(vigent);
        paymentEntity.setFechaCreacion(new Date());
        paymentEntity.setUsuarioCreacion(usuario);
        paymentEntity.setEstaActivo("S");
        return paymentEntity;
    }

    //BigDecimal discountValue=discountCalculation(couponEntity.getDiscountPercentage(),paymentEntity.getOriginalAmount());

    public BigDecimal discountTotalCalculation(BigDecimal percentageDiscountValue, BigDecimal totalAmount) {

        BigDecimal percentageHundred = new BigDecimal("100");
        BigDecimal percentageDiscount = percentageDiscountValue.divide(percentageHundred);
        return totalAmount.multiply(percentageDiscount);
    }

    public PaymentEntity updateCanceledPay(BigDecimal discountValue, PaymentEntity paymentEntity, String userUpdate) {
        paymentEntity.setTotalDiscountAmount(paymentEntity.getTotalDiscountAmount().add(discountValue));
        paymentEntity.setTotalAmount(paymentEntity.getTotalAmount().subtract(discountValue));
        paymentEntity.setPaymentStatus(paymentStatusRepository.findByStatusName("CANCELADO"));
        paymentEntity.setFechaActualizacion(new Date());
        paymentEntity.setUsuarioActualizacion(userUpdate);
        return paymentRepository.save(paymentEntity);
    }
}
