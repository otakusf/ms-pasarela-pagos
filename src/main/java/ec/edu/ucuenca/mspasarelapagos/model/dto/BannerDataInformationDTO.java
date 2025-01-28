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
        private Long naturalPersonId;
        private Long personId;
        private String firstNames;
        private String lastNames;
        private String identification;
        private Long identificationTypeId;
    }
