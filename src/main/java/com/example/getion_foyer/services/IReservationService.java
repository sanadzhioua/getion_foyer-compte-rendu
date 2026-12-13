package com.example.getion_foyer.services;

import com.example.getion_foyer.dto.ReservationResponseDto;
import com.example.getion_foyer.entities.Reservation;

import java.util.Date;
import java.util.List;

public interface IReservationService {
    List<ReservationResponseDto> retrieveAllReservations();

    List<ReservationResponseDto> retrieveReservationsByStudent(long cinEtudiant);

    Reservation retrieveReservation(String reservationId);

    Reservation addReservation(Reservation reservation);

    void removeReservation(String reservationId);

    Reservation modifyReservation(Reservation reservation);

    Reservation ajouterReservation(long idBloc, long cinEtudiant);

    Reservation annulerReservation(long cinEtudiant);

    List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversitaire, String nomUniversite);
}
