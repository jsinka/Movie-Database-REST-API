package com.kmdb.movies_api.controllers;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.entities.Genre;
import com.kmdb.movies_api.entities.Movie;
import com.kmdb.movies_api.service.ActorService;
import com.kmdb.movies_api.service.GenreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.kmdb.movies_api.service.MovieService;

import java.util.List;

@RestController
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private ActorService actorService;

    // Retrieve all entities
    @RequestMapping("/api/movies")
    public List<Movie> getAllMovies() {
        return movieService.getAllMovies();
    }

    // Retrieve a specific entity by ID
    @RequestMapping("api/movies/{id}")
    public Movie getMovieById(@PathVariable long id) {
        return movieService.getMovieById(id);
    }

    // Retrieve movies that the actor with the given id has starred in
    @RequestMapping("/api/movies?actor={actorId}")
    public List<Movie> getMoviesByActorId(@PathVariable long actorId) {
        return movieService.getMoviesByActorId(actorId);
    }

    // Retrieve all actors starring in a movie
    @RequestMapping("/api/movies/{movieId}/actors")
    public List<Actor> getActorsByMovieId(@PathVariable long movieId) {
        return actorService.getActorsByMovieId(movieId);
    }

    // Retrieve movies filtered by release year
    @RequestMapping("/api/movies?year={releaseYear}")
    public List<Movie> getMoviesByReleaseYear(@PathVariable Integer releaseYear) {
        return movieService.getMoviesByReleaseYear(releaseYear);
    }

    // Retrieve movies filtered by genre
    @RequestMapping("/api/movies?genre={genreId}")
    public List<Movie> getMoviesByGenreId(@PathVariable Long genreId) {
        return movieService.getMoviesByGenreId(genreId);
    }

    // Create a new entity
    @RequestMapping(method=RequestMethod.POST, value="/api/movies")
    public void addMovie(@RequestBody Movie movie) {
        movieService.addMovie(movie);
    }

    // Partially update an existing entity
    @RequestMapping(method=RequestMethod.PATCH, value="/api/movies/{id}")
    public void updateMovie(@PathVariable long id, @RequestBody Movie movie) {
        movieService.updateMovie(movie, id);
    }

    // Delete an entity
    @RequestMapping(method=RequestMethod.DELETE, value="/api/movies/{id}")
    public void deleteMovie(@PathVariable long id) {
        movieService.deleteMovie(id);
    }
}
