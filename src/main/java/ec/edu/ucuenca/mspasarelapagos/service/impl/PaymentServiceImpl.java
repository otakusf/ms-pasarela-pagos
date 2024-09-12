package ec.edu.ucuenca.mspasarelapagos.service.impl;

import ec.edu.ucuenca.mspasarelapagos.common.DatosSession;
import ec.edu.ucuenca.mspasarelapagos.common.mapper.PaymentMapper;
import ec.edu.ucuenca.mspasarelapagos.comunication.AlfrescoCom;
import ec.edu.ucuenca.mspasarelapagos.comunication.PersonCom;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.MapperException;
import ec.edu.ucuenca.mspasarelapagos.config.exceptions.PasarelaPagosException;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentTransferPendingDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ResponseAlfrescoDto;
import ec.edu.ucuenca.mspasarelapagos.model.entity.CouponCourseEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.OriginEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentStatusEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PlataformPayEntity;
import ec.edu.ucuenca.mspasarelapagos.repository.CouponCourseRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.OriginRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentCouponRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PaymentStatusRepository;
import ec.edu.ucuenca.mspasarelapagos.repository.PlataformPayRepository;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentService;
import ec.edu.ucuenca.ucperson.models.Person;
import jakarta.ws.rs.core.MediaType;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.glassfish.jersey.media.multipart.MultiPart;
import org.glassfish.jersey.media.multipart.file.FileDataBodyPart;
import org.json.JSONObject;
import org.jvnet.hk2.annotations.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
@AllArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    @Value("${code_file_alfresco}")
    private String code_file_alfresco;
    private final PaymentRepository paymentRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final PlataformPayRepository plataformPayRepository;
    private final OriginRepository originRepository;
    private final PaymentCouponRepository paymentCouponRepository;
    private final PaymentMapper paymentMapper;
    private final CouponCourseRepository couponCourseRepository;
    private final AlfrescoCom alfrescoCom;
    private final PersonCom personCom;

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
            try {
                paymentNew = paymentMapper.entityTo(paymentRepository.save(setPaymentNew(identification, person.getPersonId(),paymentStatusEntity, plataformPayEntity, originEntity, originalAmount, zero, originalAmount,now.plusHours(hourVigent), datosSession.recuperaUsuario(), paymentCreate.getCourseId())));
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            log.info("SUCCESS CREATE PAYMENT WITH ID : "+paymentNew.getIdPayment());
            return paymentNew;
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }


    @Override
    public PaymentDto completePayment(PaymentCompleteDto paymentCompleteDto) {
        try {
            DatosSession datosSession=new DatosSession();
            PaymentEntity paymentEntity=paymentRepository.findByIdPayment(paymentCompleteDto.getIdPayment());
            if (paymentEntity!=null && paymentEntity.getPaymentStatus()==paymentStatusRepository.findByStatusName("PENDIENTE")){
                List<PaymentCouponEntity> listPaymentCouponEntity=paymentCouponRepository.listAllPaymentsCouponsByPaymentId(Long.valueOf(paymentEntity.getIdPayment()));
                BigDecimal additonTotalDiscount=new BigDecimal("0");
                for (PaymentCouponEntity paymentCouponEntity:listPaymentCouponEntity){
                    CouponCourseEntity couponCourseEntity=couponCourseRepository.findByCoupon(paymentCouponEntity.getCoupon());
                    if (couponCourseEntity.getCourseId().equals(paymentEntity.getCourseId())){
                        additonTotalDiscount=paymentCouponEntity.getDiscountAmount().add(additonTotalDiscount);
                    }
                }
                additonTotalDiscount=additonTotalDiscount.subtract(paymentEntity.getTotalDiscountAmount());
                try {
                    if (plataformPayRepository.findByIdPlataformPay(1L)==paymentEntity.getPlataformPay()){
                        PaymentEntity paymentEntityNew=paymentRepository.save(paymentEntity);
                        paymentEntityNew.setImageId(paymentEntity.getImageId());
                        return paymentMapper.entityTo(paymentRepository.save(paymentEntityNew));
                    }
                    return paymentMapper.entityTo(paymentRepository.save(updateCanceledPay(additonTotalDiscount,paymentEntity,datosSession.recuperaUsuario())));
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            log.error("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT", HttpStatus.NOT_FOUND);
        }catch (MapperException e){
            log.error("ERROR MAPPING ENTITY FOR PAYMENT: "+e.getMessage());
            throw new MapperException("ERROR MAPPING ENTITY FOR PAYMENT: ", e);
        }
    }

    @Override
    public PaymentDto TransferPaymentPending(PaymentTransferPendingDto paymentTransferPendingDto){
        try {
            PaymentEntity paymentEntity= paymentRepository.findByIdPayment(paymentTransferPendingDto.getIdPayment());
            if (paymentEntity!=null){
                ByteArrayOutputStream byteArrayOutputStream = convertMultipartFileToByteArrayOutputStream(paymentTransferPendingDto.getFileImage());
                byte[] imageBytes = byteArrayOutputStream.toByteArray();
                Path path = Files.createTempFile("uploaded-", ".tmp");
                try (FileOutputStream fos = new FileOutputStream(path.toFile())) {
                    fos.write(imageBytes);
                }
                JSONObject jsonToSend = new JSONObject();
                jsonToSend.put("codigoCarpetaPadre", code_file_alfresco);
                jsonToSend.put("nombreCarpetaHijo", paymentTransferPendingDto.getIdentification());
                String jsonFile = jsonToSend.toString();
                FileDataBodyPart fileDataBodyPart = new FileDataBodyPart("file", path.toFile(), MediaType.MULTIPART_FORM_DATA_TYPE);
                fileDataBodyPart.setContentDisposition(FormDataContentDisposition.name("file").fileName(path.toFile().getName()).build());
                MultiPart multiPart = new FormDataMultiPart().field("carpeta", jsonFile, MediaType.TEXT_PLAIN_TYPE).bodyPart(fileDataBodyPart);
                multiPart.setMediaType(MediaType.MULTIPART_FORM_DATA_TYPE);
                MultipartFile multipartFile=paymentTransferPendingDto.getFileImage();
                ResponseAlfrescoDto responseAlfrescoDto=alfrescoCom.uploadImage(multipartFile,jsonFile);
                DatosSession datosSession=new DatosSession();
                paymentEntity.setFechaActualizacion(new Date());
                try {
                    paymentEntity.setUsuarioActualizacion(datosSession.recuperaUsuario());
                } catch (Exception e) {
                    log.error(e.getMessage());
                    throw new RuntimeException(e);
                }
                paymentEntity.setImageId(responseAlfrescoDto.getId());
                return paymentMapper.entityTo(paymentRepository.save(paymentEntity));
            }
            log.error("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT");
            throw new PasarelaPagosException("ERROR, PAYMENT NOT FOUND BECAUSE THE PAYMENT DOES NOT EXIST OR NOT VIGENT", HttpStatus.NOT_FOUND);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<PaymentDto> ListAllPaymentsLastOneDay(String identification) {
        try{
            List<PaymentEntity> listPaymentEntity=paymentRepository.ListAllPaymentOneDay(identification);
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
    public List<PaymentDto> ListAllPaymentsLastOneDayByStatus(String identification, String nameStatusPayment) {
        try{
            PaymentStatusEntity paymentStatusEntity=paymentStatusRepository.findByStatusName(nameStatusPayment);
            List<PaymentEntity> listPaymentEntity=paymentRepository.ListAllPaymentOneDayByStatus(identification, Long.valueOf(paymentStatusEntity.getIdPaymentStatus()));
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


    public PaymentEntity setPaymentNew(String identification, Long personId,PaymentStatusEntity paymentStatusEntity,PlataformPayEntity plataformPayEntity,OriginEntity originEntity,BigDecimal amount,BigDecimal discountAmount,BigDecimal totalAmount,LocalDateTime vigent,String usuario, Long courseId){        PaymentEntity paymentEntity = new PaymentEntity();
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
        paymentEntity.setCourseId(courseId);
        paymentEntity.setEstaActivo("S");
        return paymentEntity;
    }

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

    private ByteArrayOutputStream convertMultipartFileToByteArrayOutputStream(MultipartFile file) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream inputStream = file.getInputStream()) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                baos.write(buffer, 0, bytesRead);
            }
        }
        return baos;
    }

}
