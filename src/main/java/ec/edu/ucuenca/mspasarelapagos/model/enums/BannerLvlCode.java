package ec.edu.ucuenca.mspasarelapagos.model.enums;

// SORLCUR_LEVL_CODE
public enum BannerLvlCode {
    EC("EC", "Educación Continua"),
    NI("NI", "Nivelación"),
    ID("ID", "Idiomas"),
    VG("VG", "Vanguardia"),
    TECNICATURA_S("54", "Tecnicatura S"),
    TECNOLOGIA_S("55", "Tecnología S."),
    TECNOLOGIA_SU("56", "Tecnología S. U."),
    GRADO("65", "Grado"),
    ESP_TECNOLOGICA("71", "Esp. Tecnológica"),
    MAESTRIA_TECNOLOGICA("72", "Maestría Tecnológica"),
    ESPECIALIZACION("73", "Especialización"),
    MAESTRIA_ACADEMICA("76", "Maestría Académica"),
    ESP_CAMPO_SALUD("77", "Esp. Campo Salud"),
    MAESTRIA_INVESTIGACION("78", "Maestría en Investigación"),
    MAESTRIA_PROFESIONAL("79", "Maestría Profesional"),
    DOCTORADO("84", "Doctorado");

    private final String code;
    private final String description;

    BannerLvlCode(String code, String description) {
        this.code = code;
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public String getDescription() {
        return description;
    }
}
