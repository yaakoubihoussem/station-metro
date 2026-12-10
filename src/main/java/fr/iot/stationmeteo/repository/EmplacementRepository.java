package fr.iot.stationmeteo.repository;

import fr.iot.stationmeteo.model.Emplacement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmplacementRepository extends JpaRepository<Emplacement, Long> {
}
