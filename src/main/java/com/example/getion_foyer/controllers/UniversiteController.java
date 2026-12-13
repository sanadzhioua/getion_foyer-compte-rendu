package com.example.getion_foyer.controllers;

import com.example.getion_foyer.entities.Universite;
import com.example.getion_foyer.services.IUniversiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UniversiteController {
    @Autowired
    private IUniversiteService universiteService;

    // GET http://localhost:8081/retrieve-all-universites
    @RequestMapping(value = "/retrieve-all-universites", method = RequestMethod.GET)
    public List<Universite> getUniversites() {
        return universiteService.retrieveAllUniversites();
    }

    // GET http://localhost:8081/retrieve-universite/{universite-id}
    @RequestMapping(value = "/retrieve-universite/{universite-id}", method = RequestMethod.GET)
    public Universite retrieveUniversite(@PathVariable("universite-id") Long universiteId) {
        return universiteService.retrieveUniversite(universiteId);
    }

    // POST http://localhost:8081/add-universite
    @RequestMapping(value = "/add-universite", method = RequestMethod.POST)
    public Universite addUniversite(@RequestBody Universite universite) {
        return universiteService.addUniversite(universite);
    }

    // DELETE http://localhost:8081/remove-universite/{universite-id}
    @RequestMapping(value = "/remove-universite/{universite-id}", method = RequestMethod.DELETE)
    public void removeUniversite(@PathVariable("universite-id") Long universiteId) {
        universiteService.removeUniversite(universiteId);
    }

    // PUT http://localhost:8081/modify-universite
    @RequestMapping(value = "/modify-universite", method = RequestMethod.PUT)
    public Universite modifyUniversite(@RequestBody Universite universite) {
        return universiteService.modifyUniversite(universite);
    }

    @PutMapping("/affecter-foyer/{idFoyer}")
    public Universite affecterFoyerAUniversite(
            @PathVariable long idFoyer,
            @RequestParam String nomUniversite) {
        return universiteService.affecterFoyerAUniversite(idFoyer, nomUniversite);
    }

    @PutMapping("/desaffecter-foyer/{idUniversite}")
    public Universite desaffecterFoyerAUniversite(@PathVariable long idUniversite) {
        return universiteService.desaffecterFoyerAUniversite(idUniversite);
    }

    @PutMapping("/desaffecter-foyer-par-nom")
    public Universite desaffecterFoyerDeUniversite(@RequestParam String nomUniversite) {
        return universiteService.desaffecterFoyerDeUniversite(nomUniversite);
    }
}
