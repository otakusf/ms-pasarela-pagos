package ec.edu.ucuenca.mspasarelapagos.model.enums;

/**
 * Enum representing various locations with their corresponding codes.
 * <p>
 * For some reason the nation is the country and the country is a city... weird
 * </p>
 * 
 */
public enum BannerMaritalStatusCode {
    MARRIED("C", "CASADO/A"),
    SINGLE("S", "SOLTERO/A"),
    DIVORCED("D", "DIVORCIADO/A"),
    FREEUNION("H", "UNION DE HECHO"),
    FREEUNIONF("H", "UNION LIBRE"),
    WIDOWED("V", "VIUDO/A");

    private final String code;
    private final String description;

    BannerMaritalStatusCode(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static BannerMaritalStatusCode fromDescription(String des) {
        for (BannerMaritalStatusCode maritalStatusCode : BannerMaritalStatusCode.values()) {
            if (maritalStatusCode.getDescription().equalsIgnoreCase(des)) {
                return maritalStatusCode;
            }
        }
        throw new IllegalArgumentException("No enum constant with description: " + des);
    }

}
