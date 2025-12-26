package com.kmdb.movies_api.repositories;

import com.kmdb.movies_api.entities.Movie;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MovieRepository extends JpaRepository<Movie, Long> {
    /**
     * Finds all Movies that belong to a Genre with the given ID.
     * The syntax 'Genres_Id' tells Spring to look inside the 'genres'
     * collection on the Movie entity and match the 'id' of the Genre object.
     */
    Page<Movie> findByGenres_Id(Long genreId, Pageable pageable);

    Page<Movie> findByReleaseYear(Integer releaseYear, Pageable pageable);

    Page<Movie> findByActors_Id(Long id, Pageable pageable);

    Page<Movie> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    long countByGenres_Id(Long genreId);

    long countByReleaseYear(Integer year);

    long countByTitleContainingIgnoreCase(String title);
}
