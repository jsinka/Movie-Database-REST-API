package com.kmdb.movie_api.repositories;

import com.kmdb.movie_api.dto.MovieDTO;
import com.kmdb.movie_api.entities.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    /**
     * Finds all Movies that belong to a Genre with the given ID.
     * The syntax 'Genres_Id' tells Spring to look inside the 'genres'
     * collection on the Movie entity and match the 'id' of the Genre object.
     */

    @Query("SELECT new com.kmdb.movie_api.dto.MovieDTO(m.id, m.title, m.releaseYear) FROM Movie m")
    Page<MovieDTO> findAllProjected(Pageable pageable);

    Page<Movie> findByGenres_Id(Long genreId, Pageable pageable);

    @Query("SELECT new com.kmdb.movie_api.dto.MovieDTO(m.id, m.title, m.releaseYear) FROM Movie m WHERE m.id = :movieId")
    Optional<MovieDTO> findByIdProjected(Long movieId);

    Page<Movie> findByReleaseYear(Integer releaseYear, Pageable pageable);

    @Query("SELECT new com.kmdb.movie_api.dto.MovieDTO(m.id, m.title, m.releaseYear) FROM Movie m WHERE m.releaseYear = :movieReleaseYear")
    Page<MovieDTO> findByReleaseYearProjected(Integer movieReleaseYear, Pageable pageable);

    Page<Movie> findByActors_Id(Long id, Pageable pageable);

    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    @Query("SELECT new com.kmdb.movie_api.dto.MovieDTO(m.id, m.title, m.releaseYear) FROM Movie m WHERE LOWER(m.title) LIKE LOWER(CONCAT('%', :movieTitle, '%'))")
    Page<MovieDTO> findByTitleContainingIgnoreCaseProjected(String movieTitle, Pageable pageable);

    long countByGenres_Id(Long genreId);

    long countByReleaseYear(Integer year);

    long countByTitleContainingIgnoreCase(String title);
}
