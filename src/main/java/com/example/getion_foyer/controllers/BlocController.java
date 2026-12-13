package com.example.getion_foyer.controllers;

import com.example.getion_foyer.entities.Bloc;
import com.example.getion_foyer.services.IBlocService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BlocController {
    @Autowired
    private IBlocService blocService;

    // GET http://localhost:8081/retrieve-all-blocs
    @RequestMapping(value = "/retrieve-all-blocs", method = RequestMethod.GET)
    public List<Bloc> getBlocs() {
        return blocService.retrieveAllBlocs();
    }

    // GET http://localhost:8081/retrieve-bloc/{bloc-id}
    @RequestMapping(value = "/retrieve-bloc/{bloc-id}", method = RequestMethod.GET)
    public Bloc retrieveBloc(@PathVariable("bloc-id") Long blocId) {
        return blocService.retrieveBloc(blocId);
    }

    // POST http://localhost:8081/add-bloc
    @RequestMapping(value = "/add-bloc", method = RequestMethod.POST)
    public Bloc addBloc(@RequestBody Bloc bloc) {
        return blocService.addBloc(bloc);
    }

    // DELETE http://localhost:8081/remove-bloc/{bloc-id}
    @RequestMapping(value = "/remove-bloc/{bloc-id}", method = RequestMethod.DELETE)
    public void removeBloc(@PathVariable("bloc-id") Long blocId) {
        blocService.removeBloc(blocId);
    }

    // PUT http://localhost:8081/modify-bloc
    @RequestMapping(value = "/modify-bloc", method = RequestMethod.PUT)
    public Bloc modifyBloc(@RequestBody Bloc bloc) {
        return blocService.modifyBloc(bloc);
    }

    @PutMapping("/affecter-chambres/{idBloc}")
    public Bloc affecterChambresABloc(
            @RequestParam List<Long> numChambre,
            @PathVariable long idBloc) {
        return blocService.affecterChambresABloc(numChambre, idBloc);
    }
}
