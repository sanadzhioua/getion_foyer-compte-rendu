package com.example.getion_foyer.repositories;

import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.TypeChambre;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ChambreRepository extends JpaRepository<Chambre, Long> {
    List<Chambre> findByNumeroChambreIn(List<Long> numerosChambre);

    boolean existsByNumeroChambre(long numeroChambre);

    boolean existsByNumeroChambreAndIdChambreNot(long numeroChambre, long idChambre);

    List<Chambre> findByBloc_IdBlocOrderByIdChambreAsc(long idBloc);

    List<Chambre> findByBloc_IdBlocAndTypeC(long idBloc, TypeChambre typeC);

    List<Chambre> findByBloc_Foyer_Universite_NomUniversiteAndTypeC(
            String nomUniversite, TypeChambre typeC);

    List<Chambre> findByBloc_Foyer_Universite_NomUniversite(String nomUniversite);

    @Query("select c from Chambre c where c.bloc.idBloc = :idBloc and c.typeC = :typeC")
    List<Chambre> findChambresByBlocAndType(
            @Param("idBloc") long idBloc, @Param("typeC") TypeChambre typeC);

}
