package service;

import entities.Genre;
import entities.Movie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import repositories.MovieRepository;

import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    // Insert CRUD-methods

    // Method for adding movies
    public void addMovie(Movie movie) {
        movieRepository.save(movie);
    }

    // Method for retrieving all movies
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    // Method for retrieving movie by ID
    public Movie getMovieById(long movieId) {
        return movieRepository.findById(movieId).orElseThrow();
    }

    // Method for filtering movies by Genre
    public List<Movie> getMovieByGenre(Genre genre) {
        return movieRepository.findByGenres_Id(genre.getId());
    }

    // Method for filtering movies by release year
    public List<Movie> getMovieByReleaseYear(Integer releaseYear) {
        return movieRepository.findByReleaseYear(releaseYear);
    }

    // Implement a way to get all actors in a specific movie

    // Method for updating a movie's details
    public void updateMovie(Movie movie, long id) {
        movieRepository.save(movie);
    }

    // Method for removing a movie
    public void deleteMovie(long movieId) {
        movieRepository.deleteById(movieId);
    }
}
