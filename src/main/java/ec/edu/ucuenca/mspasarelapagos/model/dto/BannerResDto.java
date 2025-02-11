package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class BannerResDto {
    private String id;
    private String crn;
    private String payOrder;
    private String program;
    private String recieprNo;
    private String status;
    private String errorMsg;
}
