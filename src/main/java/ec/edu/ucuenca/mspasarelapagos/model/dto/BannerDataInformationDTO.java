package ec.edu.ucuenca.mspasarelapagos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

    @Getter
    @Setter
    @AllArgsConstructor
    @NoArgsConstructor
    public class BannerDataInformationDTO {
        private Long personId;
        private String names;
        private String firstName;
        private String secondName;
        private String firstLastName;
        private String secondLastName;
        private String identification;
        private Integer identificationTypeId;
    }
