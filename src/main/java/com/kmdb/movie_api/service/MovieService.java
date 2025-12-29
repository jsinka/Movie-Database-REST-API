package com.kmdb.movie_api.service;

import com.kmdb.movie_api.dto.MovieDTO;
import com.kmdb.movie_api.entities.Actor;
import com.kmdb.movie_api.entities.Genre;
import com.kmdb.movie_api.entities.Movie;
import com.kmdb.movie_api.repositories.ActorRepository;
import com.kmdb.movie_api.repositories.GenreRepository;
import com.kmdb.movie_api.repositories.MovieRepository;
import com.kmdb.movie_api.exception.ResourceNotFoundException;
import com.kmdb.movie_api.util.PaginationUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;
    @Autowired
    private ActorRepository actorRepository;
    @Autowired
    private GenreRepository genreRepository;

    public MovieService(MovieRepository movieRepository, ActorRepository actorRepository, GenreRepository genreRepository) {
        this.movieRepository = movieRepository;
        this.actorRepository = actorRepository;
        this.genreRepository = genreRepository;
    }

    // Insert CRUD-methods

    // Method for adding movies
    public void addMovie(Movie newMovie) {
        Set<Actor> actorsInNewMovie = newMovie.getActors();

        newMovie.setActors(new HashSet<>());

        if (actorsInNewMovie != null && !actorsInNewMovie.isEmpty()) {
            // 1. Iterate over the actors passed in the request body (movie.getActors())
            for (Actor actor : actorsInNewMovie) {
                // Find the full, managed Actor entity by the ID provided in the request
                if (actor.getId() != null) {
                    // 2. Load the full, managed Actor entity from the DB
                    actorRepository.findById(actor.getId())
                            .ifPresentOrElse(
                                    // If found, use the helper method to link the entities
                                    loadedActor -> newMovie.addActor(loadedActor),
                                    // Optional: Throw error if Actor ID is invalid
                                    () -> {
                                        throw new ResourceNotFoundException("Actor not found with id: " + actor.getId());
                                    }
                            );
                }
            }
        }

        Set<Genre> genresInNewMovie = newMovie.getGenres();

        newMovie.setGenres(new HashSet<>());

        if (genresInNewMovie != null && !genresInNewMovie.isEmpty()) {
            for (Genre genre : genresInNewMovie) {
                if (genre.getId() != null) {
                    genreRepository.findById(genre.getId())
                            .ifPresentOrElse(
                                    // Use the helper method (assuming you created it in Movie.java)
                                    loadedGenre -> newMovie.addGenre(loadedGenre),
                                    () -> { throw new ResourceNotFoundException("Genre not found with id: " + genre.getId()); }
                            );
                }
            }
        }

        // 4. Save the Movie entity. JPA will now write to the movie_actors table.
        movieRepository.save(newMovie);
    }

    // Method for retrieving all movies
    public Page<MovieDTO> getAllMovies(Pageable pageable) {

        long totalEntries = movieRepository.count();

        PaginationUtils.validate(pageable, totalEntries);

        Page<Movie> searchedMovieList = movieRepository.findAll(pageable);
        if (searchedMovieList.isEmpty()) {
            throw new ResourceNotFoundException("There are no movies in database.");
        }

        // Convert Page<Movie> to Page<MovieDTO>
        return searchedMovieList.map(movie -> new MovieDTO(
                movie.getId(),
                movie.getTitle(),
                movie.getReleaseYear()
        ));
    }

    // Method for retrieving movie by ID
    public MovieDTO getMovieById(long id) {
        Optional<MovieDTO> searchedMovie = movieRepository.findByIdProjected(id);
        return searchedMovie.orElseThrow(() -> new ResourceNotFoundException("Movie with id " + id + " not found."));
    }

    // Method for retrieving movie by title
    public Page<MovieDTO> getMovieByTitle(String title, Pageable pageable) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title search term cannot be empty");
        }

        long totalEntries = movieRepository.countByTitleContainingIgnoreCase(title);
        PaginationUtils.validate(pageable,  totalEntries);

        Page<MovieDTO> searchedMovieList = movieRepository.findByTitleContainingIgnoreCaseProjected(title, pageable);
        if (searchedMovieList.isEmpty()) {
            throw new ResourceNotFoundException("No movie exists with title \"" + title + "\".");
        }
        return searchedMovieList;
    }

    // Method for filtering movies by Genre
    public Page<Movie> getMoviesByGenreId(long genreId, Pageable pageable) {

        long totalEntries = movieRepository.countByGenres_Id(genreId);
        PaginationUtils.validate(pageable,  totalEntries);

        if (genreId <= 0) {
            throw new IllegalArgumentException("Genre id must be greater than zero");
        }
        Page<Movie> searchedMovieList = movieRepository.findByGenres_Id(genreId, pageable);
        if (searchedMovieList.isEmpty()) {
            throw new ResourceNotFoundException("No movie belongs to genre with id " + genreId + ".");
        }
        return searchedMovieList;
    }

    // Method for filtering movies by release year
    public Page<MovieDTO> getMoviesByReleaseYear(Integer releaseYear, Pageable pageable) {

        long totalEntries = movieRepository.countByReleaseYear(releaseYear);
        PaginationUtils.validate(pageable,  totalEntries);

        if (releaseYear <= 0) {
            throw new IllegalArgumentException("Movie's release year must be greater than zero");
        }
        Page<MovieDTO> searchedMovieList = movieRepository.findByReleaseYearProjected(releaseYear, pageable);
        if (searchedMovieList.isEmpty()) {
            throw new ResourceNotFoundException("There is no movie in database with release year of " + releaseYear + ".");
        }
        return searchedMovieList;
    }

    //Retrieve all actors starring in a movie
    public Page<Actor> getActorsByMovieId(long movieId, Pageable pageable) {
        // First, check if the movie even exists
        if (!movieRepository.existsById(movieId)) {
            throw new ResourceNotFoundException("Movie not found with id: " + movieId);
        }

        long totalEntries = actorRepository.countByMovies_Id(movieId);
        PaginationUtils.validate(pageable,  totalEntries);

        Page<Actor> searchableActorList = actorRepository.findByMovies_Id(movieId, pageable);
        if (searchableActorList.isEmpty()) {
            throw new ResourceNotFoundException("No actors found in the movie entry with id " + movieId + ".");
        }
        return searchableActorList;
    }

    // Implement a way to get all actors in a specific movie

    // Method for updating a movie's details
    public void updateMovie(Movie newMovie,
                            Long id,
                            boolean replaceActors,
                            boolean replaceGenres) {
        Movie oldMovie = movieRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Movie with id " + id + " not found."));

        if (newMovie.getId() != null && newMovie.getId() != id) {
            throw new IllegalArgumentException("Movie ID in request body must match ID in path, or be omitted. Path ID: " + id + ", Body ID: " + newMovie.getId());
        }
        if (newMovie.getTitle() != null) {
            oldMovie.setTitle(newMovie.getTitle());
        }
        if (newMovie.getReleaseYear() != null) {
            oldMovie.setReleaseYear(newMovie.getReleaseYear());
        }
        if (newMovie.getDuration() != null) {
            oldMovie.setDuration(newMovie.getDuration());
        }

        // 2. Handle Actors Relationship (Add or Replace logic)
        Set<Actor> incomingActors = newMovie.getActors();
        if (incomingActors != null) {

            if (replaceActors) {
                // Remove existing relationships from the join table by clearing the set
                oldMovie.getActors().clear();
            }

            for (Actor partialActor : incomingActors) {
                if (partialActor.getId() != null) {
                    actorRepository.findById(partialActor.getId())
                            .ifPresentOrElse(
                                    oldMovie::addActor, // Calls the bulletproof helper
                                    () -> {
                                        throw new ResourceNotFoundException("Actor not found with id: " + partialActor.getId());
                                    }
                            );
                }
            }
        }

        // 3. Handle Genres Relationship (Add or Replace logic)
        Set<Genre> incomingGenres = newMovie.getGenres();
        if (incomingGenres != null) {

            if (replaceGenres) {
                // Remove existing relationships from the join table by clearing the set
                oldMovie.getGenres().clear();
            }

            for (Genre partialGenre : incomingGenres) {
                if (partialGenre.getId() != null) {
                    genreRepository.findById(partialGenre.getId())
                            .ifPresentOrElse(
                                    oldMovie::addGenre, // Calls the bulletproof helper
                                    () -> {
                                        throw new ResourceNotFoundException("Genre not found with id: " + partialGenre.getId());
                                    }
                            );
                }
            }
        }
        movieRepository.save(oldMovie);
    }

    // Method for removing a movie
    public void deleteMovie(long movieId, boolean force) {

        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new ResourceNotFoundException("Movie with id " + movieId + " not found."));

        int actorCount = movie.getActors().size();
        int genreCount = movie.getGenres().size();

        if ((actorCount > 0 || genreCount > 0) && !force) {
            throw new IllegalStateException(
                    String.format("Unable to delete movie '%s' as it is associated with %d actors and %d genres",
                            movie.getTitle(), actorCount, genreCount)
            );
        }

        if (force) {
            /* Since Movie is the owner of the @JoinTable,
            clearing these sets will signal JPA to delete the
            corresponding rows in 'movie_actors' and 'move_genres'.
             */

            // Break links with Actors
            for (Actor actor : new ArrayList<>(movie.getActors())) {
                actor.getMovies().remove(movie);
            }
            movie.getActors().clear();

            // Break links with Genres
            for (Genre genre : new ArrayList<>(movie.getGenres())) {
                genre.getMovies().remove(movie);
            }
            movie.getGenres().clear();
        }

        // Perform delete
        movieRepository.delete(movie);

        // Flush to ensure immediate sync for next GET calls
        movieRepository.flush();
    }
}
