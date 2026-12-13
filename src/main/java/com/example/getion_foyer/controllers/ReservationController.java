package com.example.getion_foyer.controllers;

import com.example.getion_foyer.dto.ReservationResponseDto;
import com.example.getion_foyer.entities.Reservation;
import com.example.getion_foyer.services.IReservationService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Date;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
public class ReservationController {
    @Autowired
    private IReservationService reservationService;

    // GET http://localhost:8081/retrieve-all-reservations
    @RequestMapping(value = "/retrieve-all-reservations", method = RequestMethod.GET)
    public List<ReservationResponseDto> getReservations() {
        return reservationService.retrieveAllReservations();
    }

    @GetMapping("/reservations/etudiant/{cinEtudiant}")
    public List<ReservationResponseDto> getReservationsByStudent(
            @PathVariable long cinEtudiant) {
        return reservationService.retrieveReservationsByStudent(cinEtudiant);
    }

    // GET http://localhost:8081/retrieve-reservation/{reservation-id}
    @RequestMapping(value = "/retrieve-reservation/{reservation-id}", method = RequestMethod.GET)
    public Reservation retrieveReservation(@PathVariable("reservation-id") String reservationId) {
        return reservationService.retrieveReservation(reservationId);
    }

    // POST http://localhost:8081/add-reservation
    @RequestMapping(value = "/add-reservation", method = RequestMethod.POST)
    public Reservation addReservation(@RequestBody Reservation reservation) {
        return reservationService.addReservation(reservation);
    }

    // DELETE http://localhost:8081/remove-reservation/{reservation-id}
    @RequestMapping(value = "/remove-reservation/{reservation-id}", method = RequestMethod.DELETE)
    public void removeReservation(@PathVariable("reservation-id") String reservationId) {
        reservationService.removeReservation(reservationId);
    }

    // PUT http://localhost:8081/modify-reservation
    @RequestMapping(value = "/modify-reservation", method = RequestMethod.PUT)
    public Reservation modifyReservation(@RequestBody Reservation reservation) {
        return reservationService.modifyReservation(reservation);
    }

    @PostMapping("/ajouter-reservation")
    public Reservation ajouterReservation(
            @RequestParam long idBloc, @RequestParam long cinEtudiant) {
        return reservationService.ajouterReservation(idBloc, cinEtudiant);
    }

    @PutMapping("/annuler-reservation")
    public Reservation annulerReservation(@RequestParam long cinEtudiant) {
        return reservationService.annulerReservation(cinEtudiant);
    }

    @GetMapping("/par-annee-et-universite")
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            @Parameter(schema = @Schema(type = "string", format = "date", example = "2026-10-01"))
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date anneeUniversitaire,
            @RequestParam String nomUniversite) {
        return reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                anneeUniversitaire, nomUniversite);
    }
}
