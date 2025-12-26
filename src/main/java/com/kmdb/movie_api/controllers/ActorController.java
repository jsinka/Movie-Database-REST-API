package com.kmdb.movies_api.controllers;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.repositories.ActorRepository;
import com.kmdb.movies_api.service.ActorService;
import com.kmdb.movies_api.service.MovieService;
import com.kmdb.movies_api.validation.OnCreate;
import com.kmdb.movies_api.validation.OnUpdate;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Validated
public class ActorController {

    @Autowired
    private ActorService actorService;
    @Autowired
    private MovieService movieService;

    // Retrieve all entities, or if name is present, retrieve by name
    @RequestMapping("/api/actors")
    public Page<Actor> getAllActorsOrSearch(
            @RequestParam(required = false) String name,
            // Add Pageable parameter. @PageableDefault provides fallbacks if params are missing.
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        if (name != null && !name.trim().isEmpty()) {
            // Search by name
            return actorService.getActorByName(name.trim(), pageable);
        }
        return actorService.getAllActors(pageable);
    }

    // Retrieve a specific entity by ID
    @RequestMapping("/api/actors/{id}")
    public Actor getActorById(
            @NotNull(message="Actor ID must be present")
            @Min(value=1, message="Actor ID must be a positive number")
            @PathVariable long id) {
        return actorService.getActorById(id);
    }

    // Create a new entity
    @RequestMapping(method=RequestMethod.POST, value="/api/actors")
    @ResponseStatus(HttpStatus.CREATED)
    // Uses @Validated and specifies the OnCreate group
    public void addActor(@Validated(OnCreate.class) @RequestBody Actor actor) {
        actorService.addActor(actor);
    }

    // Partially update an existing entity
    @RequestMapping(method=RequestMethod.PATCH, value="/api/actors/{id}")
    public void updateActor(
            @Validated(OnUpdate.class) @RequestBody Actor actor,
            @PathVariable long id,
            // Defaults to 'false', meaning new movies are added to esisting ones
            @RequestParam(required = false, defaultValue = "false") boolean replaceMovies) {
        actorService.updateActor(actor, id, replaceMovies);
    }

    // Delete an entity
    @RequestMapping(method=RequestMethod.DELETE, value="/api/actors/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteActor(
            @NotNull(message="Actor ID must be present")
            @Min(value=1, message="Actor ID must be a positive number")
            @PathVariable long id,
            @RequestParam(name = "force", defaultValue = "false") boolean force) {
        actorService.deleteActor(id, force);
    }
}
