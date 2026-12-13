package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Foyer;
import com.example.getion_foyer.entities.Bloc;
import com.example.getion_foyer.entities.Universite;
import com.example.getion_foyer.repositories.FoyerRepository;
import com.example.getion_foyer.repositories.UniversiteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FoyerService implements IFoyerService {
    private final FoyerRepository repository;
    private final UniversiteRepository universiteRepository;

    public FoyerService(FoyerRepository repository, UniversiteRepository universiteRepository) {
        this.repository = repository;
        this.universiteRepository = universiteRepository;
    }

    @Override
    public List<Foyer> retrieveAllFoyers() {
        return repository.findAll();
    }

    @Override
    public Foyer retrieveFoyer(Long foyerId) {
        return repository.findById(foyerId).orElse(null);
    }

    @Override
    public Foyer addFoyer(Foyer foyer) {
        return repository.save(foyer);
    }

    @Override
    public void removeFoyer(Long foyerId) {
        repository.deleteById(foyerId);
    }

    @Override
    public Foyer modifyFoyer(Foyer foyer) {
        return repository.save(foyer);
    }

    @Override
    @Transactional
    public Foyer ajouterFoyerEtAffecterAUniversite(Foyer foyer, long idUniversite) {
        Universite universite = universiteRepository.findById(idUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune université trouvée avec l'identifiant " + idUniversite));
        if (universite.getFoyer() != null) {
            throw new IllegalStateException("L'université est déjà affectée à un foyer");
        }
        if (foyer.getBlocs() != null) {
            for (Bloc bloc : foyer.getBlocs()) {
                bloc.setFoyer(foyer);
            }
        }
        foyer.setUniversite(universite);
        universite.setFoyer(foyer);
        return universiteRepository.save(universite).getFoyer();
    }
}
