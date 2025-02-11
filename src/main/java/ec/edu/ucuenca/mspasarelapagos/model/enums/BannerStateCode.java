package ec.edu.ucuenca.mspasarelapagos.model.enums;

/**
 * Enum representing Ecuadorian provinces with their corresponding codes.
 * <p>
 * Each enum constant holds a code and its associated province name.
 * </p>
 */
public enum BannerStateCode {

    /** Represents an unavailable province. */
    NO_DISPONIBLE("00", "No Disponible"),

    /** Azuay, code 01. */
    AZUAY("01", "Azuay"),

    /** Bolívar, code 02. */
    BOLIVAR("02", "Bolívar"),

    /** Cañar, code 03. */
    CANAR("03", "Cañar"),

    /** Carchi, code 04. */
    CARCHI("04", "Carchi"),

    /** Cotopaxi, code 05. */
    COTOPAXI("05", "Cotopaxi"),

    /** Chimborazo, code 06. */
    CHIMBORAZO("06", "Chimborazo"),

    /** El Oro, code 07. */
    EL_ORO("07", "El Oro"),

    /** Esmeraldas, code 08. */
    ESMERALDAS("08", "Esmeraldas"),

    /** Guayas, code 09. */
    GUAYAS("09", "Guayas"),

    /** Imbabura, code 10. */
    IMBABURA("10", "Imbabura"),

    /** Loja, code 11. */
    LOJA("11", "Loja"),

    /** Los Ríos, code 12. */
    LOS_RIOS("12", "Los Ríos"),

    /** Manabí, code 13. */
    MANABI("13", "Manabí"),

    /** Morona Santiago, code 14. */
    MORONA_SANTIAGO("14", "Morona Santiago"),

    /** Napo, code 15. */
    NAPO("15", "Napo"),

    /** Pastaza, code 16. */
    PASTAZA("16", "Pastaza"),

    /** Pichincha, code 17. */
    PICHINCHA("17", "Pichincha"),

    /** Tungurahua, code 18. */
    TUNGURAHUA("18", "Tungurahua"),

    /** Zamora Chinchipe, code 19. */
    ZAMORA_CHINCHIPE("19", "Zamora Chinchipe"),

    /** Galápagos, code 20. */
    GALAPAGOS("20", "Galápagos"),

    /** Sucumbíos, code 21. */
    SUCUMBIOS("21", "Sucumbíos"),

    /** Orellana, code 22. */
    ORELLANA("22", "Orellana"),

    /** Santo Domingo de los Tsáchilas, code 23. */
    SANTO_DOMINGO("23", "Santo Domingo de los Tsáchilas"),

    /** Santa Elena, code 24. */
    SANTA_ELENA("24", "Santa Elena"),

    /** Zonas en Estudio, code 90. */
    ZONAS_EN_ESTUDIO("90", "Zonas en Estudio");

    private final String code;
    private final String name;

    /**
     * Constructs a Province enum constant.
     * 
     * @param code the unique code representing the province
     * @param name the name of the province
     */
    BannerStateCode(String code, String name) {
        this.code = code;
        this.name = name;
    }

    /**
     * Retrieves the code associated with this province.
     *
     * @return the province code
     */
    public String getCode() {
        return code;
    }

    /**
     * Retrieves the name of this province.
     *
     * @return the province name
     */
    public String getName() {
        return name;
    }

}
