package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum BannerSexCode {
    M("M", "Mujer"),
    // NOTE: The stupid banner API checks only agains male and female
    // and because of the stupid contract we cant change that :D
    // So im sending whatever it says in the birth certificate
    // N("N", "No registrado"),
    // Intersexual doesnt exist in banner so map it to N
    // I("N", "Intersexual"),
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
        throw new IllegalArgumentException("No enum constant with sex: " + description);
    }
}
