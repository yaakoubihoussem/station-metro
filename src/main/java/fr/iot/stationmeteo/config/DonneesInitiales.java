package fr.iot.stationmeteo.config;

import fr.iot.stationmeteo.model.Emplacement;
import fr.iot.stationmeteo.repository.EmplacementRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Cree les emplacements de depart si la base est vide.
 */
@Component
public class DonneesInitiales implements CommandLineRunner {

    private final EmplacementRepository emplacementRepository;

    public DonneesInitiales(EmplacementRepository emplacementRepository) {
        this.emplacementRepository = emplacementRepository;
    }

    @Override
    public void run(String... args) {
        if (emplacementRepository.count() == 0) {
            emplacementRepository.save(new Emplacement("Serre A1", "Serre de culture principale"));
            emplacementRepository.save(new Emplacement("Toit Bât. B", "Toit du batiment B, exterieur"));
        }
    }
}
