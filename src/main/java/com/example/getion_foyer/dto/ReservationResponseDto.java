package com.example.getion_foyer.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.example.getion_foyer.entities.TypeChambre;

import java.util.Date;
import java.util.List;

public class ReservationResponseDto {
    private String idReservation;
    private Date anneeUniversitaire;
    private boolean estValide;
    private Long numeroChambre;
    private TypeChambre typeChambre;
    private String nomBloc;
    private List<String> etudiants;

    public String getIdReservation() {
        return idReservation;
    }

    public void setIdReservation(String idReservation) {
        this.idReservation = idReservation;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public String getNumReservation() {
        return idReservation;
    }

    public Date getAnneeUniversitaire() {
        return anneeUniversitaire;
    }

    public void setAnneeUniversitaire(Date anneeUniversitaire) {
        this.anneeUniversitaire = anneeUniversitaire;
    }

    public boolean isEstValide() {
        return estValide;
    }

    public void setEstValide(boolean estValide) {
        this.estValide = estValide;
    }

    public Long getNumeroChambre() {
        return numeroChambre;
    }

    public void setNumeroChambre(Long numeroChambre) {
        this.numeroChambre = numeroChambre;
    }

    public TypeChambre getTypeChambre() {
        return typeChambre;
    }

    public void setTypeChambre(TypeChambre typeChambre) {
        this.typeChambre = typeChambre;
    }

    public String getNomBloc() {
        return nomBloc;
    }

    public void setNomBloc(String nomBloc) {
        this.nomBloc = nomBloc;
    }

    public List<String> getEtudiants() {
        return etudiants;
    }

    public void setEtudiants(List<String> etudiants) {
        this.etudiants = etudiants;
    }
}
