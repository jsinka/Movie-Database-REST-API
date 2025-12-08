package controllers;

import entities.Genre;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import service.GenreService;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@RestController
public class GenreController {

    @Autowired
    private GenreService genreService;

    @RequestMapping("/genres")
    public List<Genre> getAllGenres() {
        return genreService.getAllGenres();
    }

    @RequestMapping("/genres/{id}")
    public Genre getGenreById(@PathVariable long id) {
        return genreService.getGenreById(id);
    }

    @RequestMapping(method=RequestMethod.POST, value="/topics")
    public void addGenre(@RequestBody Genre genre) {
        genreService.addGenre(genre);
    }

    @RequestMapping(method=RequestMethod.PUT, value="/topics/{id}")
    public void updateGenre(@RequestBody Genre genre,  @PathVariable long id) {
        genreService.updateGenre(genre, id);
    }

    @RequestMapping(method=RequestMethod.DELETE, value="/genres/{id}")
    public void deleteGenre(@PathVariable long id) {
        genreService.deleteGenre(id);
    }
}
