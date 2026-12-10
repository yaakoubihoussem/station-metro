package fr.iot.stationmeteo.web;

import fr.iot.stationmeteo.model.Mesure;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
public class HistoriqueController {

    private static final int TAILLE_PAGE = 10;

    private final MesureRepository mesureRepository;
    private final CapteurRepository capteurRepository;

    public HistoriqueController(MesureRepository mesureRepository, CapteurRepository capteurRepository) {
        this.mesureRepository = mesureRepository;
        this.capteurRepository = capteurRepository;
    }

    @GetMapping("/historique")
    public String historique(@RequestParam(defaultValue = "") String capteur,
                             @RequestParam(defaultValue = "tout") String periode,
                             @RequestParam(defaultValue = "0") int page,
                             Model model) {
        LocalDateTime debut = switch (periode) {
            case "jour" -> LocalDate.now().atStartOfDay();
            case "semaine" -> LocalDateTime.now().minusDays(7);
            default -> LocalDateTime.of(2000, 1, 1, 0, 0);
        };
        PageRequest pageRequest = PageRequest.of(Math.max(page, 0), TAILLE_PAGE);
        Page<Mesure> mesures = capteur.isBlank()
                ? mesureRepository.findDepuis(debut, pageRequest)
                : mesureRepository.findParCapteurDepuis(capteur, debut, pageRequest);

        model.addAttribute("mesures", mesures);
        model.addAttribute("capteurs", capteurRepository.findAll());
        model.addAttribute("capteur", capteur);
        model.addAttribute("periode", periode);
        return "historique";
    }
}
