package com.kmdb.movies_api.service;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.entities.Genre;
import com.kmdb.movies_api.entities.Movie;
import com.kmdb.movies_api.repositories.ActorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kmdb.movies_api.repositories.MovieRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private ActorRepository actorRepository;

    // Insert CRUD-methods

    // Method for adding movies
    public void addMovie(Movie movie) {
        Set<Actor> actorsToPersist = new HashSet<>();

        // 1. Iterate over the actors passed in the request body (movie.getActors())
        for (Actor partialActor : movie.getActors()) {

            if (partialActor.getId() != null) {
                // 2. Load the full, managed Actor entity from the DB
                actorRepository.findById(partialActor.getId()).ifPresent(actorsToPersist::add);
            }
            // If the ID is null, you are trying to create a new actor, which requires
            // a different save operation not handled here.
        }

        // 3. Replace the partial Set with the managed Set
        movie.setActors(actorsToPersist);

        // 4. Save the Movie entity. JPA will now write to the movie_actors table.
        movieRepository.save(movie);
    }

    // Method for retrieving all movies
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // Method for retrieving movie by ID
    public Movie getMovieById(long id) {
        return movieRepository.findById(id).orElseThrow();
    }

    // Method for filtering movies by Genre
    public List<Movie> getMoviesByGenreId(long id) {
        return movieRepository.findByGenres_Id(id);
    }

    // Retrieve movies that the actor with the given id has starred in
    public List<Movie> getMoviesByActorId(long id) {
        return movieRepository.findByActors_Id(id);
    }

    // Method for filtering movies by release year
    public List<Movie> getMoviesByReleaseYear(Integer releaseYear) {
        return movieRepository.findByReleaseYear(releaseYear);
    }

    // Implement a way to get all actors in a specific movie

    // Method for updating a movie's details
    public void updateMovie(Movie movie, long id) {
        Movie oldMovie = movieRepository.findById(id).orElseThrow();
        if (movie.getTitle() != null) {
            oldMovie.setTitle(movie.getTitle());
        }
        if (movie.getReleaseYear() != null) {
            oldMovie.setReleaseYear(movie.getReleaseYear());
        }
        if (movie.getDuration() != null) {
            oldMovie.setDuration(movie.getDuration());
        }
        movieRepository.save(oldMovie);
    }

    // Method for removing a movie
    public void deleteMovie(long movieId) {
        movieRepository.deleteById(movieId);
    }
}
