package fr.iot.stationmeteo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.time.LocalDateTime;

@Entity
public class Mesure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime horodatage;

    private Double temperature;

    private Double humidite;

    @ManyToOne
    @JoinColumn(name = "capteur_id")
    private Capteur capteur;

    public Mesure() {
    }

    public Mesure(Capteur capteur, Double temperature, Double humidite) {
        this.capteur = capteur;
        this.temperature = temperature;
        this.humidite = humidite;
        this.horodatage = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public LocalDateTime getHorodatage() { return horodatage; }
    public Double getTemperature() { return temperature; }
    public Double getHumidite() { return humidite; }
    public Capteur getCapteur() { return capteur; }
}
