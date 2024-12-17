package ec.edu.ucuenca.mspasarelapagos.model.dto;
import lombok.Data;

@Data
public class CourseOfferDTO {
    private String crn;
    private String description;
    private String crse_title;
    private String fee_amount;
    private String start_date;
    private String end_date;
    private String status;
    private String max_enrollment;
    private String enrollment;
    private String seats_available;
    private String thumbnail;
}
