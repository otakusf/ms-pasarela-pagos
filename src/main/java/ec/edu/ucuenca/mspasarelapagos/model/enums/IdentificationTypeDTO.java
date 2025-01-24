package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum IdentificationTypeDTO {
    IDENTIFICACION("Cédula, pasaporte o documento de identificación"),
    BANNER_ID("Banner ID");

    private final String description;

    IdentificationTypeDTO(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
