package fr.iot.stationmeteo.mqtt;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.iot.stationmeteo.model.Capteur;
import fr.iot.stationmeteo.model.Mesure;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * Traite chaque trame MQTT : trace en console, persistance (etape 4)
 * et envoi au dashboard via WebSocket (etape 5).
 */
@Service
public class TelemesureService {

    private static final Logger log = LoggerFactory.getLogger(TelemesureService.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final CapteurRepository capteurRepository;
    private final MesureRepository mesureRepository;
    private final ConsoleMqtt consoleMqtt;
    private final SimpMessagingTemplate websocket;

    public TelemesureService(CapteurRepository capteurRepository, MesureRepository mesureRepository,
                             ConsoleMqtt consoleMqtt, SimpMessagingTemplate websocket) {
        this.capteurRepository = capteurRepository;
        this.mesureRepository = mesureRepository;
        this.consoleMqtt = consoleMqtt;
        this.websocket = websocket;
    }

    public void traiter(String topic, String payload) {
        log.info("[MQTT RECU] topic={} payload={}", topic, payload);
        websocket.convertAndSend("/topic/console", consoleMqtt.ajouter(topic, payload));

        try {
            JsonNode json = objectMapper.readTree(payload);
            String sensorId = json.get("sensorId").asText();
            double temperature = json.get("temperature").asDouble();
            double humidite = json.get("humidity").asDouble();

            Capteur capteur = capteurRepository.findById(sensorId).orElse(null);
            if (capteur == null || !capteur.isActif()) {
                log.warn("Capteur {} inconnu ou inactif : mesure ignoree", sensorId);
                return;
            }

            Mesure mesure = mesureRepository.save(new Mesure(capteur, temperature, humidite));
            log.info("Mesure enregistree pour {} : {} C, {} %", sensorId, temperature, humidite);

            websocket.convertAndSend("/topic/mesures", Map.of(
                    "capteurId", sensorId,
                    "horodatage", mesure.getHorodatage().toString(),
                    "temperature", temperature,
                    "humidite", humidite));
        } catch (Exception e) {
            log.warn("Trame invalide ignoree ({}) : {}", e.getMessage(), payload);
        }
    }
}
