package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Etudiant;

import java.util.Date;
import java.util.List;

public interface IEtudiantService {
    List<Etudiant> retrieveAllEtudiants();

    Etudiant retrieveEtudiant(Long etudiantId);

    List<Etudiant> retrieveEtudiantsByDateNaissance(Date debut, Date fin);

    Etudiant addEtudiant(Etudiant etudiant);

    List<Etudiant> addEtudiants(List<Etudiant> etudiants);

    void removeEtudiant(Long etudiantId);

    Etudiant modifyEtudiant(Etudiant etudiant);
}
