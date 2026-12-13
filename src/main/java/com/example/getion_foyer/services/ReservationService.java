package com.example.getion_foyer.services;

import com.example.getion_foyer.dto.ReservationResponseDto;
import com.example.getion_foyer.entities.Bloc;
import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.Etudiant;
import com.example.getion_foyer.entities.Reservation;
import com.example.getion_foyer.entities.TypeChambre;
import com.example.getion_foyer.mappers.ReservationMapper;
import com.example.getion_foyer.repositories.BlocRepository;
import com.example.getion_foyer.repositories.ChambreRepository;
import com.example.getion_foyer.repositories.EtudiantRepository;
import com.example.getion_foyer.repositories.ReservationRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService implements IReservationService {
    private final ReservationRepository repository;
    private final BlocRepository blocRepository;
    private final ChambreRepository chambreRepository;
    private final EtudiantRepository etudiantRepository;
    private final ReservationMapper reservationMapper;

    public ReservationService(ReservationRepository repository, BlocRepository blocRepository,
                              ChambreRepository chambreRepository,
                              EtudiantRepository etudiantRepository,
                              ReservationMapper reservationMapper) {
        this.repository = repository;
        this.blocRepository = blocRepository;
        this.chambreRepository = chambreRepository;
        this.etudiantRepository = etudiantRepository;
        this.reservationMapper = reservationMapper;
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> retrieveAllReservations() {
        return repository.findAll().stream()
                .map(reservationMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationResponseDto> retrieveReservationsByStudent(long cinEtudiant) {
        return repository.findByEtudiants_Cin(cinEtudiant).stream()
                .map(reservationMapper::toResponseDto)
                .toList();
    }

    @Override
    public Reservation retrieveReservation(String reservationId) {
        return repository.findById(reservationId).orElse(null);
    }

    @Override
    public Reservation addReservation(Reservation reservation) {
        return repository.save(reservation);
    }

    @Override
    public void removeReservation(String reservationId) {
        repository.deleteById(reservationId);
    }

    @Override
    public Reservation modifyReservation(Reservation reservation) {
        return repository.save(reservation);
    }

    @Override
    @Transactional
    public Reservation ajouterReservation(long idBloc, long cinEtudiant) {
        Bloc bloc = blocRepository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun bloc trouvé avec l'identifiant " + idBloc));
        Etudiant etudiant = etudiantRepository.findByCin(cinEtudiant)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun étudiant trouvé avec le CIN " + cinEtudiant));

        Date debutAnnee = AnneeUniversitaireUtils.debutAnneeUniversitaireActuelle();
        Date finAnnee = AnneeUniversitaireUtils.finAnneeUniversitaireActuelle();
        String anneeUniversitaire = AnneeUniversitaireUtils.identifiantAnneeUniversitaireActuelle();
        if (etudiant.getAnneesUniversitairesReservees().contains(anneeUniversitaire)) {
            throw new IllegalStateException(
                    "L'étudiant a déjà effectué une réservation pour l'année universitaire "
                            + anneeUniversitaire);
        }
        if (repository.findByEtudiants_CinAndEstValideTrueAndAnneeUniversitaireBetween(
                cinEtudiant, debutAnnee, finAnnee).isPresent()) {
            throw new IllegalStateException(
                    "L'étudiant possède déjà une réservation valide pour cette année universitaire");
        }

        List<Chambre> chambres = chambreRepository.findByBloc_IdBlocOrderByIdChambreAsc(idBloc);
        for (Chambre chambre : chambres) {
            List<Reservation> reservations = repository
                    .findByChambre_IdChambreAndAnneeUniversitaireBetween(
                            chambre.getIdChambre(), debutAnnee, finAnnee);
            int capaciteChambre = capacite(chambre.getTypeC());
            int placesOccupees = reservations.stream()
                    .filter(Reservation::isEstValide)
                    .mapToInt(reservation -> reservation.getEtudiants().size())
                    .sum();
            if (placesOccupees >= capaciteChambre) {
                continue;
            }
            Optional<Reservation> reservationValide = reservations.stream()
                    .filter(Reservation::isEstValide)
                    .filter(reservation -> reservation.getEtudiants().size() < capaciteChambre)
                    .findFirst();
            if (reservationValide.isPresent()) {
                Reservation reservation = reservationValide.get();
                reservation.addEtudiant(etudiant);
                etudiant.getAnneesUniversitairesReservees().add(anneeUniversitaire);
                return repository.save(reservation);
            }

            String idReservation = chambre.getNumeroChambre() + "-" + bloc.getNomBloc()
                    + "-" + anneeUniversitaire;
            Reservation reservation = repository.findById(idReservation).orElseGet(Reservation::new);
            reservation.setIdReservation(idReservation);
            reservation.setAnneeUniversitaire(debutAnnee);
            reservation.setEstValide(true);
            reservation.setChambre(chambre);
            reservation.addEtudiant(etudiant);
            etudiant.getAnneesUniversitairesReservees().add(anneeUniversitaire);
            Reservation savedReservation = repository.save(reservation);
            chambre.getReservations().add(savedReservation);
            return savedReservation;
        }

        throw new IllegalStateException(
                "Aucune place disponible dans les chambres du bloc " + bloc.getNomBloc());
    }

    @Override
    @Transactional
    public Reservation annulerReservation(long cinEtudiant) {
        Date debutAnnee = AnneeUniversitaireUtils.debutAnneeUniversitaireActuelle();
        Date finAnnee = AnneeUniversitaireUtils.finAnneeUniversitaireActuelle();
        Reservation reservation = repository
                .findByEtudiants_CinAndEstValideTrueAndAnneeUniversitaireBetween(
                        cinEtudiant, debutAnnee, finAnnee)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune réservation valide trouvée pour le CIN " + cinEtudiant));
        Etudiant etudiant = reservation.getEtudiants().stream()
                .filter(candidate -> candidate.getCin() == cinEtudiant)
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun étudiant associé à la réservation pour le CIN " + cinEtudiant));

        reservation.removeEtudiant(etudiant);
        if (reservation.getEtudiants().isEmpty()) {
            Chambre chambre = reservation.getChambre();
            reservation.setEstValide(false);
            reservation.setChambre(null);
            if (chambre != null) {
                chambre.getReservations().remove(reservation);
            }
        }
        return repository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getReservationParAnneeUniversitaireEtNomUniversite(
            Date anneeUniversitaire, String nomUniversite) {
        Date debutAnnee = AnneeUniversitaireUtils.debutAnneeUniversitaire(anneeUniversitaire);
        Date finAnnee = AnneeUniversitaireUtils.finAnneeUniversitaire(anneeUniversitaire);
        return repository.findByAnneeUniversitaireBetweenAndChambre_Bloc_Foyer_Universite_NomUniversite(
                debutAnnee, finAnnee, nomUniversite);
    }

    private int capacite(TypeChambre typeChambre) {
        if (typeChambre == null) {
            throw new IllegalStateException("Le type de la chambre doit être renseigné");
        }
        return switch (typeChambre) {
            case SIMPLE -> 1;
            case DOUBLE -> 2;
            case TRIPLE -> 3;
        };
    }
}
