package com.example.getion_foyer.services;

import java.time.Instant;
import java.time.LocalDate;
import java.time.Month;
import java.time.ZoneId;
import java.util.Date;

final class AnneeUniversitaireUtils {
    private AnneeUniversitaireUtils() {
    }

    static Date debutAnneeUniversitaireActuelle() {
        return debutAnneeUniversitaire(new Date());
    }

    static Date finAnneeUniversitaireActuelle() {
        return finAnneeUniversitaire(new Date());
    }

    static Date debutAnneeUniversitaire(Date date) {
        ZoneId zone = ZoneId.systemDefault();
        return Date.from(debutPour(date, zone).atStartOfDay(zone).toInstant());
    }

    static Date finAnneeUniversitaire(Date date) {
        ZoneId zone = ZoneId.systemDefault();
        Instant anneeSuivante = debutPour(date, zone).plusYears(1).atStartOfDay(zone).toInstant();
        return Date.from(anneeSuivante.minusMillis(1));
    }

    static String identifiantAnneeUniversitaireActuelle() {
        int anneeDebut = debutPour(new Date(), ZoneId.systemDefault()).getYear();
        return anneeDebut + "-" + (anneeDebut + 1);
    }

    private static LocalDate debutPour(Date date, ZoneId zone) {
        LocalDate jour = LocalDate.ofInstant(Instant.ofEpochMilli(date.getTime()), zone);
        LocalDate premierSeptembre = LocalDate.of(jour.getYear(), Month.SEPTEMBER, 1);
        return jour.isBefore(premierSeptembre) ? premierSeptembre.minusYears(1) : premierSeptembre;
    }
}
