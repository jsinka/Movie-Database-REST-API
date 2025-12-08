package com.kmdb.movies_api.service;

import com.kmdb.movies_api.entities.Genre;
import com.kmdb.movies_api.entities.Movie;
import com.kmdb.movies_api.repositories.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.kmdb.movies_api.repositories.GenreRepository;

import java.util.ArrayList;
import java.util.List;

@Service
public class GenreService {

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private MovieRepository movieRepository;

    // Insert CRUD-methods here...

    // Method for creating new genres
    /**
     * @param genre - The Genre entity, that is saved.
     * @return - The saved Movie entity (with generated ID).
     */
    public void addGenre(Genre genre) {
        genreRepository.save(genre);
    }

    // Method for retrieving all genres
    /**
     * Retrieves all Genre entities from the database
     * @return - A list of all Genre entities. Empty list, if no genres exist.
     */
    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    // Method for retrieving a specific genre by ID
    /**
     * Retrieves specific genre entity by its ID
     * @param id - searchable genre ID
     * @return - A genre that has parameter's ID or an empty Optional
     */
    public Genre getGenreById(long id) {
        return genreRepository.findById(id).orElseThrow();
    }

    // Method for retrieving all movies in a specific genre
    /**
     * Retrieves all Movie entities associated with a specific Genre ID
     * via a many-to-many relationship.
     * @param genreId The ID of the Genre to search for.
     * @return A List of Movie entities belonging to that Genre.
     * @throws ResourceNotFoundException if the Genre ID does not exist.
     */
    public List<Movie> getMoviesByGenreId(long id) {
        return movieRepository.findByGenres_Id(id);
    }

    // Method for modifying an existing genre's name
    /**
     * Updates the name of an exisitng Genre entity
     * @param id - The ID of the updatable Genre
     * @param newGenreName - The new name of the updatable Genre.
     * @return The updated Genre entity
     * @throws ResourceNotFoundException, if no Genre with given ID exists
     */
    public void updateGenre(Genre genre, long id) {
        Genre oldGenre = genreRepository.findById(id).orElseThrow();
        oldGenre.setName(genre.getName());
        genreRepository.save(oldGenre);
    }

    // Method for removing a genre from database
    /**
     * Deletes a genre with given ID from database
     * @param id - The ID of the deletable Genre
     * @throws ResourceNotFoundException - if no genre with given ID exists
     */
    public void deleteGenre(long id) {
        genreRepository.delete(genreRepository.findById(id).get());
    }
}
