package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.TypeChambre;

import java.util.List;

public interface IChambreService {
    List<Chambre> retrieveAllChambres();

    Chambre retrieveChambre(Long chambreId);

    Chambre addChambre(Chambre chambre);

    void removeChambre(Long chambreId);

    Chambre modifyChambre(Chambre chambre);

    List<Chambre> getChambresParNomUniversite(String nomUniversite);

    List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC);

    List<Chambre> getChambresParBlocEtTypeKeywords(long idBloc, TypeChambre typeC);

    List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type);

    List<Chambre> afficherChambresNonReserveesAnneeUniversitaireActuelle();
}
