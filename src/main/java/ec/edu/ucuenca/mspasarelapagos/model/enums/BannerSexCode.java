package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum BannerSexCode {
    M("M", "Mujer"),
    N("N", "No registrado"),
    H("H", "Hombre");

    private final String code;
    private final String description;

    BannerSexCode(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static BannerSexCode fromDescription(String description) {
        for (BannerSexCode sexCode : BannerSexCode.values()) {
            if (sexCode.getDescription().equalsIgnoreCase(description)) {
                return sexCode;
            }
        }
        throw new IllegalArgumentException("No enum constant with country: " + description);
    }
}
