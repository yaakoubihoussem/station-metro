package fr.iot.stationmeteo.config;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Fournit la date et l'heure courantes, injecte par setter dans HomeController.
 */
public class HorlogeService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    public String maintenant() {
        return LocalDateTime.now().format(FORMAT);
    }
}
