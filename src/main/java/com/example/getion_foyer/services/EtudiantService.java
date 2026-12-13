package com.example.getion_foyer.services;

import com.example.getion_foyer.entities.Etudiant;
import com.example.getion_foyer.repositories.EtudiantRepository;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class EtudiantService implements IEtudiantService {
    private final EtudiantRepository repository;

    public EtudiantService(EtudiantRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Etudiant> retrieveAllEtudiants() {
        return repository.findAll();
    }

    @Override
    public Etudiant retrieveEtudiant(Long etudiantId) {
        return repository.findById(etudiantId).orElse(null);
    }

    @Override
    public List<Etudiant> retrieveEtudiantsByDateNaissance(Date debut, Date fin) {
        return repository.findByDateNaissanceBetween(debut, fin);
    }

    @Override
    public Etudiant addEtudiant(Etudiant etudiant) {
        return repository.save(etudiant);
    }

    @Override
    public List<Etudiant> addEtudiants(List<Etudiant> etudiants) {
        return repository.saveAll(etudiants);
    }

    @Override
    public void removeEtudiant(Long etudiantId) {
        repository.deleteById(etudiantId);
    }

    @Override
    public Etudiant modifyEtudiant(Etudiant etudiant) {
        return repository.save(etudiant);
    }
}
