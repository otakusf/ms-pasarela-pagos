package ec.edu.ucuenca.mspasarelapagos.model.enums;

public enum BannerPayDetailCode {
    /** Payphone */
    PAPH("PAPH", "PAYPHONE"), // Payment from payphone
    /** Transferencia */
    PATB("PATB", "TRANSFERENCIA"), // Payment from transfer
    /** Descuento */
    DWEC("DWEC", "DESCUENTO"); // Code when a disccount is applied
    //

    private final String code;
    private final String description;

    BannerPayDetailCode(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }

    public static BannerPayDetailCode fromMethod(String method) {
        for (BannerPayDetailCode detailCode : BannerPayDetailCode.values()) {
            if (detailCode.getDescription().equalsIgnoreCase(method)) {
                return detailCode;
            }
        }
        throw new IllegalArgumentException("No enum constant with method: " + method);
    }

}
