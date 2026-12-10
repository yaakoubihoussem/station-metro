package fr.iot.stationmeteo.repository;

import fr.iot.stationmeteo.model.Mesure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface MesureRepository extends JpaRepository<Mesure, Long> {

    /** Mesures de tous les capteurs depuis une date, les plus recentes d'abord. */
    @Query("SELECT m FROM Mesure m WHERE m.horodatage >= :debut ORDER BY m.horodatage DESC")
    Page<Mesure> findDepuis(@Param("debut") LocalDateTime debut, Pageable pageable);

    /** Mesures d'un capteur depuis une date, les plus recentes d'abord. */
    @Query("SELECT m FROM Mesure m WHERE m.capteur.id = :capteurId AND m.horodatage >= :debut ORDER BY m.horodatage DESC")
    Page<Mesure> findParCapteurDepuis(@Param("capteurId") String capteurId,
                                      @Param("debut") LocalDateTime debut,
                                      Pageable pageable);

    /** Derniere mesure d'un capteur (cartes du dashboard). */
    Mesure findFirstByCapteurIdOrderByHorodatageDesc(String capteurId);

    /** Derniere mesure recue, tous capteurs confondus (page d'accueil). */
    Mesure findFirstByOrderByHorodatageDesc();

    /** Dernieres mesures pour initialiser le graphique du dashboard. */
    List<Mesure> findTop20ByOrderByHorodatageDesc();

    @Transactional
    void deleteByCapteurId(String capteurId);
}
