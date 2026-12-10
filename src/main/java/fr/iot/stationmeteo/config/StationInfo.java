package fr.iot.stationmeteo.config;

/**
 * Informations de la station, declarees comme bean dans StationConfig
 * et injectees par constructeur dans HomeController.
 */
public class StationInfo {

    private final String nom;
    private final String version;
    private final String message;

    public StationInfo(String nom, String version, String message) {
        this.nom = nom;
        this.version = version;
        this.message = message;
    }

    public String getNom() { return nom; }
    public String getVersion() { return version; }
    public String getMessage() { return message; }
}
