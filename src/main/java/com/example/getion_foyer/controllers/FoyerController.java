package com.example.getion_foyer.controllers;

import com.example.getion_foyer.entities.Foyer;
import com.example.getion_foyer.services.IFoyerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class FoyerController {
    @Autowired
    private IFoyerService foyerService;

    // GET http://localhost:8081/retrieve-all-foyers
    @RequestMapping(value = "/retrieve-all-foyers", method = RequestMethod.GET)
    public List<Foyer> getFoyers() {
        return foyerService.retrieveAllFoyers();
    }

    // GET http://localhost:8081/retrieve-foyer/{foyer-id}
    @RequestMapping(value = "/retrieve-foyer/{foyer-id}", method = RequestMethod.GET)
    public Foyer retrieveFoyer(@PathVariable("foyer-id") Long foyerId) {
        return foyerService.retrieveFoyer(foyerId);
    }

    // POST http://localhost:8081/add-foyer
    @RequestMapping(value = "/add-foyer", method = RequestMethod.POST)
    public Foyer addFoyer(@RequestBody Foyer foyer) {
        return foyerService.addFoyer(foyer);
    }

    // DELETE http://localhost:8081/remove-foyer/{foyer-id}
    @RequestMapping(value = "/remove-foyer/{foyer-id}", method = RequestMethod.DELETE)
    public void removeFoyer(@PathVariable("foyer-id") Long foyerId) {
        foyerService.removeFoyer(foyerId);
    }

    // PUT http://localhost:8081/modify-foyer
    @RequestMapping(value = "/modify-foyer", method = RequestMethod.PUT)
    public Foyer modifyFoyer(@RequestBody Foyer foyer) {
        return foyerService.modifyFoyer(foyer);
    }

    @PostMapping("/ajouter-foyer-et-affecter/{idUniversite}")
    public Foyer ajouterFoyerEtAffecterAUniversite(
            @RequestBody Foyer foyer, @PathVariable long idUniversite) {
        return foyerService.ajouterFoyerEtAffecterAUniversite(foyer, idUniversite);
    }
}
