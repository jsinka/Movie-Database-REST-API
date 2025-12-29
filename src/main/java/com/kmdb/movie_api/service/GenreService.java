package com.kmdb.movie_api.service;

import com.kmdb.movie_api.dto.GenreDTO;
import com.kmdb.movie_api.entities.Genre;
import com.kmdb.movie_api.entities.Movie;
import com.kmdb.movie_api.exception.ResourceNotFoundException;
import com.kmdb.movie_api.repositories.MovieRepository;
import com.kmdb.movie_api.util.PaginationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import com.kmdb.movie_api.repositories.GenreRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
@Transactional
public class GenreService {

    @Autowired
    private GenreRepository genreRepository;
    @Autowired
    private MovieRepository movieRepository;

    // Insert CRUD-methods here...

    // Method for creating new genres
    public void addGenre(Genre newGenre) {

        Set<Movie> moviesOfNewGenre = newGenre.getMovies();
        newGenre.setMovies(new HashSet<>());

        if (moviesOfNewGenre != null && !moviesOfNewGenre.isEmpty()) {
            for (Movie movie : moviesOfNewGenre) {
                if (movie.getId() != null) {
                    movieRepository.findById(movie.getId())
                            .ifPresentOrElse(
                                    loadedMovie -> newGenre.addMovie(loadedMovie),
                                    () -> {
                                        throw new ResourceNotFoundException("Movie not found with id: " + movie.getId());
                                    }
                            );
                }
            }
        }
        genreRepository.save(newGenre);
    }

    // Method for retrieving all genres
    public Page<GenreDTO> getAllGenres(Pageable pageable) {

        long totalEntries = genreRepository.count();
        PaginationUtils.validate(pageable,  totalEntries);

        Page<GenreDTO> searchableGenreList = genreRepository.findAllProjected(pageable);
        if (searchableGenreList.isEmpty()) {
            throw new ResourceNotFoundException("There are no genres in database.");
        }
        return searchableGenreList;
    }

    // Method for retrieving a specific genre by ID
    public GenreDTO getGenreById(long genreId) {
        Optional<GenreDTO> searchableGenre = genreRepository.findByIdProjected(genreId);
        return searchableGenre.orElseThrow(() -> new ResourceNotFoundException("Genre with id " + genreId + " not found."));
    }

    // Method for retrieving all movies in a specific genre
    public Page<Movie> getMoviesByGenreId(long genreId, Pageable pageable) {

        long totalEntries = movieRepository.countByGenres_Id(genreId);
        PaginationUtils.validate(pageable,  totalEntries);

        Page<Movie> searchableMovieList = movieRepository.findByActors_Id(genreId, pageable);
        if (searchableMovieList.isEmpty()) {
            throw new ResourceNotFoundException("Genre with id " + genreId + " is not part of any movie on database.");
        }
        return searchableMovieList;
    }

    // Method for modifying an existing genre's name
    public void updateGenre(Genre newGenre, long id, boolean replaceMovies) {

        Genre oldGenre = genreRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Genre with id " + id + " not found."));

        if (newGenre.getId() != null && newGenre.getId() != id) {
            throw new IllegalArgumentException("Genre ID in request body must match ID in path, or be omitted. Path ID: " + id + ", Body ID: " + newGenre.getId());
        }

        if (newGenre.getName() != null) {
            oldGenre.setName(newGenre.getName());
        }

        Set<Movie> newMoviesOfGenre = newGenre.getMovies();

        if (newMoviesOfGenre != null) {
            if (replaceMovies) {
                // Clear existing relationship if the client wants replacement
                oldGenre.getMovies().clear();
            }
            for (Movie movie : newMoviesOfGenre) {
                if (movie.getId() != null) {
                    movieRepository.findById(movie.getId())
                            .ifPresentOrElse(
                                    oldGenre::addMovie
                                    , () -> {
                                        throw new ResourceNotFoundException("Movie not found with id: " + movie.getId());
                                    }
                            );
                }
            }
        }
        genreRepository.save(oldGenre);
    }

    // Method for removing a genre from database
    public void deleteGenre(long genreId, boolean force) {

        Genre genre = genreRepository.findById(genreId)
                .orElseThrow(() -> new ResourceNotFoundException("Genre with id " + genreId + " not found."));

        int movieCount = genre.getMovies().size();

        if (movieCount > 0 && !force) {
            throw new IllegalStateException(
                    String.format("Unable to delete genre '%s' as they are associated with %d movies",
                            genre.getName(), movieCount)
            );
        }

        if (force) {
            for (Movie movie : genre.getMovies()) {
                movie.getGenres().remove(genre);
            }
            // Clear genre's own collection of movies
            genre.getMovies().clear();
        }

        // The actual deletion
        genreRepository.delete(genre);
        // Ensure the "GET" immediately sees the change
        genreRepository.flush();
    }
}
