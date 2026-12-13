package com.example.getion_foyer.repositories;

import com.example.getion_foyer.entities.Reservation;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, String> {
    @EntityGraph(attributePaths = {"chambre", "etudiants.anneesUniversitairesReservees"})
    List<Reservation> findByChambre_IdChambreAndAnneeUniversitaireBetween(
            long idChambre, Date debut, Date fin);

    List<Reservation> findByChambre_IdChambreAndAnneeUniversitaireBetweenAndEstValideTrue(
            long idChambre, Date debut, Date fin);

    @EntityGraph(attributePaths = {"chambre", "etudiants.anneesUniversitairesReservees"})
    Optional<Reservation> findByEtudiants_CinAndEstValideTrueAndAnneeUniversitaireBetween(
            long cin, Date debut, Date fin);

    List<Reservation> findByEtudiants_Cin(long cin);

    @EntityGraph(attributePaths = {"chambre", "etudiants.anneesUniversitairesReservees"})
    List<Reservation> findByAnneeUniversitaireBetweenAndChambre_Bloc_Foyer_Universite_NomUniversite(
            Date debut, Date fin, String nomUniversite);
}
