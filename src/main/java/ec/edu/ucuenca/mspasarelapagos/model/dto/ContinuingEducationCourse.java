package ec.edu.ucuenca.mspasarelapagos.model.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class ContinuingEducationCourse {

    @JsonProperty("crn")
    private Integer crn;

    @JsonProperty("crse_title")
    private String crseTitle;

    @JsonProperty("term_code")
    private String termCode;

    @JsonProperty("max_enrollment")
    private Integer maxEnrollment;

    @JsonProperty("enrollment")
    private Integer enrollment;

    @JsonProperty("seats_available")
    private Integer seatsAvailable;

    @JsonProperty("long_title")
    private String longTitle;

    @JsonProperty("description")
    private String description;

    @JsonProperty("status")
    private String status;

    @JsonProperty("fee_amount")
    private Double feeAmount;

    @JsonProperty("start_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate startDate;

    @JsonProperty("end_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")
    private LocalDate endDate;

    @JsonProperty("course_modality")
    private String courseModality;

    @JsonProperty("schedule")
    private String schedule;

    @JsonProperty("duration")
    private String duration;

    @JsonProperty("building")
    private String building;

    @JsonProperty("classroom")
    private String classroom;

    @JsonProperty("levelRequired")
    private String levelRequired;
}
