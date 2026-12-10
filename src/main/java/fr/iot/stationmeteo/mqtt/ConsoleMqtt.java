package fr.iot.stationmeteo.mqtt;

import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Garde en memoire les dernieres trames brutes recues (ecran 3).
 */
@Component
public class ConsoleMqtt {

    private static final int TAILLE_MAX = 100;
    private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("HH:mm:ss");

    private final LinkedList<String> lignes = new LinkedList<>();
    private volatile boolean connecte = false;

    public boolean isConnecte() { return connecte; }
    public void setConnecte(boolean connecte) { this.connecte = connecte; }

    /** Ajoute une trame et renvoie la ligne affichee. */
    public synchronized String ajouter(String topic, String payload) {
        String ligne = "[MQTT RECU] " + LocalTime.now().format(HEURE) + " -> Topic: " + topic
                + "\n    Payload: " + payload;
        lignes.addFirst(ligne);
        if (lignes.size() > TAILLE_MAX) {
            lignes.removeLast();
        }
        return ligne;
    }

    public synchronized List<String> lignes() {
        return new ArrayList<>(lignes);
    }

    public synchronized void effacer() {
        lignes.clear();
    }
}
