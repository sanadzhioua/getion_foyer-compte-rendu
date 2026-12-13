package com.example.getion_foyer.controllers;

import com.example.getion_foyer.entities.Etudiant;
import com.example.getion_foyer.services.IEtudiantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
public class EtudiantController {
    @Autowired
    private IEtudiantService etudiantService;

    // GET http://localhost:8081/retrieve-all-etudiants
    @RequestMapping(value = "/retrieve-all-etudiants", method = RequestMethod.GET)
    public List<Etudiant> getEtudiants() {
        return etudiantService.retrieveAllEtudiants();
    }

    // GET http://localhost:8081/retrieve-etudiant/{etudiant-id}
    @RequestMapping(value = "/retrieve-etudiant/{etudiant-id}", method = RequestMethod.GET)
    public Etudiant retrieveEtudiant(@PathVariable("etudiant-id") Long etudiantId) {
        return etudiantService.retrieveEtudiant(etudiantId);
    }

    // GET http://localhost:8081/retrieve-etudiants-by-date-naissance?debut=yyyy-MM-dd&fin=yyyy-MM-dd
    @RequestMapping(value = "/retrieve-etudiants-by-date-naissance", method = RequestMethod.GET)
    public List<Etudiant> retrieveEtudiantsByDateNaissance(@RequestParam Date debut,
                                                            @RequestParam Date fin) {
        return etudiantService.retrieveEtudiantsByDateNaissance(debut, fin);
    }

    // POST http://localhost:8081/add-etudiant
    @RequestMapping(value = "/add-etudiant", method = RequestMethod.POST)
    public Etudiant addEtudiant(@RequestBody Etudiant etudiant) {
        return etudiantService.addEtudiant(etudiant);
    }

    @PostMapping("/add-etudiants")
    public List<Etudiant> addEtudiants(@RequestBody List<Etudiant> etudiants) {
        return etudiantService.addEtudiants(etudiants);
    }

    // DELETE http://localhost:8081/remove-etudiant/{etudiant-id}
    @RequestMapping(value = "/remove-etudiant/{etudiant-id}", method = RequestMethod.DELETE)
    public void removeEtudiant(@PathVariable("etudiant-id") Long etudiantId) {
        etudiantService.removeEtudiant(etudiantId);
    }

    // PUT http://localhost:8081/modify-etudiant
    @RequestMapping(value = "/modify-etudiant", method = RequestMethod.PUT)
    public Etudiant modifyEtudiant(@RequestBody Etudiant etudiant) {
        return etudiantService.modifyEtudiant(etudiant);
    }
}
