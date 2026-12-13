package com.example.getion_foyer.mappers;

import com.example.getion_foyer.dto.ReservationResponseDto;
import com.example.getion_foyer.entities.Etudiant;
import com.example.getion_foyer.entities.Reservation;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface ReservationMapper {
    @Mapping(target = "numeroChambre", source = "chambre.numeroChambre")
    @Mapping(target = "typeChambre", source = "chambre.typeC")
    @Mapping(target = "nomBloc", source = "chambre.bloc.nomBloc")
    ReservationResponseDto toResponseDto(Reservation reservation);

    default List<String> mapEtudiants(Set<Etudiant> etudiants) {
        if (etudiants == null) {
            return List.of();
        }
        return etudiants.stream()
                .sorted(Comparator.comparing(Etudiant::getNomEt)
                        .thenComparing(Etudiant::getPrenomEt))
                .map(etudiant -> etudiant.getNomEt() + " " + etudiant.getPrenomEt())
                .toList();
    }
}
