package ec.edu.ucuenca.mspasarelapagos.service.impl;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import ec.edu.ucuenca.mspasarelapagos.model.dto.PaymentReportDetailDTO;
import ec.edu.ucuenca.mspasarelapagos.model.entity.BannerRecordsEntity;
import ec.edu.ucuenca.mspasarelapagos.model.entity.PaymentOrderEntity;
import ec.edu.ucuenca.mspasarelapagos.model.enums.PaymentOrderStatus;
import ec.edu.ucuenca.mspasarelapagos.model.interfaces.NovaCourseConfiguration;
import ec.edu.ucuenca.mspasarelapagos.service.ExcelReportService;
import ec.edu.ucuenca.mspasarelapagos.service.PaymentReportDetailService;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.BannerCom;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.StudentInfoDTO;
import ec.edu.ucuenca.ucuencacomunicacionmovil.comunicacion.banner.dto.StudentInfoDTO.ProgramaEstudiante;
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

    // Because async methods work only through proxies I had to add a separate
    // service to make the async actyually work
    private final AsyncCallerService asyncCaller;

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

        log.info("GENERATING GENERAL PAYMENTS REPORT");

        CompletableFuture<Map<String, String>> programFuture = asyncCaller.fetchProgramDescriptions();

        var uniqueIdentifications = orders.stream()
                .map(PaymentOrderEntity::getIdentification)
                .distinct()
                .toList();

        // Fetch external data for all rows concurrently
        List<CompletableFuture<StudentInfoDTO>> futures = uniqueIdentifications.stream()
                .map(identification -> asyncCaller.fetchNovaStudentInfo(identification))
                .collect(Collectors.toList());

        // NOTE: Calling this early so if there is a lot of information to fetch from
        // the DB we fetch it concurrently while waiting for aaaaallll the API requests
        // --
        // Each order may have detail (normally when they are completed)
        // There is a service for each payment method
        // Put the results in a map so we have easy access to it while populating the
        // excel
        var completedOrders = orders.stream()
                .filter((order) -> order.getPaymentOrderStatus().equals(PaymentOrderStatus.COMPLETED)).toList();
        Map<Long, PaymentReportDetailDTO> detailMap = new HashMap<>();
        this.paymentReportDetailServices.stream().forEach((detailService) -> {
            List<PaymentReportDetailDTO> details = detailService.batchFetchDetails(completedOrders);
            details.stream().forEach((detail) -> detailMap.put(detail.getOrderId(), detail));
        });

        // Wait for all futures to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        List<StudentInfoDTO> studentInfoList = futures.stream()
                .map(CompletableFuture::join) // Safe to call join() since all are complete
                .collect(Collectors.toList());

        Map<String, StudentInfoDTO> studentInfoMap = new HashMap<>();
        studentInfoList.stream().filter((info) -> info != null).forEach((studentInfo) -> {
            studentInfoMap.put(studentInfo.getCiDesc(), studentInfo);
        });

        Map<String, String> programDescriptionMap = programFuture.join();

        log.info("GENERAL REPORT: GATHERIN INFO COMPLETED, BUILDING FILE");

        // Create the Excel workbook and sheet
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Payments Report");

        // Create a header row
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("# Identificación");
        headerRow.createCell(1).setCellValue("Nombre");
        headerRow.createCell(2).setCellValue("Facultad");
        headerRow.createCell(3).setCellValue("Email Notificación");
        headerRow.createCell(4).setCellValue("Número celular");
        headerRow.createCell(5).setCellValue("Número teléfono");
        headerRow.createCell(6).setCellValue("# Orden");
        headerRow.createCell(7).setCellValue("Fecha Creación");
        headerRow.createCell(8).setCellValue("Fecha Pago");
        headerRow.createCell(9).setCellValue("Producto");
        headerRow.createCell(10).setCellValue("Id Producto");
        headerRow.createCell(11).setCellValue("Cod Programa");
        headerRow.createCell(12).setCellValue("Desc Programa");
        headerRow.createCell(13).setCellValue("Método Pago");
        headerRow.createCell(14).setCellValue("# Vaucher");
        headerRow.createCell(15).setCellValue("Estado");
        headerRow.createCell(16).setCellValue("Monto Total");
        headerRow.createCell(17).setCellValue("Estado Matrícula");

        if (includeJSON) {
            headerRow.createCell(18).setCellValue("Request");
            headerRow.createCell(19).setCellValue("Response");
        }

        // Populate rows with filtered data and external data
        // Ideally create the mapper once and reuse
        ObjectMapper mapper = new ObjectMapper();
        int rowNum = 1;
        for (int i = 0; i < orders.size(); i++) {
            PaymentOrderEntity order = orders.get(i);

            // To future mashi, you are gonna hate this but its friday and my brain its soup
            NovaCourseConfiguration config = (NovaCourseConfiguration) orders.get(i).getPayments().get(0).getConfigs()
                    .iterator().next()
                    .getConfig();

            PaymentReportDetailDTO orderDetail = null;

            if (order.getPlataformPay() != null && order.getPaymentOrderStatus().equals(PaymentOrderStatus.COMPLETED)) {
                orderDetail = detailMap.get(order.getIdPaymentOrder());
            }

            Row row = sheet.createRow(rowNum++);

            // All this mambo just to get the school
            NaturalPersonDTO personData = persons.get(order.getIdentification());
            StudentInfoDTO studentInfoDTO = studentInfoMap.get(order.getIdentification());
            String school = "N/A";

            if (studentInfoDTO != null && studentInfoDTO.getProgramasEstudiante() != null
                    && !studentInfoDTO.getProgramasEstudiante().isEmpty()) {

                ProgramaEstudiante programInfo = studentInfoDTO.getProgramasEstudiante().stream()
                        .filter((p) -> {
                            String periodString = p.getCodPeriodoEfec();
                            int periodID = Integer.parseInt(periodString.substring(periodString.length() - 2));
                            // Periods between 50 and 59 incluse are from the language institute, skip those
                            return periodID < 50 && periodID > 59;
                        })
                        .max(Comparator.comparingInt(p -> Integer.parseInt(p.getCodPeriodoEfec())))
                        .orElse(null);

                if (programInfo != null) {
                    school = programInfo.getDescFacultad();
                }
            }

            row.createCell(0).setCellValue(order.getIdentification());
            row.createCell(1).setCellValue(personData != null ? personData.getNames() : "N/A");
            row.createCell(2).setCellValue(school);
            row.createCell(3).setCellValue(order.getNotificationEmail());
            row.createCell(4)
                    .setCellValue(personData != null ? personData.getPerson().getCellphoneNumber() : "N/A");
            row.createCell(5).setCellValue(personData != null ? personData.getPerson().getPhoneNumber() : "N/A");
            // } catch (InterruptedException | ExecutionException e) {
            // row.createCell(1).setCellValue("N/A");
            // }
            //
            row.createCell(6).setCellValue(order.getIdPaymentOrder());
            row.createCell(7).setCellValue(order.getFechaCreacion().toString());
            row.createCell(8).setCellValue(order.getDateCompleted().toString());
            row.createCell(9).setCellValue(order.getPayments().get(0).getProductName());
            row.createCell(10).setCellValue(order.getPayments().get(0).getProductId());
            row.createCell(11).setCellValue(config.getProgramCode());
            row.createCell(12).setCellValue(programDescriptionMap.get(config.getProgramCode()));
            row.createCell(13)
                    .setCellValue(order.getPlataformPay() != null ? order.getPlataformPay().getName() : "N/A");
            row.createCell(14).setCellValue(orderDetail != null ? orderDetail.getVoucherNumber() : "N/A");
            row.createCell(15).setCellValue(order.getPaymentOrderStatus().getTranslation().toString());
            row.createCell(16).setCellValue(order.getTotalAmount().toString());

            // Custom comparator: to get latest enrollment attempt
            Comparator<BannerRecordsEntity> customComparator = (s1, s2) -> {
                var s1Date = s1.getFechaActualizacion() != null ? s1.getFechaActualizacion() : s1.getFechaCreacion();
                var s2Date = s2.getFechaActualizacion() != null ? s2.getFechaActualizacion() : s2.getFechaCreacion();

                return s1Date.compareTo(s2Date);
            };

            if (order.getBillData() == null || order.getBillData().getBannerRecord().size() == 0) {
                row.createCell(17).setCellValue(
                        "N/A");
                continue;
            }

            List<BannerRecordsEntity> records = new ArrayList<>(order.getBillData().getBannerRecord());
            records.sort(customComparator.reversed());

            BannerRecordsEntity latestRecord = records.get(0);

            // Column 13: status text
            row.createCell(17).setCellValue(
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
                row.createCell(18).setCellValue(bannerDtoJson);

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
                row.createCell(19).setCellValue(enrollmentResponseJson);
            }
        }

        log.info("GENERAL REPORT: RETURNING FILE");
        return workbook;
    }

}
