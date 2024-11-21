package ec.edu.ucuenca.mspasarelapagos.service;

import java.util.List;


public interface SendEmailService {
   
    /**
     * Method to send an email when a payment is completed
     * @param email of the person
     * @param name of the person 
     * @return The corresponding email is sent
     */
    public String sendEmail(String name, List<String> email) ;
}
