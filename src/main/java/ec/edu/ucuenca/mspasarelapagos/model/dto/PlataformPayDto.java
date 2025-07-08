package ec.edu.ucuenca.mspasarelapagos.model.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
/**
 * Class dto object plataform pay
 * @author jonnathan.valdez, mayra.llanos
 * @version 1.0
 */
@Setter
@Getter
@AllArgsConstructor
@Builder
public class PlataformPayDto{

    /**
     * Id plataform pay
     */
    private Long idPlataformPay;
    /**
     * Name plataform pay
     */
    @NotNull(message = "NAME PLATAFORM PAY IS REQUIRED")
    private String name;
    /**
     * Description plataform pay
     */
    @NotNull(message = "DESCRIPTION PLATAFORM PAY IS REQUIRED")
    private String description;
}
