package com.example.getion_foyer;

import com.example.getion_foyer.entities.Bloc;
import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.Etudiant;
import com.example.getion_foyer.entities.Foyer;
import com.example.getion_foyer.entities.Reservation;
import com.example.getion_foyer.entities.TypeChambre;
import com.example.getion_foyer.entities.Universite;
import com.example.getion_foyer.repositories.BlocRepository;
import com.example.getion_foyer.repositories.ChambreRepository;
import com.example.getion_foyer.repositories.EtudiantRepository;
import com.example.getion_foyer.repositories.UniversiteRepository;
import com.example.getion_foyer.services.ChambreService;
import com.example.getion_foyer.services.FoyerService;
import com.example.getion_foyer.services.ReservationService;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ReservationServiceTests {
    @Autowired
    private BlocRepository blocRepository;
    @Autowired
    private ChambreRepository chambreRepository;
    @Autowired
    private EtudiantRepository etudiantRepository;
    @Autowired
    private UniversiteRepository universiteRepository;
    @Autowired
    private ReservationService reservationService;
    @Autowired
    private ChambreService chambreService;
    @Autowired
    private FoyerService foyerService;
    @Autowired
    private EntityManager entityManager;
    @Autowired
    private MockMvc mockMvc;

    @Test
    void reservationRespecteLaCapaciteEtAnnulationLibereLaChambre() {
        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocTest");
        blocRepository.save(bloc);

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(901);
        chambre.setTypeC(TypeChambre.DOUBLE);
        chambre.setBloc(bloc);
        chambreRepository.save(chambre);

        Etudiant premier = creerEtudiant(901001);
        Etudiant second = creerEtudiant(901002);
        Etudiant troisieme = creerEtudiant(901003);

        Reservation reservation = reservationService.ajouterReservation(
                bloc.getIdBloc(), premier.getCin());
        assertTrue(reservation.isEstValide());
        assertEquals(1, reservation.getEtudiants().size());

        Reservation partagee = reservationService.ajouterReservation(
                bloc.getIdBloc(), second.getCin());
        assertEquals(reservation.getIdReservation(), partagee.getIdReservation());
        assertEquals(2, partagee.getEtudiants().size());
        assertThrows(IllegalStateException.class,
                () -> reservationService.ajouterReservation(bloc.getIdBloc(), troisieme.getCin()));

        Reservation apresPremiereAnnulation = reservationService.annulerReservation(premier.getCin());
        assertTrue(apresPremiereAnnulation.isEstValide());
        assertEquals(1, apresPremiereAnnulation.getEtudiants().size());

        Reservation apresDerniereAnnulation = reservationService.annulerReservation(second.getCin());
        assertFalse(apresDerniereAnnulation.isEstValide());
        assertEquals(0, apresDerniereAnnulation.getEtudiants().size());
        assertNull(apresDerniereAnnulation.getChambre());

        Reservation nouvelle = reservationService.ajouterReservation(
                bloc.getIdBloc(), troisieme.getCin());
        assertTrue(nouvelle.isEstValide());
        assertEquals(reservation.getIdReservation(), nouvelle.getIdReservation());
        assertThrows(IllegalStateException.class,
                () -> reservationService.ajouterReservation(bloc.getIdBloc(), premier.getCin()));

        chambreService.listeChambresParBloc();
        chambreService.pourcentageChambreParTypeChambre();
        chambreService.nbPlacesDisponibleParChambreAnneeEnCours();
    }

    @Test
    void recherchesParUniversiteEtParTypeRetournentLesChambresAssociees() {
        Foyer foyer = new Foyer();
        foyer.setNomFoyer("FoyerTest");
        foyer.setCapaciteFoyer(100);

        Universite universite = new Universite();
        universite.setNomUniversite("UniversiteTest");
        universite.setAdresse("Test");
        universite.setFoyer(foyer);
        foyer.setUniversite(universite);
        universiteRepository.save(universite);

        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocTest");
        bloc.setFoyer(foyer);
        foyer.getBlocs().add(bloc);
        blocRepository.save(bloc);

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(902);
        chambre.setTypeC(TypeChambre.SIMPLE);
        chambre.setBloc(bloc);
        chambreRepository.save(chambre);
        entityManager.flush();
        entityManager.clear();

        assertEquals(1, chambreService.getChambresParNomUniversite("UniversiteTest").size());
        assertEquals(1, chambreService.getChambresParBlocEtType(
                bloc.getIdBloc(), TypeChambre.SIMPLE).size());
        assertEquals(1, chambreService.getChambresParBlocEtTypeKeywords(
                bloc.getIdBloc(), TypeChambre.SIMPLE).size());
        assertEquals(1, chambreService.getChambresNonReserveParNomUniversiteEtTypeChambre(
                "UniversiteTest", TypeChambre.SIMPLE).size());

        Etudiant etudiant = creerEtudiant(902001);
        Reservation reservation = reservationService.ajouterReservation(
                bloc.getIdBloc(), etudiant.getCin());
        assertEquals(1, reservationService.getReservationParAnneeUniversitaireEtNomUniversite(
                reservation.getAnneeUniversitaire(), "UniversiteTest").size());
        assertEquals(0, chambreService.getChambresNonReserveParNomUniversiteEtTypeChambre(
                "UniversiteTest", TypeChambre.SIMPLE).size());
    }

    @Test
    void foyerEtSesBlocsSontEnregistresEtAffectesEnUneOperation() {
        Universite universite = new Universite();
        universite.setNomUniversite("UniversiteFoyerTest");
        universite.setAdresse("Test");
        universiteRepository.save(universite);

        Foyer foyer = new Foyer();
        foyer.setNomFoyer("FoyerCree");
        foyer.setCapaciteFoyer(50);
        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocCree");
        foyer.getBlocs().add(bloc);

        Foyer foyerEnregistre = foyerService.ajouterFoyerEtAffecterAUniversite(
                foyer, universite.getIdUniversite());

        assertTrue(foyerEnregistre.getIdFoyer() > 0);
        assertEquals(1, foyerEnregistre.getBlocs().size());
        assertEquals(universite.getIdUniversite(),
                foyerEnregistre.getUniversite().getIdUniversite());
        assertEquals(foyerEnregistre.getIdFoyer(),
                foyerEnregistre.getBlocs().iterator().next().getFoyer().getIdFoyer());
    }

    @Test
    void rechercheCouvreTouteAnneeUniversitaireEtExposeLeNumeroReservation() throws Exception {
        Universite universite = new Universite();
        universite.setNomUniversite("UniversiteFiltre");
        universiteRepository.save(universite);

        Foyer foyer = new Foyer();
        foyer.setNomFoyer("FoyerFiltre");
        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocFiltre");
        foyer.getBlocs().add(bloc);
        Foyer foyerEnregistre = foyerService.ajouterFoyerEtAffecterAUniversite(foyer, universite.getIdUniversite());

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(904);
        chambre.setTypeC(TypeChambre.DOUBLE);
        chambre.setBloc(foyerEnregistre.getBlocs().iterator().next());
        chambreRepository.save(chambre);

        enregistrerReservationDatee("900-BlocFiltre-2025-2026", "2026-08-31", chambre);
        enregistrerReservationDatee("901-BlocFiltre-2026-2027", "2026-09-01", chambre);
        enregistrerReservationDatee("902-BlocFiltre-2026-2027", "2027-01-15", chambre);
        enregistrerReservationDatee("903-BlocFiltre-2026-2027", "2027-08-31", chambre);
        enregistrerReservationDatee("904-BlocFiltre-2027-2028", "2027-09-01", chambre);
        entityManager.flush();
        entityManager.clear();

        String[] numeros = {"901-BlocFiltre-2026-2027", "902-BlocFiltre-2026-2027", "903-BlocFiltre-2026-2027"};
        for (String date : List.of("2026-09-01", "2026-10-01", "2027-08-31")) {
            mockMvc.perform(get("/par-annee-et-universite")
                            .param("anneeUniversitaire", date)
                            .param("nomUniversite", universite.getNomUniversite()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[*].numReservation", containsInAnyOrder(numeros)))
                    .andExpect(jsonPath("$[*].idReservation", containsInAnyOrder(numeros)));
        }

        mockMvc.perform(get("/par-annee-et-universite")
                        .param("anneeUniversitaire", "2027-09-01")
                        .param("nomUniversite", universite.getNomUniversite()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].numReservation").value("904-BlocFiltre-2027-2028"));

        mockMvc.perform(get("/par-annee-et-universite")
                        .param("anneeUniversitaire", "2026-10-01")
                        .param("nomUniversite", "UniversiteInconnue"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/par-annee-et-universite")
                        .param("anneeUniversitaire", "2027-02-30")
                        .param("nomUniversite", universite.getNomUniversite()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void consultationsRetournentDesDtosPourToutesLesReservationsEtParCin() throws Exception {
        Bloc bloc = new Bloc();
        bloc.setNomBloc("BlocConsultation");
        blocRepository.save(bloc);

        Chambre chambre = new Chambre();
        chambre.setNumeroChambre(903);
        chambre.setTypeC(TypeChambre.DOUBLE);
        chambre.setBloc(bloc);
        chambreRepository.save(chambre);

        Etudiant etudiant = creerEtudiant(903001);
        Reservation reservation = reservationService.ajouterReservation(
                bloc.getIdBloc(), etudiant.getCin());
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get("/retrieve-all-reservations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].idReservation").value(reservation.getIdReservation()))
                .andExpect(jsonPath("$[0].numReservation").value(reservation.getIdReservation()))
                .andExpect(jsonPath("$[0].anneeUniversitaire").exists())
                .andExpect(jsonPath("$[0].estValide").value(true))
                .andExpect(jsonPath("$[0].numeroChambre").value(903))
                .andExpect(jsonPath("$[0].typeChambre").value("DOUBLE"))
                .andExpect(jsonPath("$[0].nomBloc").value("BlocConsultation"))
                .andExpect(jsonPath("$[0].etudiants[0]").value("Test Etudiant"))
                .andExpect(jsonPath("$[0].chambre").doesNotExist())
                .andExpect(jsonPath("$[0].etudiants[0].cin").doesNotExist());

        mockMvc.perform(get("/reservations/etudiant/{cinEtudiant}", etudiant.getCin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].idReservation").value(reservation.getIdReservation()))
                .andExpect(jsonPath("$[0].numReservation").value(reservation.getIdReservation()))
                .andExpect(jsonPath("$[0].etudiants[0]").value("Test Etudiant"))
                .andExpect(jsonPath("$[0].chambre").doesNotExist());
    }

    private void enregistrerReservationDatee(String numero, String date, Chambre chambre) {
        Reservation reservation = new Reservation();
        reservation.setIdReservation(numero);
        reservation.setAnneeUniversitaire(Date.valueOf(date));
        reservation.setChambre(chambre);
        reservation.setEstValide(true);
        reservationService.addReservation(reservation);
    }

    private Etudiant creerEtudiant(long cin) {
        Etudiant etudiant = new Etudiant();
        etudiant.setCin(cin);
        etudiant.setNomEt("Test");
        etudiant.setPrenomEt("Etudiant");
        return etudiantRepository.save(etudiant);
    }
}
