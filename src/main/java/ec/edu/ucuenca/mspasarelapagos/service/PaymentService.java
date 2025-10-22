package ec.edu.ucuenca.mspasarelapagos.service;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.ProductVirtualKeyBodyDTO;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCreateDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentCompleteDto;
import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentDataInformationDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.PaymentConfiguration;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.ProductVirtualKeyBody;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Class service to Payment
 * 
 * @author mayra.llanos
 * @version 1.0
 */
public interface PaymentService {

        /**
         * Method to create a pending Payment
         * 
         * @param paymentCreate the data transfer object containing the information to
         *                      create a pending Payment
         * @return PaymentDto the created pending Payment
         */
        public PaymentDto createPendingPayment(PaymentCreateDto paymentCreate);

        /**
         * Method to complete a Payment
         * 
         * @param paymentCompleteDto the data transfer object containing the information
         *                           to complete a Payment
         * @return PaymentDto the completed Payment
         */
        public PaymentDto completePayment(PaymentCompleteDto paymentCompleteDto, Long orderId, boolean sendEmails);

        public PaymentDto completePayment(PaymentEntity paymentEntity, Long orderId, boolean sendEmails);

        /**
         * Method to complete a Payment
         *
         * @param payment Object Reject payment id of payment that will be
         *                rejected
         */
        public void rejectPayment(PaymentEntity payment, String observation, String updateUsername, String email);

        /**
         * Method to relate a image to a Payment
         * 
         * @param paymentEntity the file to transfer with containing the
         *                      information to transfer a pending Payment
         * @return PaymentDto the transferred pending Payment related to the image
         */
        public PaymentDto TransferPaymentPending(PaymentEntity paymentEntity, String email, String nameClient);

        /**
         * Method to list all pending Payments by identification
         * 
         * @param identification the identification to filter pending Payments
         * @return List<PaymentDto> the list of all pending Payments for the given
         *         identification
         */
        public List<PaymentDto> ListAllPaymentPendingByIdentification(String identification);

        /**
         * Method to list all Payments by a range of days
         * 
         * @param firstDate  the start date of the range
         * @param secondDate the end date of the range
         * @return List<PaymentDto> the list of all Payments within the given date range
         */
        public List<PaymentDto> ListAllPaymentsByDayRange(LocalDateTime firstDate, LocalDateTime secondDate);

        /**
         * Method to list all Payments by the current day
         * 
         * @return List<PaymentDto> the list of all Payments for the current day
         */
        public List<PaymentDto> ListAllPaymentsByCurrentDay();

        /**
         * Method to delete a Payment
         * 
         * @param idPayment the ID of the Payment to delete
         * @return PaymentDto the deleted Payment
         */
        public PaymentDto deletePayment(Long idPayment);

        /// **
        // * Method to delete a Payment
        // *
        // * @param idPayment the ID of the Payment to delete
        // * @return PaymentDto the deleted Payment
        // */
        // public PaymentDto confirmPayphone(PayphoneTransactionDTO payphoneInfo);

        /**
         * Method to delete a Payment
         * 
         * @param paymentId the ID of the Payment to fetch
         * @return PaymentDto with payment details
         */
        public PaymentDto findPaymentById(Long paymentId);

        /**
         * Method to cancel a Payment, usually by the user
         * 
         * @param paymentId the ID of the Payment to cancel
         * @return PaymentDto with payment details
         */
        public PaymentDto cancelPaymentById(Long paymentId);

        List<PaymentDataInformationDTO> listAllPaymentsPendingByIdentification(String identification);

        void createPaymentsPendingByIdentificationByNova(String bannerId, String cedula);

        List<PaymentEntity> findPaymentsByPublicCode(List<String> publicCodes);

        void reversePaymentByID(String publicCodePayment);

        List<PaymentEntity> findPaymentsByIDs(List<Long> paymentIds);

        void onAppelPayment(PaymentEntity payment, String observation, String updateUsername, String email);

        void setAppealUnderReview(PaymentEntity payment, String usuarioActualizacion, String emailCLient,
                        String nameClient);

        void setPaymentsAndOrdersToExpiredState();

        List<PaymentDto> findPaymentByIdentificationAndProduct(String identification,
                        ProductVirtualKeyBodyDTO keyBody);

        Integer getAviableSeats(Integer productId, String periodo);

}
