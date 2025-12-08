package com.kmdb.movies_api.controllers;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.repositories.ActorRepository;
import com.kmdb.movies_api.service.ActorService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class ActorController {

    @Autowired
    private ActorService actorService;

    // Retrieve all entities
    @RequestMapping("/api/actors")
    public List<Actor> getAllActors() {
        return actorService.getAllActors();
    }

    // Retrieve a specific entity by ID
    @RequestMapping("/api/actors/{id}")
    public Actor getActorById(@PathVariable long id) {
        return actorService.getActorById(id);
    }



    // Retrieve actors filtered by name
    @RequestMapping("/api/actors?name={name}")
    public List<Actor> findByName(@PathVariable String name) {
        return actorService.findByName(name);
    }

    // Create a new entity
    @RequestMapping(method= RequestMethod.POST, value="/api/actors")
    public void addActor(@Valid @RequestBody Actor actor) {
        actorService.addActor(actor);
    }

    // Partially update an existing entity
    @RequestMapping(method=RequestMethod.PATCH, value="/api/actors/{id}")
    public void updateActor(@Valid @RequestBody Actor actor, @PathVariable long id) {
        actorService.updateActor(actor, id);
    }

    // Delete an entity
    @RequestMapping(method=RequestMethod.DELETE, value="/api/actors/{id}")
    public void deleteActor(@PathVariable long id) {
        actorService.deleteActor(id);
    }
}
