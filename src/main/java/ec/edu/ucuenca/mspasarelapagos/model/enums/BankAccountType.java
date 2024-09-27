package ec.edu.ucuenca.mspasarelapagos.model.enums;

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
