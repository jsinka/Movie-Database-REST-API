package service;

import entities.Genre;
import entities.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import repositories.GenreRepository;
import repositories.MovieRepository;

import java.util.List;
import java.util.Optional;

public class GenreService {

    private final GenreRepository genreRepository;
    private final MovieRepository movieRepository;

    @Autowired
    public GenreService(GenreRepository genreRepository, MovieRepository movieRepository) {
        this.genreRepository = genreRepository;
        this.movieRepository = movieRepository;
    }

    // Insert CRUD-methods here...

    // Method for creating new genres
    /**
     * @param genre - The Genre entity, that is saved.
     * @return - The saved Movie entity (with generated ID).
     */
    public Genre createGenre(Genre genre) {
        return genreRepository.save(genre);
    }

    // Method for retrieving all genres
    /**
     * Retrieves all Genre entities from the database
     * @return - A list of all Genre entities. Empty list, if no genres exist.
     */
    public List<Genre> findAllGenres() {
        return genreRepository.findAll();
    }

    // Method for retrieving a specific genre by ID
    /**
     * Retrieves specific genre entity by its ID
     * @param id - searchable genre ID
     * @return - A genre that has parameter's ID or an empty Optional
     */
    public Optional<Genre> findGenreById(Long id) {
        return genreRepository.findById(id);
    }

    // Method for retrieving all movies in a specific genre
    /**
     * Retrieves all Movie entities associated with a specific Genre ID
     * via a many-to-many relationship.
     * @param genreId The ID of the Genre to search for.
     * @return A List of Movie entities belonging to that Genre.
     * @throws ResourceNotFoundException if the Genre ID does not exist.
     */
    public List<Movie> findAllMoviesByGenreId(Long genreId) {
        // Check if the Genre ID is valid
        // This provides a 404 error if the Genre doesn't exist.
        if (!genreRepository.existsById(genreId)) {
            // Assuming you have a custom exception for Not Found resources
            throw new ResourceNotFoundException("Genre not found with id: " + genreId);
        }

        // Call the Many-to-Many derived query method
        return movieRepository.findByGenres_Id(genreId);
    }

    // Method for modifying an existing genre's name
    /**
     * Updates the name of an exisitng Genre entity
     * @param id - The ID of the updatable Genre
     * @param newGenreName - The new name of the updatable Genre.
     * @return The updated Genre entity
     * @throws ResourceNotFoundException, if no Genre with given ID exists
     */
    public Genre updateGenreName(Long id, String newGenreName) {

        // Retrieve existing genre or throw custom Exception if ID is not found
        Genre existingGenre = genreRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found with id: " + id));

        // Use Genre entity setter to update the Genre name in retrieved Genre
        existingGenre.setName(newGenreName);

        // Save updated Genre to database
        return genreRepository.save(existingGenre);
    }

    // Method for removing a genre from database
    /**
     * Deletes a genre with given ID from database
     * @param id - The ID of the deletable Genre
     * @throws ResourceNotFoundException - if no genre with given ID exists
     */
    public void deleteGenreById(Long id) {

        // Check if Genre with given id exists, throw custom exception if not
        if (!genreRepository.existsById(id)) {
            throw new ResourceNotFoundException("Genre not found with id: " + id);
        }

        // For Many-to-Many: This automatically deletes the linking rows
        // in the join table without touching the actual Movie records.
        genreRepository.deleteById(id);
    }
}
