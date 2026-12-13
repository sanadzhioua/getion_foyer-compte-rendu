package com.example.getion_foyer.controllers;

import com.example.getion_foyer.entities.Chambre;
import com.example.getion_foyer.entities.TypeChambre;
import com.example.getion_foyer.services.IChambreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@Tag(name = "Gestion Chambre")
@RequestMapping("/chambre")
public class ChambreController {
    @Autowired
    private IChambreService chambreService;

    // GET http://localhost:8081/retrieve-all-chambres
    @Operation(description = "Récupérer toutes les chambres de la base de données")
    @RequestMapping(value = "/retrieve-all-chambres", method = RequestMethod.GET)
    public List<Chambre> getChambres() {
        return chambreService.retrieveAllChambres();
    }

    // GET http://localhost:8081/retrieve-chambre/{chambre-id}
    @RequestMapping(value = "/retrieve-chambre/{chambre-id}", method = RequestMethod.GET)
    public Chambre retrieveChambre(@PathVariable("chambre-id") Long chambreId) {
        return chambreService.retrieveChambre(chambreId);
    }

    // POST http://localhost:8081/add-chambre
    @RequestMapping(value = "/add-chambre", method = RequestMethod.POST)
    public Chambre addChambre(@RequestBody Chambre chambre) {
        return chambreService.addChambre(chambre);
    }

    // DELETE http://localhost:8081/remove-chambre/{chambre-id}
    @RequestMapping(value = "/remove-chambre/{chambre-id}", method = RequestMethod.DELETE)
    public void removeChambre(@PathVariable("chambre-id") Long chambreId) {
        chambreService.removeChambre(chambreId);
    }

    // PUT http://localhost:8081/modify-chambre
    @RequestMapping(value = "/modify-chambre", method = RequestMethod.PUT)
    public Chambre modifyChambre(@RequestBody Chambre chambre) {
        return chambreService.modifyChambre(chambre);
    }

    @GetMapping("/universite")
    public List<Chambre> getChambresParNomUniversite(@RequestParam String nomUniversite) {
        return chambreService.getChambresParNomUniversite(nomUniversite);
    }

    @GetMapping("/bloc/{idBloc}/type")
    public List<Chambre> getChambresParBlocEtType(
            @PathVariable long idBloc, @RequestParam TypeChambre typeC) {
        return chambreService.getChambresParBlocEtType(idBloc, typeC);
    }

    @GetMapping("/bloc/{idBloc}/type-keywords")
    public List<Chambre> getChambresParBlocEtTypeKeywords(
            @PathVariable long idBloc, @RequestParam TypeChambre typeC) {
        return chambreService.getChambresParBlocEtTypeKeywords(idBloc, typeC);
    }

    @GetMapping("/non-reservees")
    public List<Chambre> getChambresNonReservees(
            @RequestParam String nomUniversite, @RequestParam TypeChambre type) {
        return chambreService.getChambresNonReserveParNomUniversiteEtTypeChambre(
                nomUniversite, type);
    }
}
