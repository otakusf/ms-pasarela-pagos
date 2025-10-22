package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentCouponEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseKeyBody;
import ec.edu.ucuenca.mspasarelapagos.service.ExcelReportService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.newPerson.dto.NaturalPersonDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Class service to Origin
 * 
 * @author mayra.llanos
 * @version 1.0
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PostgradReportService implements ExcelReportService {

    /**
     * Method to create an Origin
     * 
     * @param origin the data transfer object containing the information to create
     *               an Origin
     * @return OriginDto the created Origin
     */
    @Override
    public Workbook generateReport(List<PaymentOrderEntity> orders, Map<String, NaturalPersonDTO> persons,
            boolean includeJSON) {

        log.info("GENERATING UNIT REPORT");
        // Create the Excel workbook and sheet
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Payments Report");

        // Create a header row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("# Identificación");
        headerRow.createCell(1).setCellValue("Nombre");
        headerRow.createCell(2).setCellValue("Email Notificación");
        headerRow.createCell(3).setCellValue("Número celular");
        headerRow.createCell(4).setCellValue("Número teléfono");
        headerRow.createCell(5).setCellValue("Fecha Pago");
        headerRow.createCell(6).setCellValue("Producto");
        headerRow.createCell(7).setCellValue("NRC");
        headerRow.createCell(8).setCellValue("Valor Original");
        headerRow.createCell(9).setCellValue("Total Pagado");
        headerRow.createCell(10).setCellValue("Descuento");
        headerRow.createCell(11).setCellValue("Tipo Cupón");
        headerRow.createCell(12).setCellValue("Estado Pago");
        headerRow.createCell(13).setCellValue("Estado Matrícula");

        if (includeJSON) {
            headerRow.createCell(14).setCellValue("Request");
            headerRow.createCell(15).setCellValue("Response");
        }

        // Populate rows with filtered data and external data
        ObjectMapper mapper = new ObjectMapper();
        int rowNum = 1;
        for (int i = 0; i < orders.size(); i++) {

            // TODO: Generalize this for other type of payments
            PaymentOrderEntity order = orders.get(i);

            NovaCourseKeyBody product = (NovaCourseKeyBody) order.getPayments().get(0).getProduct().getKeyBody();

            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(order.getIdentification());
            // row.createCell(1).setCellValue(order.get());
            // Get external data from the completed future
            // try {
            NaturalPersonDTO personData = persons.get(order.getIdentification());
            row.createCell(1).setCellValue(personData != null ? personData.getNames() : "N/A");
            row.createCell(3)
                    .setCellValue(personData != null ? personData.getPerson().getCellphoneNumber() : "N/A");
            row.createCell(4).setCellValue(personData != null ? personData.getPerson().getPhoneNumber() : "N/A");
            // } catch (InterruptedException | ExecutionException e) {
            // row.createCell(1).setCellValue("N/A");
            // }
            //
            row.createCell(2).setCellValue(order.getNotificationEmail());
            row.createCell(5).setCellValue(order.getDateCompleted().toString());
            row.createCell(6).setCellValue(order.getPayments().get(0).getProductName());
            row.createCell(7).setCellValue(product.getCrn());
            row.createCell(8).setCellValue(order.getPayments().get(0).getOriginalAmount().doubleValue());
            row.createCell(9).setCellValue(order.getTotalAmount().doubleValue());
            row.createCell(10).setCellValue(order.getPayments().get(0).getTotalDiscountAmount().doubleValue());
            List<PaymentCouponEntity> couponPayments = new ArrayList<>(order.getPayments().get(0).getCouponPayment());
            row.createCell(11).setCellValue(
                    couponPayments.size() > 0 ? couponPayments.get(0).getCoupon().getTypeCoupon().getDescription()
                            : "NA");
            row.createCell(12).setCellValue(order.getPaymentOrderStatus().getTranslation().toString());

            // Custom comparator: to get latest enrollment attempt
            Comparator<BannerRecordsEntity> customComparator = (s1, s2) -> {
                var s1Date = s1.getFechaActualizacion() != null ? s1.getFechaActualizacion() : s1.getFechaCreacion();
                var s2Date = s2.getFechaActualizacion() != null ? s2.getFechaActualizacion() : s2.getFechaCreacion();

                return s1Date.compareTo(s2Date);
            };

            if (order.getBillData() == null || order.getBillData().getBannerRecord().size() == 0) {
                row.createCell(13).setCellValue(
                        "N/A");
                continue;
            }

            List<BannerRecordsEntity> records = new ArrayList<>(order.getBillData().getBannerRecord());
            records.sort(customComparator.reversed());

            BannerRecordsEntity latestRecord = records.get(0);

            // Column 13: status text
            row.createCell(13).setCellValue(
                    latestRecord.getRequestStatus() == 200
                            ? "Matrícula procesada"
                            : "Matrícula Pendiente");

            if (includeJSON) {
                // ---- enrollmentBannerDto ----
                String bannerDtoJson = "";
                if (latestRecord.getEnrollmentBannerDto() != null) {
                    try {
                        bannerDtoJson = mapper.writeValueAsString(latestRecord.getEnrollmentBannerDto());
                    } catch (Exception e) {
                        // log or handle serialization error
                        bannerDtoJson = "";
                    }
                }
                row.createCell(14).setCellValue(bannerDtoJson);

                // ---- enrollmentResponse ----
                String enrollmentResponseJson = "";
                if (latestRecord.getEnrollmentResponse() != null && !latestRecord.getEnrollmentResponse().isEmpty()) {
                    try {
                        enrollmentResponseJson = mapper.writeValueAsString(latestRecord.getEnrollmentResponse());
                    } catch (Exception e) {
                        // log or handle serialization error
                        enrollmentResponseJson = "";
                    }
                }
                row.createCell(15).setCellValue(enrollmentResponseJson);
            }

        }

        return workbook;
    }

}
