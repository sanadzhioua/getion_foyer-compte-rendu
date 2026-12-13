package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Bloc;
import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.repositories.BlocRepository;
import com.example.getion_foyer.repositories.ChambreRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
public class BlocService implements IBlocService {
    private final BlocRepository repository;
    private final ChambreRepository chambreRepository;

    public BlocService(BlocRepository repository, ChambreRepository chambreRepository) {
        this.repository = repository;
        this.chambreRepository = chambreRepository;
    }

    @Override
    public List<Bloc> retrieveAllBlocs() {
        return repository.findAll();
    }

    @Override
    public Bloc retrieveBloc(Long blocId) {
        return repository.findById(blocId).orElse(null);
    }

    @Override
    public Bloc addBloc(Bloc bloc) {
        return repository.save(bloc);
    }

    @Override
    public void removeBloc(Long blocId) {
        repository.deleteById(blocId);
    }

    @Override
    public Bloc modifyBloc(Bloc bloc) {
        return repository.save(bloc);
    }

    @Override
    @Transactional
    public Bloc affecterChambresABloc(List<Long> numChambre, long idBloc) {
        Bloc bloc = repository.findById(idBloc)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun bloc trouvé avec l'identifiant " + idBloc));

        if (numChambre == null || numChambre.isEmpty()) {
            throw new IllegalArgumentException("La liste des numéros de chambres ne peut pas être vide");
        }
        if (numChambre.stream().distinct().count() != numChambre.size()) {
            throw new IllegalArgumentException(
                    "La liste ne peut pas contenir deux fois le même numéro de chambre");
        }

        List<Chambre> chambres = chambreRepository.findByNumeroChambreIn(numChambre);
        Set<Long> numerosTrouves = chambres.stream()
                .map(Chambre::getNumeroChambre)
                .collect(java.util.stream.Collectors.toSet());
        List<Long> numerosManquants = numChambre.stream()
                .filter(numero -> !numerosTrouves.contains(numero))
                .distinct()
                .toList();
        if (!numerosManquants.isEmpty()) {
            throw new EntityNotFoundException(
                    "Aucune chambre trouvée pour les numéros " + numerosManquants);
        }

        List<Chambre> chambresDejaAffectees = chambres.stream()
                .filter(chambre -> chambre.getBloc() != null)
                .toList();
        if (!chambresDejaAffectees.isEmpty()) {
            List<Long> numerosDejaAffectes = chambresDejaAffectees.stream()
                    .map(Chambre::getNumeroChambre)
                    .toList();
            throw new IllegalStateException(
                    "Les chambres sont déjà affectées à un bloc : " + numerosDejaAffectes);
        }

        for (Chambre chambre : chambres) {
            chambre.setBloc(bloc);
        }
        chambreRepository.saveAll(chambres);
        Set<Chambre> chambresDuBloc = bloc.getChambres();
        chambresDuBloc.addAll(chambres);
        return repository.save(bloc);
    }
}
