package com.kmdb.movies_api.controllers;

import com.kmdb.movies_api.entities.Genre;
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
import com.kmdb.movies_api.service.GenreService;

import java.util.List;

@RestController
@Validated
public class GenreController {

    @Autowired
    private GenreService genreService;

    // Retrieve all entities
    @RequestMapping("/api/genres")
    public Page<Genre> getAllGenres(
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return genreService.getAllGenres(pageable);
    }

    // Retrieve a specific entity by ID
    @RequestMapping("/api/genres/{id}")
    public Genre getGenreById(
            @NotNull(message="Genre ID must be present")
            @Min(value=1, message="Genre ID must be a positive number")
            @PathVariable long id) {
        return genreService.getGenreById(id);
    }

    // Create a new entity
    @RequestMapping(method=RequestMethod.POST, value="/api/genres")
    @ResponseStatus(HttpStatus.CREATED)
    public void addGenre(@Validated(OnCreate.class) @RequestBody Genre genre) {
        genreService.addGenre(genre);
    }

    // Partially update an existing entity
    @RequestMapping(method=RequestMethod.PATCH, value="/api/genres/{id}")
    public void updateGenre(
            @Validated(OnUpdate.class) @RequestBody Genre genre,
            @PathVariable long id,
            // Defaults to 'false', meaning new movies are added to existing ones
            @RequestParam(required = false, defaultValue = "false") boolean replaceMovies) {
        genreService.updateGenre(genre, id, replaceMovies);
    }

    // Delete an entity
    @RequestMapping(method=RequestMethod.DELETE, value="/api/genres/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteGenre(
            @NotNull(message="Genre ID must be present")
            @Min(value=1, message="Genre ID must be a positive number")
            @PathVariable long id,
            @RequestParam(name = "force", defaultValue = "false") boolean force) {
        genreService.deleteGenre(id, force);
    }
}
