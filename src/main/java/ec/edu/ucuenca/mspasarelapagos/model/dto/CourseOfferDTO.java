package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Data;

@Data
public class CourseOfferDTO {
    private int crn;
    private String crseTitle;
    private String termCode;
    private int maxEnrollment;
    private int enrollment;
    private int seatsAvailable;
    private String longTitle;
    private String description;
    private String status;
    private double feeAmount;
    private String startDate; // Consider using LocalDate
    private String endDate; // Consider using LocalDate
    private String courseModality;
    private String schedule;
    private String duration;
    private String building;
    private String classroom;
    private String levelRequired;
}
