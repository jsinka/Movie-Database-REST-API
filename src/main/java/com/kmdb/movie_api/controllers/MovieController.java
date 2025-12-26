package com.kmdb.movies_api.controllers;

import com.kmdb.movies_api.entities.Actor;
import com.kmdb.movies_api.entities.Genre;
import com.kmdb.movies_api.entities.Movie;
import com.kmdb.movies_api.service.ActorService;
import com.kmdb.movies_api.service.GenreService;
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
import com.kmdb.movies_api.service.MovieService;

import java.util.List;

@RestController
@Validated
public class MovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private ActorService actorService;

    // Retrieve all entities
    @RequestMapping("/api/movies")
    public Page<Movie> getAllMoviesOrSearch(
            // Use @RequestParam for query parameters (?genre=1, ?actor=1, ?year=2000)
            // Set required=false to make the parameter optional
            @RequestParam(name = "genre", required = false) Long genreId,
            @RequestParam(name = "actor", required = false) Long actorId,
            @RequestParam(name = "year", required = false) Long releaseYear,
            @RequestParam(name = "title", required = false) String title,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        // Check for presence and validity (equivalent to @Min check)
        if (genreId != null) {
            // Search by Genre ID
            return movieService.getMoviesByGenreId(genreId, pageable);
        }
        else if (actorId != null) {
            return actorService.getMoviesByActorId(actorId, pageable);
        }
        else if (releaseYear != null) {
            return movieService.getMoviesByReleaseYear(releaseYear.intValue(), pageable);
        }
        else if (title != null) {
            return movieService.getMovieByTitle(title, pageable);
        }
        // Fetch all movies, if parameter is not present
        return movieService.getAllMovies(pageable);
    }

    // Retrieve a specific entity by ID
    @RequestMapping("api/movies/{id}")
    public Movie getMovieById(
            @NotNull(message="Movie ID must be present")
            @Min(value=1, message="Movie ID must be a positive number")
            @PathVariable long id) {
        return movieService.getMovieById(id);
    }

    // Retrieve all actors starring in a movie
    @RequestMapping("/api/movies/{movieId}/actors")
    public Page<Actor> getActorsByMovieId(
            @NotNull(message="Movie ID must be present")
            @Min(value=1, message="Movie ID must be a positive number")
            @PathVariable long movieId,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return movieService.getActorsByMovieId(movieId, pageable);
    }

    // Create a new entity
    @RequestMapping(method=RequestMethod.POST, value="/api/movies")
    @ResponseStatus(HttpStatus.CREATED)
    public void addMovie(@Validated(OnCreate.class) @RequestBody Movie movie) {
        movieService.addMovie(movie);
    }

    // Partially update an existing entity
    @RequestMapping(method=RequestMethod.PATCH, value="/api/movies/{id}")
    public void updateMovie(
            @PathVariable long id,
            @Validated(OnUpdate.class) @RequestBody Movie movie,
            @RequestParam(required = false, defaultValue = "true") boolean replaceActors,
            @RequestParam(required = false, defaultValue = "true") boolean replaceGenres) {
        movieService.updateMovie(movie, id, replaceActors, replaceGenres);
    }

    // Delete an entity
    @RequestMapping(method=RequestMethod.DELETE, value="/api/movies/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteMovie(
            @NotNull(message="Movie ID must be present")
            @Min(value=1, message="Movie ID must be a positive number")
            @PathVariable long id,
            @RequestParam(name = "force", defaultValue = "false") boolean force) {
        movieService.deleteMovie(id, force);
    }
}
