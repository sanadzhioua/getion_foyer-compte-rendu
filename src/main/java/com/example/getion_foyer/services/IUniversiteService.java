package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Universite;

import java.util.List;

public interface IUniversiteService {
    List<Universite> retrieveAllUniversites();

    Universite retrieveUniversite(Long universiteId);

    Universite addUniversite(Universite universite);

    void removeUniversite(Long universiteId);

    Universite modifyUniversite(Universite universite);

    Universite affecterFoyerAUniversite(long idFoyer, String nomUniversite);

    Universite desaffecterFoyerDeUniversite(String nomUniversite);

    Universite desaffecterFoyerAUniversite(long idUniversite);
}
