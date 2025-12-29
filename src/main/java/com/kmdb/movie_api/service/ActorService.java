package com.kmdb.movie_api.service;

import com.kmdb.movie_api.dto.ActorDTO;
import com.kmdb.movie_api.entities.Actor;
import com.kmdb.movie_api.entities.Movie;
import com.kmdb.movie_api.exception.ResourceNotFoundException;
import com.kmdb.movie_api.repositories.ActorRepository;
import com.kmdb.movie_api.repositories.MovieRepository;
import com.kmdb.movie_api.util.PaginationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class ActorService {

    @Autowired
    private ActorRepository actorRepository;
    @Autowired
    private MovieRepository movieRepository;

    // Insert CRUD-methods

    // Add new actors with their name and birthdate
    public void addActor(Actor newActor) {

        Set<Movie> moviesOfNewActor = newActor.getMovies();
        newActor.setMovies(new HashSet<>());

        if (moviesOfNewActor != null) {
            for (Movie movie : moviesOfNewActor) {
                Movie newMovie = movieRepository.findById(movie.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Movie not found with id: " + movie.getId()));
                newActor.getMovies().add(newMovie);
            }
        }
        actorRepository.save(newActor);
    }

    // Retrieve all actors
    public Page<ActorDTO> getAllActors(Pageable pageable) {

        long totalEntries = actorRepository.count();
        PaginationUtils.validate(pageable,  totalEntries);

        Page<ActorDTO> searchableActorList = actorRepository.findAllProjected(pageable);
        if (searchableActorList.isEmpty()) {
            throw new ResourceNotFoundException("There are no actors in database.");
        }
        return searchableActorList;
    }

    // TODO: Kas siin ka rakendada DTOd?
    // Retrieve specific actor by their ID
    public ActorDTO getActorById(long id) {
        Optional<ActorDTO> searchableActor = actorRepository.findByIdProjected(id);
        return searchableActor.orElseThrow(() -> new ResourceNotFoundException("Actor with id " + id + " not found."));
    }

    // Filter actors by name
    public Page<ActorDTO> getActorByName(String name, Pageable pageable) {

        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name search term cannot be empty");
        }

        long totalEntries = actorRepository.countByNameContainingIgnoreCase(name);
        PaginationUtils.validate(pageable,  totalEntries);

        Page<ActorDTO> searchableActorList = actorRepository.findByNameContainingIgnoreCaseProjected(name, pageable);
        if (searchableActorList.isEmpty()) {
            throw new ResourceNotFoundException("Actor with name " + name + " not found.");
        }
        return searchableActorList;
    }

    // Retrieve movies that the actor with the given id has starred in
    public Page<Movie> getMoviesByActorId(long actorId, Pageable pageable) {
        if (actorId <= 0) {
            throw new IllegalArgumentException("Actor ID must be greater than zero");
        }

        long totalEntries = actorRepository.countByMovies_Id(actorId);
        PaginationUtils.validate(pageable,  totalEntries);

        Page<Movie> searchedMovieList = movieRepository.findByActors_Id(actorId, pageable);
        if (searchedMovieList.isEmpty()) {
            throw new ResourceNotFoundException("No movie exists that an actor with id " + actorId + " has acted in.");
        }
        return searchedMovieList;
    }

    // Modify an existing actor's details (incl. name, birthdate, and associated movies)
    public void updateActor(Actor newActor, Long id, boolean replaceMovies) {
        Actor oldActor = actorRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Actor with id " + id + " not found."));
        if (newActor.getId() != null && newActor.getId() != id) {
            throw new IllegalArgumentException("Actor ID in request body must match ID in path, or be omitted. Path ID: " + id + ", Body ID: " + newActor.getId());
        }
        if (newActor.getName() != null) {
            oldActor.setName(newActor.getName());
        }
        if (newActor.getBirthDate() != null) {
            oldActor.setBirthDate(newActor.getBirthDate());
        }

        Set<Movie> newMoviesOfActor = newActor.getMovies();

        if (newMoviesOfActor != null) {
            if (replaceMovies) {
                // Clear existing relationship if replacement is desired
                oldActor.getMovies().clear();
            }
            for (Movie movie : newMoviesOfActor) {
                if (movie.getId() != null) {
                    movieRepository.findById(movie.getId())
                            .ifPresentOrElse(
                                    oldActor::addMovie
                                    , () -> {
                                        throw new ResourceNotFoundException("Movie not found with id: " + movie.getId());
                                    }
                            );
                }
            }
        }
        actorRepository.save(oldActor);
    }

    // Remove an actor from database
    public void deleteActor(long actorId, boolean force) {

        Actor actor = actorRepository.findById(actorId)
                .orElseThrow(() -> new ResourceNotFoundException("Actor with id " + actorId + " not found."));

        int movieCount = actor.getMovies().size();

        if (movieCount > 0 && !force) {
            throw new IllegalStateException(
                    String.format("Unable to delete actor '%s' as they are associated with %d movies",
                            actor.getName(), movieCount)
            );
        }

        if (force) {
            for (Movie movie : actor.getMovies()) {
                movie.getActors().remove(actor);
            }
            // Clear the actor's own collection of movies
            actor.getMovies().clear();
        }
        // The actual deletion
        actorRepository.delete(actor);
        // Ensure the "GET" immediately sees the change
        actorRepository.flush();
    }
}
