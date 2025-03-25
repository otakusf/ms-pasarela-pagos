package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

@Data
public class PayphoneConfirmationResDTO {
    private String email;
    private String cardType;
    private String bin;
    private String lastDigits;
    private String deferredCode;
    private String deferredMessage;
    private boolean deferred;
    private String cardBrandCode;
    private String cardBrand;
    private BigDecimal amount;
    private String clientTransactionId;
    private String phoneNumber;
    private int statusCode;
    private String transactionStatus;
    private String authorizationCode;
    private String message;
    private int messageCode;
    private Long transactionId;
    private String document;
    private List<Object> taxes; // Adjust the type based on your tax structure
    private String currency;
    private String optionalParameter1;
    private String optionalParameter2;
    private String optionalParameter3;
    private String optionalParameter4;
    private String storeName;
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime date;
    private String regionIso;
    private String transactionType;
    private String recap;
    private String reference;
}
