package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface SendEmailService {

        /**
         * Method to send an email when a payment is completed
         * 
         * @param email of the person
         * @param name  of the person
         * @return The corresponding email is sent
         */
        public String sendEmail(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
                        String plataforPayment, String courseName, Long idPayment, String identification,
                        LocalDate date,
                        String productCode);

        public String sendCompleteEmail(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
                        String plataforPayment, String courseName, Long idPayment, String identification,
                        LocalDate date,
                        String productCode);

        /**
         * Method to send an email when a payment is rejected
         * 
         * @param email           of the person
         * @param name            of the person
         * @param estado          of the payment
         * @param valor           of the payment
         * @param plataforPayment of the payment
         * @param observation     of the payment
         * @return The corresponding email is sent
         */
        public String sendEmailReject(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
                        String plataforPayment, String observation, Long idPayment, String courseName,
                        String identification,
                        LocalDate date, String productCode);

        String sendEmailOnAppel(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
                        String plataforPayment, String courseName, Long idPayment, String identification,
                        LocalDate date,
                        String productCode, String observation);

        String sendEmailReversed(String name, List<String> email, PaymentStatus estado, BigDecimal valor,
                        String plataforPayment, String courseName, Long idPayment, String identification,
                        LocalDate date,
                        String productCode, String observation);

        /**
         * Method to send an email to the administrators
         * 
         * @param nameClient
         * @param email
         * @param estado
         * @param valor
         * @return
         */
        public String sendEmailAdministrator(List<String> email, PaymentStatus estado, BigDecimal valor,
                        String nameClient,
                        String plataforPayment, String courseName, Long idPayment, String clientIdenfification,
                        LocalDate date,
                        String productCode);

        /**
         * Method to send an email to Suppliers.
         * 
         * @param nameClient
         * @param email
         * @param estado
         * @param valor
         * @return
         */
        public String sendEmailSuppliers(List<String> email, PaymentStatus estado, BigDecimal valor, String nameClient,
                        String plataforPayment, String courseName, Long idPayment, String clientIdenfification,
                        LocalDate date,
                        String productCode);

        /**
         * The function expects the productMessageDetail to have keys in a readable
         * format.
         *
         * For example, instead of lvlCode we should have "Código Nivel"
         *
         */
        public String sendEventBreakEmail(List<String> email, String nameClient, LocalDate date,
                        Map<String, Object> productMessageDetail);
}
