package com.kmdb.movies_api.service;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.entities.Genre;
import com.kmdb.movies_api.entities.Movie;
import com.kmdb.movies_api.repositories.ActorRepository;
import com.kmdb.movies_api.repositories.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ActorService {

    @Autowired
    private ActorRepository actorRepository;
    @Autowired
    private MovieRepository movieRepository;

    // Insert CRUD-methods

    // Add new actors with their name and birth date
    public void addActor(Actor actor) {
        actorRepository.save(actor);
    }

    // Retrieve all actors
    public List<Actor> getAllActors() {
        return actorRepository.findAll();
    }

    // Retrieve specific actor by their ID
    public Actor getActorById(long id) {
        return actorRepository.findById(id).get();
    }

    // Filter actors by name
    public List<Actor> findByName(String name) {
        return actorRepository.findByName(name);
    }

    // Fetch all movies an actor has appeared in
    public List<Movie> getMoviesByActorId(long id) {
        return movieRepository.findByActors_Id(id);
    }

    // Modify an existing actor's details (incl. name, birth date, and associated movies)
    public void updateActor(Actor actor, long id) {
        Actor oldActor = actorRepository.findById(id).get();
        if (actor.getName() != null) {
            oldActor.setName(actor.getName());
        }
        if (actor.getBirthDate() != null) {
            oldActor.setBirthDate(actor.getBirthDate());
        }
        actorRepository.save(oldActor);
    }

    //Retrieve all actors starring in a movie
    public List<Actor> getActorsByMovieId(long movieId) {
        return actorRepository.findByMovies_Id(movieId);
    }

    // Remove an actor from database
    public void deleteActor(long id) {
        actorRepository.deleteById(id);
    }
}
