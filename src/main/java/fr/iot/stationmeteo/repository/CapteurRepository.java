package fr.iot.stationmeteo.repository;

import fr.iot.stationmeteo.model.Capteur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CapteurRepository extends JpaRepository<Capteur, String> {

    long countByActifTrue();

    List<Capteur> findByActifTrue();
}
