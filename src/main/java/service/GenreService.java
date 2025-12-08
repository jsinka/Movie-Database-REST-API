package service;

import entities.Genre;
import entities.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import repositories.GenreRepository;
import repositories.MovieRepository;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
public class GenreService {

    private List<Genre> genres = new ArrayList<>(Arrays.asList(
            new Genre(1L, "First"),
            new Genre(2L, "Second"),
            new Genre(3L, "Third")
    ));

    // Insert CRUD-methods here...

    // Method for creating new genres
    /**
     * @param genre - The Genre entity, that is saved.
     * @return - The saved Movie entity (with generated ID).
     */
    public void addGenre(Genre genre) {
        genres.add(genre);
    }

    // Method for retrieving all genres
    /**
     * Retrieves all Genre entities from the database
     * @return - A list of all Genre entities. Empty list, if no genres exist.
     */
    public List<Genre> getAllGenres() {
        return genres;
    }

    // Method for retrieving a specific genre by ID
    /**
     * Retrieves specific genre entity by its ID
     * @param id - searchable genre ID
     * @return - A genre that has parameter's ID or an empty Optional
     */
    public Genre getGenreById(long id) {
        return genres.stream().filter(g -> g.getId().equals(id)).findFirst().get();
    }

//    // Method for retrieving all movies in a specific genre
//    /**
//     * Retrieves all Movie entities associated with a specific Genre ID
//     * via a many-to-many relationship.
//     * @param genreId The ID of the Genre to search for.
//     * @return A List of Movie entities belonging to that Genre.
//     * @throws ResourceNotFoundException if the Genre ID does not exist.
//     */
//    ...

    // Method for modifying an existing genre's name
    /**
     * Updates the name of an exisitng Genre entity
     * @param id - The ID of the updatable Genre
     * @param newGenreName - The new name of the updatable Genre.
     * @return The updated Genre entity
     * @throws ResourceNotFoundException, if no Genre with given ID exists
     */
    public void updateGenre(Genre genre, long id) {
        Genre updatableGenre = genres.stream().filter(g -> g.getId().equals(id)).findFirst().get();
        genres.set((int) id, updatableGenre);
    }

    // Method for removing a genre from database
    /**
     * Deletes a genre with given ID from database
     * @param id - The ID of the deletable Genre
     * @throws ResourceNotFoundException - if no genre with given ID exists
     */
    public void deleteGenre(long id) {
        genres.removeIf(g -> g.getId().equals(id));
    }
}
