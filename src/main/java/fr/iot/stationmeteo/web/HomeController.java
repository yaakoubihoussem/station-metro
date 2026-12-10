package fr.iot.stationmeteo.web;

import fr.iot.stationmeteo.config.HorlogeService;
import fr.iot.stationmeteo.config.StationInfo;
import fr.iot.stationmeteo.mqtt.ConsoleMqtt;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private static final Logger log = LoggerFactory.getLogger(HomeController.class);

    private final StationInfo stationInfo;
    private final CapteurRepository capteurRepository;
    private final ConsoleMqtt consoleMqtt;
    private final MesureRepository mesureRepository;
    private HorlogeService horlogeService;

    /** Injection par constructeur. */
    public HomeController(StationInfo stationInfo, CapteurRepository capteurRepository, ConsoleMqtt consoleMqtt,
                          MesureRepository mesureRepository) {
        this.stationInfo = stationInfo;
        this.capteurRepository = capteurRepository;
        this.consoleMqtt = consoleMqtt;
        this.mesureRepository = mesureRepository;
        log.info("StationInfo injecte par constructeur dans HomeController");
    }

    /** Injection par setter. */
    @Autowired
    public void setHorlogeService(HorlogeService horlogeService) {
        this.horlogeService = horlogeService;
        log.info("HorlogeService injecte par setter dans HomeController");
    }

    @GetMapping("/")
    public String accueil(Model model) {
        model.addAttribute("station", stationInfo);
        model.addAttribute("maintenant", horlogeService.maintenant());
        model.addAttribute("brokerConnecte", consoleMqtt.isConnecte());
        model.addAttribute("capteursActifs", capteurRepository.countByActifTrue());
        model.addAttribute("capteursTotal", capteurRepository.count());
        model.addAttribute("mesuresTotal", mesureRepository.count());
        model.addAttribute("derniereMesure", mesureRepository.findFirstByOrderByHorodatageDesc());
        return "index";
    }
}
