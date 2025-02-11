package ec.edu.ucuenca.mspasarelapagos.model.enums;

/**
 * Enum representing various locations with their corresponding codes.
 * <p>
 * For some reason the nation is the country and the country is a city... weird
 * </p>
 * 
 */
public enum BannerCountryCode {
    NO_DISPONIBLE("0000", "No Disponible"),
    CUENCA("0101", "Cuenca"),
    GIRON("0102", "Girón"),
    GUALACEO("0103", "Gualaceo"),
    NABON("0104", "Nabón"),
    PAUTE("0105", "Paute"),
    PUCARA("0106", "Pucará"),
    SAN_FERNANDO("0107", "San Fernando"),
    SANTA_ISABEL("0108", "Santa Isabel"),
    SIGSIG("0109", "Sígsig"),
    ONA("0110", "Oña"),
    CHORDELEG("0111", "Chordeleg"),
    EL_PAN("0112", "El Pan"),
    SEVILLA_DE_ORO("0113", "Sevilla de Oro"),
    GUACHAPALA("0114", "Guachapala"),
    CAMILO_PONCE_ENRIQUEZ("0115", "Camilo Ponce Enríquez"),
    GUARANDA("0201", "Guaranda"),
    CHILLANES("0202", "Chillanes"),
    CHIMBO("0203", "Chimbo"),
    ECHEANDIA("0204", "Echeandía"),
    SAN_MIGUEL("0205", "San Miguel"),
    CALUMA("0206", "Caluma"),
    LAS_NAVES("0207", "Las Naves"),
    AZOGUES("0301", "Azogues"),
    BIBLIAN("0302", "Biblián"),
    CANAR("0303", "Cañar"),
    LA_TRONCAL("0304", "La Troncal"),
    EL_TAMBO("0305", "El Tambo"),
    DELEG("0306", "Déleg"),
    SUSCAL("0307", "Suscal"),
    TULCAN("0401", "Tulcán"),
    BOLIVAR("0402", "Bolívar"),
    ESPEJO("0403", "Espejo"),
    MIRA("0404", "Mira"),
    MONTUFAR("0405", "Montúfar"),
    SAN_PEDRO_DE_HUACA("0406", "San Pedro de Huaca"),
    LATACUNGA("0501", "Latacunga"),
    LA_MANA("0502", "La Maná"),
    PANGUA("0503", "Pangua"),
    PUJILI("0504", "Pujilí"),
    SALCEDO("0505", "Salcedo"),
    SAQUISILI("0506", "Saquisilí"),
    SIGCHOS("0507", "Sigchos"),
    RIOBAMBA("0601", "Riobamba"),
    ALAUSI("0602", "Alausí"),
    COLTA("0603", "Colta"),
    CHAMBO("0604", "Chambo"),
    CHUNCHI("0605", "Chunchi"),
    GUAMOTE("0606", "Guamote"),
    GUANO("0607", "Guano"),
    PALLATANGA("0608", "Pallatanga"),
    PENIPE("0609", "Penipe"),
    CUMANDA("0610", "Cumandá"),
    MACHALA("0701", "Machala"),
    ARENILLAS("0702", "Arenillas"),
    ATAHUALPA("0703", "Atahualpa"),
    BALSAS("0704", "Balsas"),
    CHILLA("0705", "Chilla"),
    EL_GUABO("0706", "El Guabo"),
    HUAQUILLAS("0707", "Huaquillas"),
    MARCABELI("0708", "Marcabelí"),
    PASAJE("0709", "Pasaje"),
    PINAS("0710", "Piñas"),
    PORTOVELO("0711", "Portovelo"),
    SANTA_ROSA("0712", "Santa Rosa"),
    ZARUMA("0713", "Zaruma"),
    LAS_LAJAS("0714", "Las Lajas");

    private final String code;
    private final String name;

    BannerCountryCode(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public static BannerCountryCode fromCountry(String country) {
        for (BannerCountryCode countryCode : BannerCountryCode.values()) {
            if (countryCode.getName().equalsIgnoreCase(country)) {
                return countryCode;
            }
        }
        throw new IllegalArgumentException("No enum constant with country: " + country);
    }

}
