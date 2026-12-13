package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Foyer;

import java.util.List;

public interface IFoyerService {
    List<Foyer> retrieveAllFoyers();

    Foyer retrieveFoyer(Long foyerId);

    Foyer addFoyer(Foyer foyer);

    void removeFoyer(Long foyerId);

    Foyer modifyFoyer(Foyer foyer);

    Foyer ajouterFoyerEtAffecterAUniversite(Foyer foyer, long idUniversite);
}
