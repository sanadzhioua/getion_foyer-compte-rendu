package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Universite;
import com.example.getion_foyer.entities.Foyer;
import com.example.getion_foyer.repositories.FoyerRepository;
import com.example.getion_foyer.repositories.UniversiteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UniversiteService implements IUniversiteService {
    private final UniversiteRepository repository;
    private final FoyerRepository foyerRepository;

    public UniversiteService(UniversiteRepository repository, FoyerRepository foyerRepository) {
        this.repository = repository;
        this.foyerRepository = foyerRepository;
    }

    @Override
    public List<Universite> retrieveAllUniversites() {
        return repository.findAll();
    }

    @Override
    public Universite retrieveUniversite(Long universiteId) {
        return repository.findById(universiteId).orElse(null);
    }

    @Override
    public Universite addUniversite(Universite universite) {
        return repository.save(universite);
    }

    @Override
    public void removeUniversite(Long universiteId) {
        repository.deleteById(universiteId);
    }

    @Override
    public Universite modifyUniversite(Universite universite) {
        return repository.save(universite);
    }

    @Override
    @Transactional
    public Universite affecterFoyerAUniversite(long idFoyer, String nomUniversite) {
        Foyer foyer = foyerRepository.findById(idFoyer)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucun foyer trouvé avec l'identifiant " + idFoyer));
        Universite universite = repository.findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune université trouvée avec le nom " + nomUniversite));

        if (foyer.getUniversite() != null) {
            throw new IllegalStateException("Le foyer est déjà affecté à une université");
        }
        if (universite.getFoyer() != null) {
            throw new IllegalStateException("L'université est déjà affectée à un foyer");
        }

        universite.setFoyer(foyer);
        foyer.setUniversite(universite);
        return repository.save(universite);
    }

    @Override
    @Transactional
    public Universite desaffecterFoyerDeUniversite(String nomUniversite) {
        Universite universite = repository.findByNomUniversite(nomUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune université trouvée avec le nom " + nomUniversite));
        return desaffecterFoyer(universite);
    }

    @Override
    @Transactional
    public Universite desaffecterFoyerAUniversite(long idUniversite) {
        Universite universite = repository.findById(idUniversite)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Aucune université trouvée avec l'identifiant " + idUniversite));
        return desaffecterFoyer(universite);
    }

    private Universite desaffecterFoyer(Universite universite) {
        Foyer foyer = universite.getFoyer();
        if (foyer == null) {
            throw new IllegalStateException("L'université n'est affectée à aucun foyer");
        }

        universite.setFoyer(null);
        foyer.setUniversite(null);
        return repository.save(universite);
    }
}
