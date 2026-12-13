package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.TypeChambre;
import com.example.getion_foyer.entities.Bloc;
import com.example.getion_foyer.entities.Reservation;
import com.example.getion_foyer.repositories.BlocRepository;
import com.example.getion_foyer.repositories.ChambreRepository;
import com.example.getion_foyer.repositories.ReservationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChambreService implements IChambreService {
    private static final Logger LOGGER = LoggerFactory.getLogger(ChambreService.class);

    private final ChambreRepository repository;
    private final ReservationRepository reservationRepository;
    private final BlocRepository blocRepository;

    public ChambreService(ChambreRepository repository,
                          ReservationRepository reservationRepository,
                          BlocRepository blocRepository) {
        this.repository = repository;
        this.reservationRepository = reservationRepository;
        this.blocRepository = blocRepository;
    }

    @Override
    public List<Chambre> retrieveAllChambres() {
        return repository.findAll();
    }

    @Override
    public Chambre retrieveChambre(Long chambreId) {
        return repository.findById(chambreId).orElse(null);
    }

    @Override
    public Chambre addChambre(Chambre chambre) {
        if (repository.existsByNumeroChambre(chambre.getNumeroChambre())) {
            throw new IllegalStateException(
                    "Une chambre existe déjà avec le numéro " + chambre.getNumeroChambre());
        }
        return repository.save(chambre);
    }

    @Override
    public void removeChambre(Long chambreId) {
        repository.deleteById(chambreId);
    }

    @Override
    public Chambre modifyChambre(Chambre chambre) {
        if (repository.existsByNumeroChambreAndIdChambreNot(
                chambre.getNumeroChambre(), chambre.getIdChambre())) {
            throw new IllegalStateException(
                    "Une chambre existe déjà avec le numéro " + chambre.getNumeroChambre());
        }
        return repository.save(chambre);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresParNomUniversite(String nomUniversite) {
        return repository.findByBloc_Foyer_Universite_NomUniversite(nomUniversite);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresParBlocEtType(long idBloc, TypeChambre typeC) {
        return repository.findChambresByBlocAndType(idBloc, typeC);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresParBlocEtTypeKeywords(long idBloc, TypeChambre typeC) {
        return repository.findByBloc_IdBlocAndTypeC(idBloc, typeC);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> getChambresNonReserveParNomUniversiteEtTypeChambre(
            String nomUniversite, TypeChambre type) {
        return repository.findByBloc_Foyer_Universite_NomUniversiteAndTypeC(nomUniversite, type)
                .stream()
                .filter(chambre -> !aUneReservationValideCetteAnnee(chambre))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Chambre> afficherChambresNonReserveesAnneeUniversitaireActuelle() {
        return repository.findAll().stream()
                .filter(chambre -> chambre.getBloc() != null
                        && chambre.getBloc().getFoyer() != null
                        && chambre.getBloc().getFoyer().getUniversite() != null)
                .filter(chambre -> !aUneReservationValideCetteAnnee(chambre))
                .toList();
    }

    @Scheduled(
            cron = "${foyer.scheduler.cron:0 0 0 * * *}",
            zone = "${foyer.scheduler.zone:Europe/Paris}")
    public void afficherChambresNonReserveesPourToutesLesUniversites() {
        List<Long> numeros = afficherChambresNonReserveesAnneeUniversitaireActuelle()
                .stream()
                .map(Chambre::getNumeroChambre)
                .toList();
        LOGGER.info("Chambres non réservées pour l'année universitaire actuelle : {}", numeros);
    }

    @Scheduled(cron = "0 * * * * *", zone = "${foyer.scheduler.zone:Europe/Paris}")
    @Transactional(readOnly = true)
    public void listeChambresParBloc() {
        List<Bloc> blocs = blocRepository.findAll();
        Map<Long, List<Chambre>> chambresParBloc = repository.findAll().stream()
                .filter(chambre -> chambre.getBloc() != null)
                .collect(Collectors.groupingBy(chambre -> chambre.getBloc().getIdBloc()));

        for (Bloc bloc : blocs) {
            LOGGER.info("Bloc => {} ayant une capacité {}", bloc.getNomBloc(), bloc.getCapaciteBloc());
            List<Chambre> chambres = chambresParBloc.getOrDefault(bloc.getIdBloc(), List.of());
            if (chambres.isEmpty()) {
                LOGGER.info("Pas de chambre disponible dans ce bloc");
            } else {
                LOGGER.info("La liste des chambres pour ce bloc:");
                for (Chambre chambre : chambres) {
                    LOGGER.info("NumChambre: {} type: {}", chambre.getNumeroChambre(), chambre.getTypeC());
                }
            }
            LOGGER.info("********************");
        }
    }

    @Scheduled(fixedRate = 300_000)
    @Transactional(readOnly = true)
    public void pourcentageChambreParTypeChambre() {
        List<Chambre> chambres = repository.findAll();
        int nombreTotal = chambres.size();
        LOGGER.info("Nombre total des chambre: {}", nombreTotal);

        for (TypeChambre type : TypeChambre.values()) {
            long nombreParType = chambres.stream()
                    .filter(chambre -> chambre.getTypeC() == type)
                    .count();
            double pourcentage = nombreTotal == 0
                    ? 0.0
                    : nombreParType * 100.0 / nombreTotal;
            LOGGER.info("Le pourcentage des chambres pour le type {} est égale à {}",
                    type, pourcentage);
        }
    }

    @Scheduled(fixedRate = 300_000)
    @Transactional(readOnly = true)
    public void nbPlacesDisponibleParChambreAnneeEnCours() {
        List<Chambre> chambres = repository.findAll();
        for (Chambre chambre : chambres) {
            int capacite = capacite(chambre.getTypeC());
            int placesOccupees = reservationRepository
                    .findByChambre_IdChambreAndAnneeUniversitaireBetweenAndEstValideTrue(
                            chambre.getIdChambre(),
                            AnneeUniversitaireUtils.debutAnneeUniversitaireActuelle(),
                            AnneeUniversitaireUtils.finAnneeUniversitaireActuelle())
                    .stream()
                    .mapToInt(reservation -> reservation.getEtudiants().size())
                    .sum();
            int placesDisponibles = Math.max(0, capacite - placesOccupees);
            if (placesDisponibles == 0) {
                LOGGER.info("La chambre {} {} est complète",
                        chambre.getTypeC(), chambre.getNumeroChambre());
            } else {
                LOGGER.info("Le nombre de place disponible pour la chambre {} {} est {}",
                        chambre.getTypeC(), chambre.getNumeroChambre(), placesDisponibles);
            }
        }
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

    private boolean aUneReservationValideCetteAnnee(Chambre chambre) {
        return !reservationRepository
                .findByChambre_IdChambreAndAnneeUniversitaireBetweenAndEstValideTrue(
                        chambre.getIdChambre(),
                        AnneeUniversitaireUtils.debutAnneeUniversitaireActuelle(),
                        AnneeUniversitaireUtils.finAnneeUniversitaireActuelle())
                .isEmpty();
    }
}
