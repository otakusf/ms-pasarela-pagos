package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentReportDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.service.ExcelReportService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentReportDetailService;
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
public class GeneralPaymentsReportService implements ExcelReportService {

    private final List<PaymentReportDetailService> paymentReportDetailServices;

    /**
     * Method to create an Origin
     * 
     * @param origin the data transfer object containing the information to create
     *               an Origin
     * @return OriginDto the created Origin
     */
    @Override
    public Workbook generateReport(List<PaymentOrderEntity> orders, List<NaturalPersonDTO> persons,
            boolean includeJSON) {

        log.info("GENERATING GENERAL PAYMENTS REPORT");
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
        headerRow.createCell(5).setCellValue("# Orden");
        headerRow.createCell(6).setCellValue("Fecha Creación");
        headerRow.createCell(7).setCellValue("Fecha Pago");
        headerRow.createCell(8).setCellValue("Producto");
        headerRow.createCell(9).setCellValue("Id Producto");
        headerRow.createCell(10).setCellValue("Método Pago");
        headerRow.createCell(11).setCellValue("# Vaucher");
        headerRow.createCell(12).setCellValue("Estado");
        headerRow.createCell(13).setCellValue("Monto Total");
        headerRow.createCell(14).setCellValue("Estado Matrícula");

        if (includeJSON) {
            headerRow.createCell(15).setCellValue("Request");
            headerRow.createCell(16).setCellValue("Response");
        }

        // Populate rows with filtered data and external data
        // Ideally create the mapper once and reuse
        ObjectMapper mapper = new ObjectMapper();
        int rowNum = 1;
        for (int i = 0; i < orders.size(); i++) {
            PaymentOrderEntity order = orders.get(i);

            PaymentReportDetailDTO orderDetail = null;

            if (order.getPlataformPay() != null && order.getPaymentOrderStatus().equals(PaymentOrderStatus.COMPLETED)) {
                PaymentReportDetailService detailService = this.paymentReportDetailServices.stream()
                        .filter(service -> service.supports(order.getPlataformPay())).collect(Collectors.toList())
                        .get(0);

                orderDetail = detailService.fetchDetails(order);
            }

            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(order.getIdentification());
            // row.createCell(1).setCellValue(order.get());
            // Get external data from the completed future
            // try {
            NaturalPersonDTO personData = persons.get(i);
            row.createCell(1).setCellValue(personData != null ? personData.getNames() : "N/A");
            row.createCell(3)
                    .setCellValue(personData != null ? personData.getPerson().getCellphoneNumber() : "N/A");
            row.createCell(4).setCellValue(personData != null ? personData.getPerson().getPhoneNumber() : "N/A");
            // } catch (InterruptedException | ExecutionException e) {
            // row.createCell(1).setCellValue("N/A");
            // }
            //
            row.createCell(2).setCellValue(order.getNotificationEmail());
            row.createCell(5).setCellValue(order.getIdPaymentOrder());
            row.createCell(6).setCellValue(order.getFechaCreacion().toString());
            row.createCell(7).setCellValue(order.getDateCompleted().toString());
            row.createCell(8).setCellValue(order.getPayments().get(0).getProductName());
            row.createCell(9).setCellValue(order.getPayments().get(0).getProductId());
            row.createCell(10)
                    .setCellValue(order.getPlataformPay() != null ? order.getPlataformPay().getName() : "N/A");
            row.createCell(11).setCellValue(orderDetail != null ? orderDetail.getVoucherNumber() : "N/A");
            row.createCell(12).setCellValue(order.getPaymentOrderStatus().getTranslation().toString());
            row.createCell(13).setCellValue(order.getTotalAmount().toString());

            // Custom comparator: to get latest enrollment attempt
            Comparator<BannerRecordsEntity> customComparator = (s1, s2) -> {
                var s1Date = s1.getFechaActualizacion() != null ? s1.getFechaActualizacion() : s1.getFechaCreacion();
                var s2Date = s2.getFechaActualizacion() != null ? s2.getFechaActualizacion() : s2.getFechaCreacion();

                return s1Date.compareTo(s2Date);
            };

            if (order.getBillData() == null || order.getBillData().getBannerRecord().size() == 0) {
                row.createCell(14).setCellValue(
                        "N/A");
                continue;
            }

            List<BannerRecordsEntity> records = new ArrayList<>(order.getBillData().getBannerRecord());
            records.sort(customComparator.reversed());

            BannerRecordsEntity latestRecord = records.get(0);

            // Column 13: status text
            row.createCell(14).setCellValue(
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
                row.createCell(15).setCellValue(bannerDtoJson);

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
                row.createCell(16).setCellValue(enrollmentResponseJson);
            }
        }

        return workbook;
    }

}
