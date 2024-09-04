package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
@Setter
@Getter
@AllArgsConstructor
public class PlataformPayDto{

    private Long idPlataformPay;
    @NotNull(message = "NAME PLATAFORM PAY IS REQUIRED")
    private String name;
    @NotNull(message = "DESCRIPTION PLATAFORM PAY IS REQUIRED")
    private String description;
}
