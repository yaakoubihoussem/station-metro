package fr.iot.stationmeteo.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Entity
public class Capteur {

    /** Code metier saisi par l'operateur (ex. C01). */
    @Id
    @NotBlank(message = "L'identifiant est obligatoire")
    @Pattern(regexp = "^([A-Z][0-9]{2,})?$", message = "Format attendu : une lettre majuscule suivie de chiffres (ex. C01)")
    private String id;

    @NotBlank(message = "Le nom est obligatoire")
    @Size(max = 50, message = "Le nom ne doit pas dépasser 50 caractères")
    private String nom;

    @NotBlank(message = "Le type est obligatoire")
    private String type;

    private boolean actif = true;

    @NotNull(message = "L'emplacement est obligatoire")
    @ManyToOne
    @JoinColumn(name = "emplacement_id")
    private Emplacement emplacement;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isActif() { return actif; }
    public void setActif(boolean actif) { this.actif = actif; }
    public Emplacement getEmplacement() { return emplacement; }
    public void setEmplacement(Emplacement emplacement) { this.emplacement = emplacement; }
}
