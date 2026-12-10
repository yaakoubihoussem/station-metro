package fr.iot.stationmeteo.web;

import fr.iot.stationmeteo.mqtt.ConsoleMqtt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ConsoleController {

    private final ConsoleMqtt consoleMqtt;
    private final String topic;

    public ConsoleController(ConsoleMqtt consoleMqtt, @Value("${mqtt.topic}") String topic) {
        this.consoleMqtt = consoleMqtt;
        this.topic = topic;
    }

    @GetMapping("/console")
    public String console(Model model) {
        model.addAttribute("topic", topic);
        model.addAttribute("connecte", consoleMqtt.isConnecte());
        model.addAttribute("lignes", consoleMqtt.lignes());
        return "console";
    }

    @PostMapping("/console/effacer")
    public String effacer() {
        consoleMqtt.effacer();
        return "redirect:/console";
    }
}
