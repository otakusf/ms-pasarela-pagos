package ec.edu.ucuenca.mspasarelapagos.service;

import java.math.BigDecimal;
import java.util.List;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;


public interface SendEmailService {
   
    /**
     * Method to send an email when a payment is completed
     * @param email of the person
     * @param name of the person 
     * @return The corresponding email is sent
     */
    public String sendEmail(String name, List<String> email, PaymentStatus estado, BigDecimal valor); ;
}
