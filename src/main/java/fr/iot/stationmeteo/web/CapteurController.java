package fr.iot.stationmeteo.web;

import fr.iot.stationmeteo.model.Capteur;
import fr.iot.stationmeteo.repository.CapteurRepository;
import fr.iot.stationmeteo.repository.EmplacementRepository;
import fr.iot.stationmeteo.repository.MesureRepository;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/capteurs")
public class CapteurController {

    private final CapteurRepository capteurRepository;
    private final EmplacementRepository emplacementRepository;
    private final MesureRepository mesureRepository;

    public CapteurController(CapteurRepository capteurRepository, EmplacementRepository emplacementRepository,
                             MesureRepository mesureRepository) {
        this.capteurRepository = capteurRepository;
        this.emplacementRepository = emplacementRepository;
        this.mesureRepository = mesureRepository;
    }

    @GetMapping
    public String liste(Model model) {
        model.addAttribute("capteurs", capteurRepository.findAll());
        return "capteurs/liste";
    }

    @GetMapping("/nouveau")
    public String nouveau(Model model) {
        return formulaire(model, new Capteur(), false);
    }

    @PostMapping("/nouveau")
    public String creer(@Valid @ModelAttribute("capteur") Capteur capteur, BindingResult erreurs, Model model) {
        if (!erreurs.hasFieldErrors("id") && capteurRepository.existsById(capteur.getId())) {
            erreurs.rejectValue("id", "duplique", "Un capteur avec cet identifiant existe déjà");
        }
        if (erreurs.hasErrors()) {
            return formulaire(model, capteur, false);
        }
        capteurRepository.save(capteur);
        return "redirect:/capteurs";
    }

    @GetMapping("/{id}/modifier")
    public String modifier(@PathVariable String id, Model model) {
        Capteur capteur = capteurRepository.findById(id).orElseThrow();
        return formulaire(model, capteur, true);
    }

    @PostMapping("/{id}/modifier")
    public String enregistrer(@PathVariable String id, @Valid @ModelAttribute("capteur") Capteur capteur,
                              BindingResult erreurs, Model model) {
        capteur.setId(id);
        if (erreurs.hasErrors()) {
            return formulaire(model, capteur, true);
        }
        capteurRepository.save(capteur);
        return "redirect:/capteurs";
    }

    @PostMapping("/{id}/supprimer")
    public String supprimer(@PathVariable String id) {
        mesureRepository.deleteByCapteurId(id);
        capteurRepository.deleteById(id);
        return "redirect:/capteurs";
    }

    private String formulaire(Model model, Capteur capteur, boolean edition) {
        model.addAttribute("capteur", capteur);
        model.addAttribute("edition", edition);
        model.addAttribute("emplacements", emplacementRepository.findAll());
        return "capteurs/formulaire";
    }
}
