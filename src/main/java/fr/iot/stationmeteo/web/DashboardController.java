package fr.iot.stationmeteo.web;

import fr.iot.stationmeteo.model.Capteur;
import fr.iot.stationmeteo.model.Mesure;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Etape 5 (facultative) : dashboard temps reel.
 */
@Controller
public class DashboardController {

    private final CapteurRepository capteurRepository;
    private final MesureRepository mesureRepository;

    public DashboardController(CapteurRepository capteurRepository, MesureRepository mesureRepository) {
        this.capteurRepository = capteurRepository;
        this.mesureRepository = mesureRepository;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<Capteur, Mesure> dernieres = new LinkedHashMap<>();
        for (Capteur capteur : capteurRepository.findByActifTrue()) {
            dernieres.put(capteur, mesureRepository.findFirstByCapteurIdOrderByHorodatageDesc(capteur.getId()));
        }
        // Points de depart du graphique, du plus ancien au plus recent
        List<Map<String, Object>> recentes = new ArrayList<>();
        for (Mesure m : mesureRepository.findTop20ByOrderByHorodatageDesc()) {
            recentes.add(Map.of(
                    "capteurId", m.getCapteur().getId(),
                    "horodatage", m.getHorodatage().toString(),
                    "temperature", m.getTemperature(),
                    "humidite", m.getHumidite()));
        }
        Collections.reverse(recentes);

        model.addAttribute("dernieres", dernieres);
        model.addAttribute("recentes", recentes);
        return "dashboard";
    }
}
