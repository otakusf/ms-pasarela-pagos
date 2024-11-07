package ec.edu.ucuenca.mspasarelapagos.model.enums;
/**
 * Class enum of definition diferent types of bank accounts
 * @author jonnathan.valdez
 * @version 1.0
 */
public enum BankAccountType {
    AHORROS("Cuenta de Ahorros"),
    CORRIENTE("Cuenta Corriente"),
    EMPRESARIAL("Cuenta Empresarial"),
    CONJUNTA("Cuenta Conjunta"),
    PLAZO_FIJO("Cuenta a Plazo Fijo");

    private final String description;

    BankAccountType(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
