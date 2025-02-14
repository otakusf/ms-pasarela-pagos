package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ContinuingEducationCourse {
    private Integer crn;
    private String crseTitle;
    private String termCode;
    private Integer maxEnrollment;
    private Integer enrollment;
    private Integer seatsAvailable;
    private String longTitle;
    private String description;
    private String status;
    private Double feeAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private String courseModality;
    private String schedule;
    private String duration;
    private String building;
    private String classroom;
    private String levelRequired;
}
