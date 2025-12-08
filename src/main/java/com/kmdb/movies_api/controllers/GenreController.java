package com.kmdb.movies_api.controllers;

import com.kmdb.movies_api.entities.Genre;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.kmdb.movies_api.service.GenreService;

import java.util.List;

@RestController
public class GenreController {

    @Autowired
    private GenreService genreService;

    // Retrieve all entities
    @RequestMapping("/api/genres")
    public List<Genre> getAllGenres() {
        return genreService.getAllGenres();
    }

    // Retrieve a specific entity by ID
    @RequestMapping("/api/genres/{id}")
    public Genre getGenreById(@PathVariable long id) {
        return genreService.getGenreById(id);
    }

    // Create a new entity
    @RequestMapping(method=RequestMethod.POST, value="/api/genres")
    public void addGenre(@RequestBody Genre genre) {
        genreService.addGenre(genre);
    }

    // Partially update an existing entity
    @RequestMapping(method=RequestMethod.PATCH, value="/api/genres/{id}")
    public void updateGenre(@RequestBody Genre genre,  @PathVariable long id) {
        genreService.updateGenre(genre, id);
    }

    // Delete an entity
    @RequestMapping(method=RequestMethod.DELETE, value="/api/genres/{id}")
    public void deleteGenre(@PathVariable long id) {
        genreService.deleteGenre(id);
    }
}
